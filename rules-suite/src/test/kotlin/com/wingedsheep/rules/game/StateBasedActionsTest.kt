package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** What the game puts right by itself whenever a player would get priority, and how it ends. */
class StateBasedActionsTest : RulesTest({

    section("Losing the game") {
        rule("704.5a", "at 0 life") {
            you.resolves(damageSpell(20), opponent)
            opponent.hasLost shouldBe true
        }
        rule("704.5b", "for drawing from an empty library, not for having one") {
            opponent.resolves(instant { effect = Patterns.Library.mill(opponent.library.size) })
            opponent.library shouldBe emptyList()
            opponent.hasLost shouldBe false
            opponent.resolves(instant { effect = Effects.DrawCards(1) })
            state.winnerId shouldBe you.id
        }
        rule("704.5c", "with ten poison counters") {
            you.does(opponent) { Effects.AddCounters(CounterType.POISON, 9, it) }
            opponent.hasLost shouldBe false
            you.does(opponent) { Effects.AddCounters(CounterType.POISON, 1, it) }
            opponent.hasLost shouldBe true
        }
        rule("104.4a", "all at once is a draw") {
            you.resolves(spell(Effects.LoseLife(20, EffectTarget.PlayerRef(Player.Each))))
            state.gameOver shouldBe true
            state.winnerId shouldBe null
        }
        rule("104.1", "ends the game, and nobody does anything after that") {
            val card = you.holds(instant { effect = gainLife() })
            you.does(Effects.LoseLife(20, EffectTarget.PlayerRef(Player.Each)))
            state.priorityPlayerId shouldBe null
            illegal { submit(CastSpell(you.id, card.id)) }
        }
        rule("104.2b", "not for an empty library if the same effect made you win") {
            you.does(Patterns.Library.mill(you.library.size))
            you.does(Effects.DrawCards(1) then Effects.WinGame())
            (state.gameOver to state.winnerId) shouldBe (true to you.id)
        }
        rule("800.4a", "takes a player's permanents along, and gives back what they had borrowed", players = 3) {
            val mine = you.controls(creature(1, 1))
            val theirs = opponent.controls(creature(1, 1))
            opponent.resolves(instant { val t = target(TargetFilter.Creature); effect = Effects.GainControl(t) }, mine)
            thirdPlayer.resolves(damageSpell(20), opponent)
            (mine.controller to theirs.onBattlefield) shouldBe (you to false)
        }
        rule("800.4b", "leaves a card where it is that would enter under the control of a player who has left", players = 3) {
            val bear = you.controls(creature(2, 2) {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    val heir = target(Targets.Opponent)
                    effect = Effects.CreateDelayedTrigger(
                        step = Step.END,
                        effect = Effects.Move(EffectTarget.Self, fromZone = Zone.GRAVEYARD, destination = Zone.BATTLEFIELD, controllerOverride = heir),
                    )
                }
            })
            you.casts(targeting(TargetFilter.Creature) { Effects.Destroy(it) }, bear)
            resolveTop()
            chooseTargets(opponent)
            resolve()
            opponent.does(Effects.LoseGame(EffectTarget.Controller))
            advanceTo(Step.END)
            resolve()
            bear.zone shouldBe Zone.GRAVEYARD
        }
    }

    section("A player who leaves") {
        rule("603.6c", "has their permanents leave the battlefield, without dying", players = 3) {
            val leaves = enchantment { countsEach(Triggers.a(Filter.Creature).leaves()) }
            you.controls(leaves)
            opponent.controls(leaves)
            thirdPlayer.controls(enchantment { countsEach(Triggers.a(Filter.Creature).dies()) })
            val lent = opponent.controls(creature(2, 2) { countsEach(Triggers.self.leaves()) })
            you.does(lent) { Effects.GainControl(it) }
            opponent.controls(creature(2, 2))
            opponent.takes { Concede(it) }
            resolve()
            listOf(you, thirdPlayer).map { it.counters(CounterType.ENERGY) } shouldBe listOf(3, 0)
        }
        rule("800.4a", "has what they still control exiled", players = 3) {
            val revived = you.hasInGraveyard(creature(2, 2))
            opponent.does(revived) { Effects.PutOntoBattlefieldUnderYourControl(it) }
            revived.controller shouldBe opponent
            opponent.takes { Concede(it) }
            revived.zone shouldBe Zone.EXILE
        }
        rule("800.4a", "gives a spell they took over back to its caster", players = 3) {
            val spell = you.casts(spell(gainLife()))
            opponent.casts(targeting(TargetFilter.SpellOnStack) { Effects.GainControl(it) }, spell)
            resolveTop()
            opponent.takes { Concede(it) }
            resolve()
            (you.life to thirdPlayer.life) shouldBe (21 to 20)
        }
        rule("800.4c", "no longer gets back what somebody borrowed from them: it is exiled", players = 3) {
            val revived = thirdPlayer.hasInGraveyard(creature(2, 2))
            opponent.does(revived) { Effects.PutOntoBattlefieldUnderYourControl(it) }
            you.does(revived) { Effects.GainControl(it, Duration.EndOfTurn) }
            opponent.takes { Concede(it) }
            revived.controller shouldBe you
            advanceToNextTurn()
            revived.zone shouldBe Zone.EXILE
        }
        for ((cr, whose) in listOf("800.4b" to null, "800.4a" to "opponent")) {
            rule(cr, "no longer controls ${if (whose == null) "a turn to come" else "the turn under way"}", players = 3) {
                thirdPlayer.does(opponent) { Effects.HijackNextTurn(it) }
                if (whose != null) {
                    advanceTo(Step.PRECOMBAT_MAIN, opponent)
                    state.actorFor(opponent.id) shouldBe thirdPlayer.id
                }
                driver.submit(Concede(thirdPlayer.id)).error shouldBe null
                advanceTo(Step.PRECOMBAT_MAIN, opponent)
                state.actorFor(opponent.id) shouldBe opponent.id
            }
        }
    }

    section("Creatures") {
        rule("704.5f", "with toughness 0 are put into the graveyard, indestructible or not") {
            val god = you.controls(creature(2, 2, Keyword.INDESTRUCTIBLE))
            you.does(god) { Effects.ModifyStats(-2, -2, it) }
            god.inGraveyard shouldBe true
        }
        rule("704.5g", "with lethal damage are destroyed, however many times it was dealt") {
            val giant = you.controls(creature(4, 4))
            you.resolves(damageSpell(2), giant)
            giant.onBattlefield shouldBe true
            you.resolves(damageSpell(2), giant)
            giant.inGraveyard shouldBe true
        }
        rule("704.5h", "dealt damage with deathtouch are destroyed at the next check, or not for that at all") {
            val biter = you.controls(creature(1, 1, Keyword.DEATHTOUCH))
            val god = opponent.controls(creature(0, 4, Keyword.INDESTRUCTIBLE))
            attack(biter)
            block(god to biter)
            combatDamage()
            you.does(god) { Effects.RemoveKeyword(Keyword.INDESTRUCTIBLE, it) }
            (god.onBattlefield to god.damage) shouldBe (true to 1)
            you.does(biter, god) { from, to -> Effects.DealDamage(1, to, damageSource = from) }
            god.inGraveyard shouldBe true
        }
        rule("704.5g", "that survived lethal damage by being indestructible are destroyed once they aren't") {
            val god = opponent.controls(creature(0, 4, Keyword.INDESTRUCTIBLE))
            you.resolves(damageSpell(4), god)
            you.does(god) { Effects.RemoveKeyword(Keyword.INDESTRUCTIBLE, it) }
            god.inGraveyard shouldBe true
        }
        rule("704.3", "all at once, so creatures that die together see each other die") {
            repeat(2) { you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.a(Filter.Creature).dies(); effect = gainLife() } }) }
            you.resolves(spell(Effects.DestroyAll(Filter.Creature)))
            you.life shouldBe 24
        }
        rule("704.3", "all at once, so what leaves with the creature that gave it an ability still has it") {
            you.controls(creature(1, 1) {
                staticAbility { ability = GrantTriggeredAbility(TriggeredAbility.create(Triggers.self.leaves(), gainLife()), Group(Filter.Planeswalker)) }
            })
            val jace = you.controls(planeswalker(1))
            you.resolves(spell(Effects.ForEachInGroup(Group(Filter.Permanent)) { Effects.DealDamage(1, it) }))
            (you.creatures to jace.inGraveyard) shouldBe (emptyList<Obj>() to true)
            you.life shouldBe 21
        }
        /** Gives legends +2/+0 and "when this leaves the battlefield, you gain 1 life". */
        fun legendLord() = creature(1, 1) {
            val legends = Group(Filter.Creature.legendary(), excludeSelf = true)
            staticAbility { ability = ModifyStats(2, 0, legends) }
            staticAbility { ability = GrantTriggeredAbility(TriggeredAbility.create(Triggers.self.leaves(), gainLife()), legends) }
        }
        /** Gains its controller life equal to its power when it dies. */
        fun legend(name: String) = creature(1, 1, type = "Legendary Creature — Human", name = name) {
            triggeredAbility { trigger = Triggers.self.dies(); effect = Effects.GainLife(DynamicAmounts.sourcePower()) }
        }
        rule("704.3", "all at once, so a legend that isn't kept is what it was before its lord died alongside") {
            val lord = you.controls(legendLord())
            val urza = you.controls(legend("Urza"))
            you.does(lord) { Effects.DealDamage(1, it) then Effects.CreateTokenCopyOfTarget(EffectTarget.SpecificEntity(urza.id)) }
            lord.inGraveyard shouldBe true
            choose(you.creatures.single { it.isToken })
            resolve()
            urza.inGraveyard shouldBe true
            you.life shouldBe 24
        }
        rule("704.3", "all at once, so legends of several names and players that aren't kept leave together, and with their lord") {
            val lord = you.controls(legendLord())
            you.controls(enchantment { triggeredAbility { trigger = Triggers.oneOrMore(Filter.Creature.legendary()).die(); effect = gainLife(100) } })
            val (urza, mishra) = listOf("Urza", "Mishra").map { you.controls(legend(it)) }
            val gix = opponent.controls(legend("Gix"))
            fun copy(of: Obj, controller: EffectTarget? = null) =
                Effects.CreateTokenCopyOfTarget(EffectTarget.SpecificEntity(of.id), controller = controller)
            you.does(lord) {
                Effects.DealDamage(1, it) then copy(urza) then copy(mishra) then copy(gix, EffectTarget.PlayerRef(Player.EachOpponent))
            }
            choose(urza)
            choose(mishra)
            (you.creatures.size to opponent.creatures.size) shouldBe (4 to 2)
            choose(gix)
            resolve()
            (you.creatures to opponent.creatures) shouldBe (listOf(urza, mishra) to listOf(gix))
            (you.life to opponent.life) shouldBe (128 to 24)
        }
        rule("704.3", "one check at a time, so legends spared until their exemption and lord died are chosen among only after that") {
            val lord = you.controls(legendLord())
            val exemption = you.controls(creature(1, 1) { staticAbility { ability = LegendRuleDoesNotApplyTo(Filter.Permanent) } })
            val urzas = List(2) { you.controls(legend("Urza")) }
            you.resolves(spell(Effects.ForEachInGroup(Group(Filter.Creature.nonlegendary())) { Effects.DealDamage(1, it) }))
            listOf(lord, exemption).all { it.inGraveyard } shouldBe true
            choose(urzas[0])
            resolve()
            urzas.map { it.onBattlefield } shouldBe listOf(true, false)
            you.life shouldBe 21
        }
        rule("704.4", "not in the middle of a spell: one with lethal damage takes more after a choice, then all die together") {
            fun mourner(toughness: Int) = you.controls(creature(0, toughness) { triggeredAbility { trigger = Triggers.a(Filter.Creature).dies(); effect = gainLife() } })
            val (small, big) = mourner(3) to mourner(6)
            repeat(2) { you.holds(creature(1, 1, cost = "{3}")) }
            you.does(Effects.RepeatWhile(
                Effects.Pipeline {
                    val discarded = chooseRandom(1, from = gather(Zone.HAND))
                    discard(discarded)
                    run(Patterns.Group.dealDamageToAll(DynamicAmounts.manaValueOf(discarded), Group.AllCreatures))
                },
                RepeatCondition.PlayerChooses(EffectTarget.Controller, "Again?", onlyIf = Conditions.CardsInHandAtLeast(1)),
            ))
            pending<YesNoDecision>()
            listOf(small, big).map { it.zone to it.damage } shouldBe List(2) { Zone.BATTLEFIELD to 3 }
            yes()
            resolve()
            listOf(small, big).map { it.zone } shouldBe List(2) { Zone.GRAVEYARD }
            you.life shouldBe 24
        }
        rule("704.3", "again until nothing is left to do") {
            you.controls(creature(1, 1) { staticAbility { ability = ModifyStats(1, 1, Group(Filter.Creature.youControl(), excludeSelf = true)) } }).let { lord ->
                val bear = you.controls(creature(1, 1))
                you.does(bear) { Effects.ModifyStats(-1, -1, it) }
                bear.stats shouldBe (1 to 1)
                you.resolves(destroySpell, lord)
                bear.inGraveyard shouldBe true
            }
        }
        rule("704.5g", "aren't destroyed by their damage once they have stopped being creatures") {
            val bear = opponent.controls(creature(2, 2))
            you.does(bear) { Effects.DealDamage(2, it) then Effects.BecomeArtifact(it) }
            (bear.zone to bear.isCreature) shouldBe (Zone.BATTLEFIELD to false)
        }
    }

    section("Other permanents") {
        rule("704.5i", "a planeswalker without loyalty") {
            val jace = opponent.controls(planeswalker(3))
            you.resolves(damageSpell(3), jace)
            jace.inGraveyard shouldBe true
        }
        rule("704.5j", "all but one of your legendary permanents with the same name") {
            val urza = creature(1, 1, type = "Legendary Creature — Human", name = "Urza")
            val theirs = opponent.controls(urza)
            val old = you.controls(urza)
            val new = you.resolves(urza)
            choose(new)
            listOf(theirs, old, new).map { it.onBattlefield } shouldBe listOf(true, false, true)
        }
        rule("704.5j", "but not two that each share a name only with one that isn't kept") {
            fun legend(name: String) = creature(1, 1, type = "Legendary Creature — Human", name = name)
            val (urza, mishra) = listOf("Urza", "Mishra").map { you.controls(legend(it)) }
            val both = you.resolves(legend("Urza // Mishra"))
            choose(urza)
            decision shouldBe null
            listOf(urza, mishra, both).map { it.onBattlefield } shouldBe listOf(true, true, false)
        }
        rule("611.2b", "but not one that stopped being a copy of the other before the check") {
            val urza = opponent.controls(creature(1, 1, type = "Legendary Creature — Human", name = "Urza"))
            val shifter = you.controls(creature(3, 3) {
                activatedAbility {
                    cost = Costs.Free
                    val original = target(TargetFilter.Creature.other())
                    effect = Effects.Tap(original) then Effects.EachPermanentBecomesCopyOfTarget(
                        original, affected = EffectTarget.Self, duration = Duration.WhileSourceTapped("that creature"))
                }
            })
            you.activates(shifter, urza)
            resolve()
            shifter.power shouldBe 1
            you.does(urza) { Effects.Untap(it) then Effects.GainControl(it, Duration.Permanent) }
            decision shouldBe null
            (you.creatures.toSet() to shifter.power) shouldBe (setOf(urza, shifter) to 3)
        }
        fact("nameless legendary permanents coexist, but two tokens sharing a name do not") {
            val bear = creature(2, 2)
            val hidden = List(2) { you.controls(bear).also { card -> you.does(card) { Effects.TurnFaceDown(it) } } }
            you.resolves(static(GrantSupertype("LEGENDARY", Group(Filter.NonlandPermanent))))
            decision shouldBe null
            hidden.all { "LEGENDARY" in it.types } shouldBe true
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Soldier"), count = 2))
            choose(you.tokens.first())
            you.tokens.size shouldBe 1
            hidden.all { it.onBattlefield } shouldBe true
        }
        rule("101.4", "the active player chooses first which to keep") {
            val king = creature(2, 2, type = "Legendary Creature — Human", name = "King")
            seats.forEach { it.controls(king) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            you.does(Effects.Composite(seats.map { Effects.CreateTokenCopyOfTarget(EffectTarget.SpecificEntity(it.creatures.single().id), controller = EffectTarget.SpecificEntity(it.id)) }))
            for (seat in listOf(opponent, you)) {
                decision!!.playerId shouldBe seat.id
                choose(seat.creatures.first { !it.isToken })
            }
            seats.map { it.creatures.size } shouldBe listOf(1, 1)
        }
        rule("704.5m", "an Aura attached to nothing, or to something it can't enchant") {
            val bear = you.controls(creature(2, 2))
            val (first, second) = List(2) { you.resolves(aura { }, bear) }
            you.does(bear) { Effects.GrantProtectionFromColor(Color.BLUE, it) }
            first.onBattlefield shouldBe true
            you.resolves(destroySpell, bear)
            listOf(first, second).map { it.inGraveyard } shouldBe listOf(true, true)
        }
        rule("704.5n", "Equipment only falls off") {
            val bear = you.controls(creature(2, 2))
            val sword = you.controls(equipment("{0}"))
            you.activates(sword, bear)
            resolve()
            you.resolves(destroySpell, bear)
            sword.onBattlefield shouldBe true
        }
        rule("704.5q", "+1/+1 and -1/-1 counters annihilate each other") {
            val bear = you.controls(creature(5, 5)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 3)
            you.does(bear) { Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 2, it) }
            (bear.counters(CounterType.PLUS_ONE_PLUS_ONE) to bear.counters(CounterType.MINUS_ONE_MINUS_ONE)) shouldBe (1 to 0)
        }
        rule("704.5d", "a token anywhere but the battlefield ceases to exist") {
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            val token = you.tokens.single()
            you.does(token) { Effects.ReturnToHand(it) }
            you.hand.map { it.id } shouldNotContain token.id
        }
        rule("704.5k", "of the world permanents, only the newest stays") {
            val old = you.controls(permanent("World Enchantment"))
            val new = you.resolves(permanent("World Enchantment"))
            listOf(old, new).map { it.onBattlefield } shouldBe listOf(false, true)
        }
    }

    section("An Aura on a player") {
        fun curse(enchants: TargetRequirement, text: CardBuilder.() -> Unit = {}) = aura { auraTarget = enchants; text() }
        val bear = creature(2, 2)

        rule("303.4c", "that enchants an opponent stays while its controller is one, whoever that is", players = 3) {
            for ((enchants, stays) in listOf(Targets.Opponent to false, Targets.Player to true)) {
                val curse = you.resolves(curse(enchants), opponent)
                for ((taker, remains) in listOf(thirdPlayer to true, opponent to stays)) {
                    taker.does(curse) { Effects.GainControl(it) }
                    curse.onBattlefield shouldBe remains
                }
                if (!stays) you.graveyard shouldContain curse
            }
        }
        rule("303.4c", "goes at once, though the enchanted opponent has it only for the turn") {
            val curse = you.resolves(curse(Targets.Opponent), opponent)
            opponent.does(curse) { Effects.GainControl(it, Duration.EndOfTurn) }
            curse.inGraveyard shouldBe true
        }
        rule("102.3", "goes when a teammate of the enchanted opponent has it, not one of yours", players = 4, format = Format.TwoHeadedGiant()) {
            val curse = you.resolves(curse(Targets.Opponent), seats[2])
            for ((taker, remains) in listOf(seats[1] to true, seats[3] to false)) {
                taker.does(curse) { Effects.GainControl(it) }
                curse.onBattlefield shouldBe remains
            }
        }
        rule("303.4c", "goes when that player leaves the game", players = 3) {
            val curses = listOf(Targets.Opponent, Targets.Player).map { you.resolves(curse(it), opponent) }
            opponent.does(Effects.LoseGame(EffectTarget.Controller))
            curses.map { it.inGraveyard } shouldBe listOf(true, true)
            illegal { you.casts(curse(Targets.Player), opponent) }
            illegal { you.casts(damageSpell(1), opponent) }
        }
        rule("603.10f", "sees that player lose the game, by conceding or by an effect, before it goes", players = 4) {
            val curses = listOf(opponent, thirdPlayer).map { loser ->
                you.resolves(curse(Targets.Player) { countsEach(Triggers.player(Player.EnchantedPlayer).losesGame()) }, loser)
            }
            opponent.takes { Concede(it) }
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
            curses.map { it.inGraveyard } shouldBe listOf(true, false)
            thirdPlayer.does(Effects.LoseGame(EffectTarget.Controller))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 2
            curses.map { it.inGraveyard } shouldBe listOf(true, true)
        }
        rule("702.16c", "goes when that player gains protection from it, not hexproof or shroud") {
            for (enchants in listOf(Targets.Opponent, Targets.Player)) {
                val curse = you.resolves(curse(enchants), opponent)
                val shields = listOf(GrantHexproofToController, GrantShroudToController).map { opponent.controls(static(it)) }
                illegal { you.casts(curse(enchants), opponent) }
                curse.onBattlefield shouldBe true
                shields.forEach { you.resolves(targeting(TargetFilter.Permanent) { Effects.Destroy(it) }, it) }
                val ward = opponent.controls(static(GrantProtectionToController(ProtectionScope.CardType("Enchantment"))))
                you.does(gainLife())
                curse.inGraveyard shouldBe true
                you.resolves(targeting(TargetFilter.Permanent) { Effects.Destroy(it) }, ward)
            }
        }
        rule("702.5d", "can't be on a permanent, nor one for permanents on a player") {
            val host = you.controls(bear)
            val (onPlayer, onBear) = you.resolves(curse(Targets.Opponent), opponent) to you.resolves(aura { }, host)
            val copied = you.resolves(aura { }, host) to you.resolves(curse(Targets.Player), opponent)
            you.does(onPlayer, copied.first) { it, original -> Effects.EachPermanentBecomesCopyOfTarget(original, affected = it) }
            you.does(onBear, copied.second) { it, original -> Effects.EachPermanentBecomesCopyOfTarget(original, affected = it) }
            listOf(onPlayer, onBear).map { it.inGraveyard } shouldBe listOf(true, true)
        }
        rule("303.4f", "put there without being cast, picks one it can enchant, hexproof or not", players = 4) {
            opponent.controls(static(GrantHexproofToController))
            thirdPlayer.controls(static(GrantProtectionToController(ProtectionScope.CardType("Enchantment"))))
            seats[3].does(Effects.LoseGame(EffectTarget.Controller))
            fun offered() = pending<ChooseTargetsDecision>().legalTargets.values.flatten()
            for ((enchants, hosts) in listOf(Targets.Opponent to listOf(opponent), Targets.Player to listOf(you, opponent))) {
                val curse = you.hasInGraveyard(curse(enchants))
                you.does(curse) { Effects.PutOntoBattlefield(it) }
                offered() shouldContainExactlyInAnyOrder hosts.map { it.id }
                chooseTargets(opponent)
                curse.onBattlefield shouldBe true
                you.does(curse) { Effects.CreateTokenCopyOfTarget(it) }
                offered() shouldContainExactlyInAnyOrder hosts.map { it.id }
                chooseTargets(opponent)
            }
            you.tokens.size shouldBe 2
        }
        rule("303.4i", "stays where it is when it would be put on one it can't enchant") {
            val curse = you.resolves(curse(Targets.Opponent) {
                countsEach(Triggers.self.enters())
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.ReturnSelfToBattlefieldAttached(EffectTarget.PlayerRef(Player.AnOpponent))
                }
            }, opponent)
            you.resolves(targeting(TargetFilter.Permanent) { Effects.Destroy(it) }, curse)
            resolve()
            curse.onBattlefield shouldBe true
            opponent.controls(static(GrantProtectionToController(ProtectionScope.CardType("Enchantment"))))
            you.does(gainLife())
            resolve()
            curse.inGraveyard shouldBe true
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        rule("303.4j", "moves only to one it can enchant", players = 3) {
            val curse = you.resolves(curse(Targets.Opponent), opponent)
            you.does(curse) { Effects.AttachToChosenHost(it, playerHosts = Player.Each) }
            pending<ChooseTargetsDecision>().legalTargets.values.flatten() shouldNotContain you.id
            chooseTargets(thirdPlayer)
            thirdPlayer.does(curse) { Effects.GainControl(it) }
            curse.inGraveyard shouldBe true
        }
    }
})
