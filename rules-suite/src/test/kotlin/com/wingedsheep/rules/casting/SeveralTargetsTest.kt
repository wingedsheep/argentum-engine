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
