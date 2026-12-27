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
            illegal { you.casts(card) }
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
})
