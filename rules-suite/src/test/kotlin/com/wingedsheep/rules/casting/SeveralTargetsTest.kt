package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.rules.support.Target as Aim
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** What several targets of one spell must have in common, or may not, and how many there may be. */
class SeveralTargetsTest : RulesTest({
    val creatures = TargetFilter.Creature

    /** Spells with [requirement] may target what [setUp] returns first, but not what it returns second. */
    fun Section.allows(words: String, requirement: TargetRequirement, setUp: Game.() -> Pair<List<Aim>, List<Aim>>) = rule("601.2c", words, players = 3) {
        val (good, bad) = setUp()
        val spell = you.holds(instant { target = requirement; effect = gainLife() })
        illegal { you.casts(spell, *bad.toTypedArray()) }
        you.casts(spell, *good.toTypedArray())
    }
    val two = { rest: TargetObject.() -> TargetObject -> TargetObject(count = 2, filter = creatures).rest() }
    val anywhere = TargetFilter.CardInGraveyard
    fun typed(type: String) = creature(1, 1, type = "Creature — $type")

    section("Required targets") {
        val demand = OpponentsMustTargetSubtype("Flagbearer")
        fun bearer() = creature(1, 5, type = "Creature — Flagbearer") { staticAbility { ability = demand } }

        rule("601.2c", "an opponent casting a spell must choose a legal match, even one they control") {
            val theirs = opponent.controls(bearer())
            val mine = you.controls(typed("Flagbearer"))
            val other = you.controls(typed("Bear"))
            val bolt = you.holds(damageSpell(1))
            val offer = driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == bolt.id }
            offer.validTargets!!.toSet() shouldBe setOf(theirs.id, mine.id)
            val slot = offer.targetRequirements!!.single()
            slot.requiredTargets!!.toSet() shouldBe setOf(theirs.id, mine.id)
            slot.description shouldBe "one Flagbearer"
            illegal { you.casts(bolt, opponent) }
            illegal { you.casts(bolt, other) }
            legal { you.casts(bolt, theirs) }
            you.resolves(bolt, mine)
            opponent.resolves(damageSpell(1), you)
            you.life shouldBe 19
        }
        fact("a projected subtype counts, and the requirement can be on the Aura") {
            val host = you.controls(typed("Bear"))
            val other = you.controls(typed("Elf"))
            you.resolves(aura(enchants = TargetFilter.CreatureYouControl) {
                staticAbility { ability = TransformPermanent(setCreatureSubtypes = setOf("Flagbearer")) }
                staticAbility { ability = demand }
            }, host)
            host.subtypes shouldBe setOf("Flagbearer")
            val tapper = opponent.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.Tap(target(creatures)) }
            })
            illegal { opponent.activates(tapper, other) }
            opponent.activates(tapper, host)
            resolve()
            host.isTapped shouldBe true
        }
        fact("shroud or the spell's filter can leave no eligible match") {
            opponent.controls(creature(1, 1, Keyword.SHROUD, type = "Creature — Flagbearer") {
                staticAbility { ability = demand }
            })
            you.resolves(damageSpell(1), opponent)
            opponent.controls(bearer())
            val mine = you.controls(typed("Elf"))
            you.resolves(targeting(TargetFilter.CreatureYouControl) { Effects.Tap(it) }, mine)
            mine.isTapped shouldBe true
        }
        rule("601.2c", "one match anywhere suffices, even for several identical requirements") {
            val (first, second) = List(2) { opponent.controls(bearer()) }
            val (a, b) = List(2) { you.controls(typed("Bear")) }
            val pair = instant { target = two { this }; effect = gainLife() }
            illegal { you.casts(pair, a, b) }
            legal { you.casts(pair, a, first) }
            legal { you.casts(pair, second, b) }
            val split = instant {
                target(Targets.Any)
                target(TargetOther(Targets.Any))
                effect = gainLife()
            }
            illegal { you.casts(split, opponent, b) }
            legal { you.casts(split, opponent, first) }
            legal { you.casts(split, second, a) }
            val optional = instant { target(creatures, optional = true); effect = gainLife() }
            illegal { you.casts(optional, a) }
            you.resolves(optional)
            you.life shouldBe 21
        }
        rule("601.2c", "a match is required only when the entire selection can be made") {
            val flag = opponent.controls(bearer())
            val (a, b) = List(2) { you.controls(typed("Bear")) }
            val pair = instant { target = two { copy(sameController = true) }; effect = gainLife() }
            legal { you.casts(pair, a, b) }
            val partner = opponent.controls(typed("Bear"))
            illegal { you.casts(pair, a, b) }
            you.resolves(pair, flag, partner)
            you.life shouldBe 21
        }
        fact("the source excluded by 'any other target' cannot be required") {
            opponent.controls(static(demand))
            val source = you.controls(creature(2, 2, type = "Creature — Flagbearer") {
                activatedAbility { cost = Costs.Free; effect = Effects.DealDamage(1, target(TargetOther(Targets.Any))) }
            })
            you.activates(source, opponent)
            resolve()
            opponent.life shouldBe 19
        }
        fact("a single target across selected modes suffices even when asked separately") {
            val flag = opponent.controls(bearer())
            val other = you.controls(creature(1, 4))
            val spell = instant {
                modal(chooseCount = 2) {
                    mode("Tap") { effect = Effects.Tap(target(creatures)) }
                    mode("Damage") { effect = Effects.DealDamage(1, target(creatures)) }
                }
            }
            you.casts(spell) { copy(chosenModes = listOf(0, 1)) }
            chooseTargets(other)
            pending<ChooseTargetsDecision>().legalTargets.getValue(0) shouldBe listOf(flag.id)
            chooseTargets(flag)
            resolve()
            (other.isTapped to flag.damage) shouldBe (true to 1)
        }
        rule("601.2c", "a spell cast while an effect resolves owes one too, and its caster may pick again") {
            val flag = opponent.controls(bearer())
            val (a, b) = List(2) { you.controls(typed("Bear")) }
            val pair = you.hasInGraveyard(instant { target = two { this }; effect = gainLife() })
            you.does(Effects.Pipeline { run(Effects.CastFromCollectionWithoutPayingCost(gather(Zone.GRAVEYARD))) })
            illegal { chooseTargets(a, b) }
            pending<ChooseTargetsDecision>().targetRequirements.single().description shouldBe
                "two target creatures (one Flagbearer across all targets if able)"
            chooseTargets(a, flag)
            pair.zone shouldBe Zone.STACK
            resolve()
            you.life shouldBe 21
        }
        fact("the offer points at a match for a target that depends on the first, or may be left out") {
            val flag = opponent.controls(bearer())
            opponent.controls(typed("Bear"))
            fun offered(spell: CardDefinition) = you.holds(spell).let { card ->
                driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == card.id }.targetRequirements!!
            }
            val dependent = offered(instant {
                val player = target(Targets.Opponent)
                target(TargetFilter(Filter.Creature.targetPlayerControls(player)))
                effect = gainLife()
            })
            dependent[0].requiredTargets shouldBe null
            dependent[1].requiredTargets shouldBe listOf(flag.id)
            dependent[1].validTargets.size shouldBe 2
            offered(instant { target(creatures, optional = true); effect = gainLife() })
                .single().description shouldBe "up to one Flagbearer"
        }
        fact("choosing new targets for a copy or changing a target is not an announcement") {
            val flag = opponent.controls(bearer())
            val other = you.controls(creature(1, 4))
            val first = you.casts(damageSpell(1), flag)
            you.does(first) { Effects.CopyTargetSpell(it) }
            chooseTargets(other)
            resolve()
            (flag.damage to other.damage) shouldBe (1 to 1)
            val second = you.casts(damageSpell(1), flag)
            you.does(second) { Effects.ChangeTarget(spell = it) }
            choose(other)
            resolve()
            (flag.damage to other.damage) shouldBe (1 to 2)
        }
        fact("a new requirement doesn't undo a target on the stack or constrain triggered abilities") {
            val other = you.controls(creature(1, 4))
            you.casts(damageSpell(1), other)
            opponent.controls(bearer())
            resolve()
            other.damage shouldBe 1
            you.casts(artifact {
                triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.Tap(target(creatures)) }
            })
            resolveTop()
            chooseTargets(other)
            resolve()
            other.isTapped shouldBe true
        }
    }

    section("Alike") {
        allows("the same controller", two { copy(sameController = true) }) {
            val (a, b, c) = Triple(opponent.controls(typed("Elf")), opponent.controls(typed("Elf")), you.controls(typed("Elf")))
            listOf(a, b) to listOf(a, c)
        }
        allows("the same graveyard", TargetObject(count = 2, filter = anywhere, sameOwner = true)) {
            val (a, b, c) = Triple(opponent.hasInGraveyard(land()), opponent.hasInGraveyard(land()), you.hasInGraveyard(land()))
            listOf(a, b) to listOf(a, c)
        }
        rule("601.2c", "one opposing graveyard must supply every required target", players = 3) {
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    targets(TargetFilter(Filter.Any.ownedByOpponent(), zone = Zone.GRAVEYARD), count = 2, sameOwner = true)
                    target(TargetFilter.Artifact)
                    effect = gainLife()
                }
            })
            fun offer() = driver.legalActions(you.id).singleOrNull { (it.action as? ActivateAbility)?.sourceId == source.id }
            val a = opponent.hasInGraveyard(land())
            val b = seats[2].hasInGraveyard(land())
            offer() shouldBe null

            val c = opponent.hasInGraveyard(land())
            offer()!!.targetRequirements!!.first().validTargets.toSet() shouldBe setOf(a.id, c.id)
            val d = seats[2].hasInGraveyard(land())
            offer()!!.targetRequirements!!.first().selectionGroups!!.map { it.toSet() }.toSet() shouldBe
                setOf(setOf(a.id, c.id), setOf(b.id, d.id))
            illegal { you.activates(source, a, b, source) }
            you.activates(source, a, c, source)
        }
        rule("601.2c", "exactly X cards in one graveyard caps X at the largest graveyard") {
            val spell = you.holds(instant("{X}") {
                targets(anywhere, exactly = DynamicAmounts.xValue(), sameOwner = true)
                effect = gainLife()
            })
            you.hasInGraveyard(land())
            val one = opponent.hasInGraveyard(land())
            val two = opponent.hasInGraveyard(artifact())
            you.addMana("{4}")
            driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == spell.id }.maxAffordableX shouldBe 2
            you.casts(spell, one, two, x = 2)
        }
        allows("a creature type they share", two { copy(sameCreatureType = true) }) {
            val (a, b, c) = Triple(you.controls(typed("Elf Druid")), you.controls(typed("Elf")), you.controls(typed("Bear")))
            listOf(a, b) to listOf(a, c)
        }
        allows("a card type they share", TargetObject(count = 2, filter = TargetFilter.Permanent, sameCardType = true)) {
            val (a, b, c) = Triple(you.controls(permanent("Artifact Creature — Golem") { power = 1; toughness = 1 }), you.controls(artifact()), you.controls(typed("Bear")))
            listOf(a, b) to listOf(b, c)
        }
    }

    section("Different") {
        allows("controllers", two { copy(differentControllers = true) }) {
            val (a, b, c) = Triple(opponent.controls(typed("Elf")), opponent.controls(typed("Elf")), seats[2].controls(typed("Elf")))
            listOf(a, c) to listOf(a, b)
        }
        allows("names", TargetObject(count = 2, filter = anywhere, differentNames = true)) {
            val (a, b, c) = Triple(you.hasInGraveyard(land(name = "Forest")), you.hasInGraveyard(land(name = "Forest")), you.hasInGraveyard(land(name = "Island")))
            listOf(a, c) to listOf(a, b)
        }
        allows("creature types", two { copy(noSharedCreatureType = true) }) {
            val (a, b, c) = Triple(you.controls(typed("Elf Druid")), you.controls(typed("Elf")), you.controls(typed("Bear")))
            listOf(a, c) to listOf(a, b)
        }
        allows("one of each card type", TargetObject(unlimited = true, filter = anywhere, onePerCardType = true)) {
            val (a, b, c) = Triple(you.hasInGraveyard(land()), you.hasInGraveyard(land()), you.hasInGraveyard(artifact()))
            listOf(a, c) to listOf(a, b)
        }
        allows("one of each color", TargetObject(unlimited = true, filter = anywhere, onePerColor = true)) {
            val (a, b, c) = Triple(you.hasInGraveyard(artifact("{R}")), you.hasInGraveyard(artifact("{R}")), you.hasInGraveyard(artifact("{G}")))
            listOf(a, c) to listOf(a, b)
        }
        fact("a multicolored card must still match the specific color it was chosen for") {
            val spell = instant {
                target(anywhere.withColor(Color.WHITE), optional = true)
                target(TargetOther(TargetObject(filter = anywhere.withColor(Color.BLUE), optional = true), excludeSource = false))
                effect = Effects.Pipeline { toHand(gather(CardSource.ChosenTargets)) }
            }
            val card = you.hasInGraveyard(artifact("{W}{U}"))
            illegal { you.casts(spell, card, card) }
            you.casts(spell, card) { copy(targetGroupCounts = listOf(0, 1)) }
            you.controls(static(SetColors(setOf(Color.WHITE), Group(Filter.Any), offBattlefield = Player.Each)))
            resolve()
            card.inGraveyard shouldBe true
        }
        allows("up to one for each player", TargetObject(filter = creatures, ownerDistribution = OwnerDistribution.UP_TO_ONE, distributeByController = true)) {
            val (a, b, c) = Triple(opponent.controls(typed("Elf")), opponent.controls(typed("Elf")), seats[2].controls(typed("Elf")))
            listOf(a, c) to listOf(a, b)
        }
    }

    section("How many") {
        allows("exactly one for each opponent who has one", TargetObject(filter = creatures.opponentControls(), ownerDistribution = OwnerDistribution.EXACTLY_ONE, distributeByController = true)) {
            val (a, b) = opponent.controls(typed("Elf")) to seats[2].controls(typed("Elf"))
            listOf(a, b) to listOf(a)
        }
        rule("608.2b", "a player who no longer fits is spared") {
            val drain = instant { val it = target(TargetOpponent(restriction = Conditions.candidateLifeAtMost(19))); effect = Effects.LoseLife(1, it) }
            illegal { you.casts(drain, opponent) }
            val doom = instant { val it = target(TargetPlayer(restriction = Conditions.candidateLifeAtMost(20))); effect = Effects.LoseLife(5, it) }
            you.casts(doom, opponent)
            opponent.does(gainLife())
            resolve()
            opponent.life shouldBe 21
        }
        rule("608.2b", "a player only compared as the target was chosen is not spared") {
            val drain = instant {
                val it = target(TargetOpponent(restriction = Conditions.candidateLifeAtMost(20), restrictionOnlyWhenChosen = true))
                effect = Effects.LoseLife(5, it)
            }
            you.casts(drain, opponent)
            opponent.does(gainLife())
            resolve()
            opponent.life shouldBe 16
            opponent.does(gainLife(10))
            illegal { you.casts(drain, opponent) }
        }
        allows("any number of players", TargetPlayer(unlimited = true)) { listOf(you, opponent, seats[2]) to listOf(opponent, opponent) }
        allows("any number of opponents", TargetOpponent(unlimited = true)) { listOf(opponent, seats[2]) to listOf(you, opponent) }
        allows("up to two players", TargetPlayer(count = 2, optional = true)) { listOf(opponent) to listOf(you, opponent, seats[2]) }
        allows("up to one creature or planeswalker", TargetCreatureOrPlaneswalker(optional = true)) { emptyList<Aim>() to listOf(you) }
        allows("up to one player or planeswalker", TargetPlayerOrPlaneswalker(optional = true)) { emptyList<Aim>() to listOf(you.controls(typed("Elf"))) }
        allows("up to two of anything", AnyTarget(count = 2, minCount = 0, optional = true)) { emptyList<Aim>() to listOf(you, opponent, seats[2]) }
    }

    section("Others") {
        rule("115.3", "any other than the enchanted creature, or the first target, or this") {
            val host = you.controls(typed("Elf"))
            val others = opponent.controls(typed("Elf"))
            you.casts(aura { triggeredAbility { trigger = Triggers.self.enters(); val t = target(Targets.AnyOtherThanEnchantedCreature); effect = Effects.Tap(t) } }, host)
            resolveTop()
            pending<ChooseTargetsDecision>().legalTargets.values.flatten().let { (host.id in it) to (others.id in it) } shouldBe (false to true)
            chooseTargets(others)
            resolve()
        }
        rule("115.3", "one permanent for each \"target\" is destroyed once, and both halves apply to it") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Artifact).dies(); effect = gainLife() } })
            val relic = opponent.controls(permanent("Artifact Enchantment"))
            you.resolves(sorcery {
                target(TargetFilter.Artifact)
                target(TargetFilter.Enchantment)
                effect = Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) }
            }, relic, relic)
            (relic.zone to you.life) shouldBe (Zone.GRAVEYARD to 21)
            val (attacker, blocker) = you.controls(creature(2, 9)) to opponent.controls(creature(3, 9))
            attack(attacker)
            block(blocker to attacker)
            you.resolves(instant {
                val dealer = target(creatures)
                val recipient = target(creatures)
                effect = Effects.PreventAllDamageDealtBy(dealer, scope = PreventionScope.CombatOnly) then
                    Effects.PreventDamage(target = recipient, combatOnly = true)
            }, attacker, attacker)
            combatDamage()
            (attacker.damage to blocker.damage) shouldBe (0 to 0)
        }
        fact("a second target that may be the source itself, or be left out") {
            val rock = artifact {
                activatedAbility {
                    cost = Costs.Free
                    val first = target(TargetFilter.Permanent)
                    val second = target(TargetOther(TargetObject(filter = TargetFilter.Permanent), excludeSource = false))
                    effect = Effects.Tap(first) then Effects.Tap(second)
                }
            }
            val (stone, elf) = you.controls(rock) to you.controls(typed("Elf"))
            illegal { you.activates(stone, elf, elf) }
            you.activates(stone, elf, stone)
            resolve()
            stone.isTapped shouldBe true
            val crush = instant {
                val first = target(TargetFilter.Permanent)
                val second = target(TargetOther(TargetObject(filter = TargetFilter.Permanent, optional = true)))
                effect = Effects.Destroy(first) then Effects.Destroy(second)
            }
            you.resolves(crush, stone)
            stone.zone shouldBe Zone.GRAVEYARD
            val any = instant { val first = target(creatures); target(TargetOther(TargetObject(filter = creatures, unlimited = true))); effect = Effects.Tap(first) }
            you.casts(any, elf, *List(3) { you.controls(typed("Bear")) }.toTypedArray())
        }
        fact("another than the one that triggered it") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Creature).enters(); val t = target(creatures.copy(excludeTriggeringEntity = true)); effect = Effects.Tap(t) } })
            val old = opponent.controls(typed("Elf"))
            val new = you.casts(typed("Elf"))
            resolveTop()
            if (decision != null) { pending<ChooseTargetsDecision>().legalTargets.values.flatten() shouldBe listOf(old.id); chooseTargets(old) }
            resolve()
            (old.isTapped to new.isTapped) shouldBe (true to false)
        }
        rule("601.2c", "as many as the player targeted first has permanents", players = 3) {
            val reap = instant {
                val player = target(Targets.Opponent)
                val cards = targets(
                    TargetFilter(Filter.Any.ownedByYou(), zone = Zone.GRAVEYARD), optional = true,
                    dynamicMaxCount = DynamicAmounts.battlefield(player.asPlayer, Filter.Creature).count(),
                )
                effect = Effects.ForEachTargetOf(cards, Effects.Move(EffectTarget.IterationEntity, Zone.HAND))
            }
            opponent.controls(typed("Elf"))
            repeat(2) { thirdPlayer.controls(typed("Elf")) }
            val (one, other) = List(2) { you.hasInGraveyard(typed("Bear")) }
            illegal { you.casts(reap, opponent, one, other) }
            you.resolves(reap, thirdPlayer, one, other)
            listOf(one, other).map { it.zone } shouldBe listOf(Zone.HAND, Zone.HAND)
        }
        rule("115.7a", "for a spell that targets only one creature, however often: every target, or none") {
            val drubb = you.controls(creature(0, 9) {
                activatedAbility { cost = Costs.Free; target(TargetFilter.SpellOnStack.targetsOnly(Filter.Creature)); effect = Effects.ChangeTarget(to = EffectTarget.Self, changes = ChangedTargets.ALL) }
            })
            val (elf, other) = you.controls(creature(0, 9)) to you.controls(creature(0, 9))
            val twice = instant { val (a, b) = target(creatures) to target(creatures); effect = Effects.DealDamage(1, a) then Effects.DealDamage(2, b) }
            illegal { you.activates(drubb, opponent.casts(damageSpell(1), you)) }
            illegal { you.activates(drubb, opponent.casts(twice, elf, other)) }
            you.activates(drubb, opponent.casts(twice, elf, elf))
            resolve()
            (drubb.damage to elf.damage) shouldBe (3 to 0)
        }
        rule("601.2c", "players count as other targets it has") {
            val players = TargetFilter.SpellOnStack.targetsOnly(Filter.Creature, includePlayers = true)
            you.casts(targeting(players) { gainLife() }, opponent.casts(damageSpell(1), you))
        }
        rule("601.2c", "an opponent's to choose are not the caster's") {
            val (first, second) = opponent.controls(creature(2, 2)) to opponent.controls(creature(2, 2))
            val edict = sorcery { val it = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent); effect = Effects.Destroy(it) }
            illegal { you.casts(edict, first) }
            you.casts(edict)
            chooseTargets(second)
            resolve()
            (first.zone to second.zone) shouldBe (Zone.BATTLEFIELD to Zone.GRAVEYARD)
        }
        rule("601.2c", "picked at random are nobody's choice") {
            val pilot = you.controls(creature(0, 2) { activatedAbility {
                cost = Costs.Free
                val it = target(AnyTarget(chooser = TargetChooser.Random))
                effect = Effects.DealDamage(1, it)
            } })
            illegal { you.activates(pilot, opponent) }
            you.activates(pilot)
            decision shouldBe null
            resolve()
            (you.life + opponent.life - pilot.damage) shouldBe 39
        }
    }
})
