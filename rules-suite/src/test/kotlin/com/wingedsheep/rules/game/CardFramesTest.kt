package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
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

/** Permanents that change as the game goes on: Sagas, Classes, Cases, Sieges and planeswalkers. */
class CardFramesTest : RulesTest({

    section("Saga") {
        rule("715.3c", "gains a lore counter as it enters and as each of your main phases begins, and is sacrificed after its last chapter") {
            val saga = you.resolves(permanent("Enchantment — Saga") {
                sagaChapter(1) { effect = gainLife(1) }
                sagaChapter(2) { effect = gainLife(10) }
            })
            (you.life to saga.counters(CounterType.LORE)) shouldBe (21 to 1)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.life shouldBe 21
            advanceTo(Step.PRECOMBAT_MAIN, you)
            saga.onBattlefield shouldBe true
            resolve()
            (you.life to saga.inGraveyard) shouldBe (31 to true)
        }
        rule("715.2b", "two counters at once trigger both chapters") {
            val saga = you.resolves(permanent("Enchantment — Saga") {
                (1..3).forEach { sagaChapter(it) { effect = gainLife() } }
            })
            you.does(saga) { Effects.AddCounters(CounterType.LORE, 2, it) }
            resolve()
            you.life shouldBe 23
        }
        rule("715.3c", "that lost its abilities gains no lore counters, and is not sacrificed for the ones it has") {
            val saga = you.holds(land("Enchantment Land — Saga") {
                sagaChapter(1) { effect = gainLife(1) }
                sagaChapter(2) { effect = gainLife(10) }
            })
            you.plays(saga)
            resolve()
            opponent.controls(static(SetLandTypesForGroup(Group(Filter.NonbasicLand), setOf("Mountain"))))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            (you.life to saga.counters(CounterType.LORE)) shouldBe (21 to 1)
            you.does(saga) { Effects.AddCounters(CounterType.LORE, 2, it) }
            resolve()
            Triple(you.life, saga.counters(CounterType.LORE), saga.onBattlefield) shouldBe Triple(21, 3, true)
        }
        rule("715.4", "is sacrificed at once when it gets its abilities back with enough counters") {
            val saga = you.resolves(permanent("Enchantment — Saga") {
                sagaChapter(1) { effect = gainLife(1) }
                sagaChapter(2) { effect = gainLife(10) }
            })
            val silence = opponent.controls(static(LoseAllAbilities(Group(Filter.Enchantment.withSubtype(Subtype.SAGA)))))
            you.does(saga) { Effects.AddCounters(CounterType.LORE, 1, it) }
            saga.onBattlefield shouldBe true
            you.does(silence) { Effects.Destroy(it) }
            (you.life to saga.inGraveyard) shouldBe (21 to true)
        }
        rule("715.4", "stays until its last chapter has resolved, also when that chapter was given a target") {
            val bears = List(2) { opponent.controls(creature(2, 2)) }
            val saga = you.casts(permanent("Enchantment — Saga") {
                sagaChapter(1) { val t = target(TargetFilter.Creature); effect = Effects.Destroy(t) }
            })
            resolveTop()
            chooseTargets(bears.first())
            (stackSize to saga.onBattlefield) shouldBe (1 to true)
            resolveTop()
            (bears.first().inGraveyard to saga.inGraveyard) shouldBe (true to true)
        }
        rule("715.4", "is sacrificed while an ability of its own that isn't a chapter is on the stack") {
            val saga = you.casts(creature(2, 2, type = "Enchantment Creature — Saga Bear") {
                sagaChapter(1) { effect = gainLife(1) }
                triggeredAbility { trigger = Triggers.you.gainsLife(); effect = Effects.DrawCards(1) }
            })
            resolveTop()
            (stackSize to saga.onBattlefield) shouldBe (1 to true)
            resolveTop()
            (stackSize to saga.inGraveyard) shouldBe (1 to true)
        }
        rule("715.3c", "advances for whoever controls it, and that player controls its chapters") {
            val saga = you.resolves(permanent("Enchantment — Saga") {
                (1..3).forEach { sagaChapter(it) { effect = gainLife() } }
            })
            opponent.does(saga) { Effects.GainControl(it) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            resolve()
            Triple(you.life, opponent.life, saga.counters(CounterType.LORE)) shouldBe Triple(21, 21, 2)
        }
    }

    section("Class") {
        rule("717.2a", "gains levels one at a time, at sorcery speed, keeping earlier ones") {
            val school = you.resolves(permanent("Enchantment — Class") {
                staticAbility { ability = ModifyStats(1, 0, Group(Filter.Creature.youControl())) }
                classLevel(2, "{1}") { staticAbility { ability = ModifyStats(0, 1, Group(Filter.Creature.youControl())) } }
                classLevel(3, "{1}") { staticAbility { ability = GrantKeyword(Keyword.FLYING, Group(Filter.Creature.youControl())) } }
            })
            val bear = you.controls(creature(1, 1))
            fun levelUp() {
                val up = driver.legalActions(you.id).map { it.action }.filterIsInstance<ActivateAbility>().single { it.sourceId == school.id }
                you.takes("{1}") { up.copy(paymentStrategy = PaymentStrategy.FromPool) }
                resolve()
            }
            bear.stats shouldBe (2 to 1)
            levelUp()
            (bear.stats to (bear has Keyword.FLYING)) shouldBe ((2 to 2) to false)
            levelUp()
            (bear.stats to (bear has Keyword.FLYING)) shouldBe ((2 to 2) to true)
        }
        rule("400.7", "gains no level from an ability of the Class it was before it left and came back") {
            val school = you.resolves(permanent("Enchantment — Class") {
                classLevel(2, "{1}") { staticAbility { ability = ModifyStats(1, 1, Group(Filter.Creature.youControl())) } }
            })
            val bear = you.controls(creature(1, 1))
            val up = driver.legalActions(you.id).map { it.action }.filterIsInstance<ActivateAbility>().single { it.sourceId == school.id }
            you.takes("{1}") { up.copy(paymentStrategy = PaymentStrategy.FromPool) }
            opponent.does(school) { Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD) }
            resolve()
            bear.stats shouldBe (1 to 1)
        }
    }

    section("Case") {
        rule("720.3a", "is solved at your end step if its condition is met, and stays solved") {
            you.controls(permanent("Enchantment — Case") {
                toSolve(Conditions.YouControl(Filter.Creature))
                staticAbility { condition = Conditions.SourceIsSolved; ability = ModifyStats(1, 1, Group(Filter.Creature)) }
            })
            advanceToNextTurn()
            advanceToNextTurn()
            val bear = you.controls(creature(1, 1))
            advanceTo(Step.END)
            resolve()
            bear.stats shouldBe (2 to 2)
            you.resolves(destroySpell, bear)
            opponent.controls(creature(1, 1)).stats shouldBe (2 to 2)
        }
    }

    section("Split card") {
        val duskDawn = card("Dusk // Dawn") {
            layout = CardLayout.SPLIT
            face("Dusk") { manaCost = "{U}"; typeLine = "Instant"; spell { effect = gainLife() } }
            face("Dawn") { manaCost = "{R}"; typeLine = "Instant"; spell { effect = gainLife() } }
        }
        rule("709.4b", "is every color of its halves in a library") {
            val split = you.hasOnTopOfLibrary(duskDawn)
            you.hasOnTopOfLibrary(creature(1, 1, cost = "{U}"))
            you.does(Patterns.Library.searchLibrary(Filter.Multicolored, reveal = true))
            pending<SelectCardsDecision>().options shouldBe listOf(split.id)
            choose(split)
            split.zone shouldBe Zone.HAND
        }
        rule("709.3b", "is only the colors of the half that was cast on the stack") {
            val split = you.casts(duskDawn, paying = "{U}") { copy(faceIndex = 0) }
            fun countering(filter: Filter) = targeting(TargetFilter(filter, zone = Zone.STACK)) { Effects.CounterSpell() }
            illegal { opponent.casts(countering(Filter.Multicolored), split) }
            opponent.resolves(countering(Filter.Any.withColor(Color.BLUE)), split)
            (split.zone to you.life) shouldBe (Zone.GRAVEYARD to 20)
        }
    }
    section("Room") {
        rule("709.5", "has only the abilities of the doors that are unlocked, replacement effects too") {
            val room = you.casts(card("Hall // Pit") {
                layout = CardLayout.SPLIT
                face("Hall") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face("Pit") { manaCost = "{1}"; typeLine = "Enchantment — Room"; replacementEffect(ModifyLifeGain(multiplier = 1, modifier = 2)) }
            }, paying = "{1}") { copy(faceIndex = 0) }
            resolve()
            you.does(gainLife())
            you.life shouldBe 21
            you.takes(paying = "{1}") { UnlockRoomDoor(it, room.id, RoomFaceId("Pit"), PaymentStrategy.FromPool) }
            you.does(gainLife())
            you.life shouldBe 24
        }
    }
    section("Siege") {
        rule("310.12b", "is attacked by its controller, and cast transformed when its last defense counter goes") {
            val siege = you.casts(CardDefinition.doubleFacedPermanent(
                frontFace = permanent("Battle — Siege") { startingDefense = 3 },
                backFace = creature(4, 4, cost = "", name = "Reward"),
            ))
            resolveTop()
            if (decision != null) chooseOption(0)
            attack(you.controls(creature(3, 3)), defender = siege)
            advanceToDecision()
            yes()
            resolve()
            you.creatures.map { it.name } shouldContain "Reward"
        }
        rule("310.11", "gets a new protector when its protector leaves the game", players = 4) {
            val siege = you.casts(permanent("Battle — Siege") { startingDefense = 3 })
            resolveTop()
            chooseOption(0)
            opponent.does(Effects.LoseGame(EffectTarget.Controller))
            chooseOption(1)
            val guard = seats[3].controls(creature(0, 4))
            val raider = you.controls(creature(1, 1))
            attack(raider, defender = siege)
            advanceTo(Step.DECLARE_BLOCKERS)
            block(guard to raider)
        }
        rule("120.3h", "loses a defense counter for each damage dealt to it") {
            val siege = you.resolves(permanent("Battle — Siege") { startingDefense = 5 })
            you.does(siege) { Effects.DealDamage(2, it) }
            siege.counters(CounterType.DEFENSE) shouldBe 3
            attack(you.controls(creature(2, 2)), defender = siege)
            combatDamage()
            siege.counters(CounterType.DEFENSE) shouldBe 1
        }
        rule("506.4c", "that is gone leaves its attackers attacking nothing") {
            val siege = you.resolves(permanent("Battle — Siege") { startingDefense = 5 })
            val raider = you.controls(creature(2, 2))
            val guard = opponent.controls(creature(0, 3))
            attack(raider, defender = siege)
            you.does(siege) { Effects.Destroy(it) }
            block(guard to raider)
            combatDamage()
            (guard.damage to opponent.life) shouldBe (2 to 20)
        }
        rule("508.1a", "can't attack or block, even as a creature") {
            val siege = you.resolves(permanent("Battle — Siege") { startingDefense = 5 })
            you.does(siege) { Effects.BecomeCreature(it, 3, 3) }
            siege.isCreature shouldBe true
            illegal { attack(siege) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.does(siege) { Effects.BecomeCreature(it, 3, 3) }
            val raider = opponent.controls(creature(2, 2))
            attack(raider)
            illegal { block(siege to raider) }
        }
        rule("310.12b", "without a back face is exiled when it is defeated, and stays there") {
            val siege = you.resolves(permanent("Battle — Siege") { startingDefense = 1 })
            you.does(siege) { Effects.DealDamage(1, it) }
            resolve()
            yes()
            siege.zone shouldBe Zone.EXILE
        }
        rule("506.4c", "that changes hands is out of combat, so its attackers don't damage it or anyone") {
            val siege = you.resolves(permanent("Battle — Siege") { startingDefense = 5 })
            attack(you.controls(creature(2, 2)), defender = siege)
            opponent.does(siege) { Effects.GainControl(it) }
            combatDamage()
            listOf(siege.counters(CounterType.DEFENSE), you.life, opponent.life) shouldBe listOf(5, 20, 20)
        }
        rule("506.4c", "that is gone takes no damage from attackers nobody blocked, and neither does its protector") {
            val siege = you.resolves(permanent("Battle — Siege") { startingDefense = 5 })
            val raider = you.controls(creature(2, 2))
            attack(raider, defender = siege)
            opponent.does(siege) { Effects.ReturnToHand(it) }
            combatDamage()
            (you.life to opponent.life) shouldBe (20 to 20)
        }
    }

    section("Planeswalker") {
        rule("306.5b", "enters with its loyalty, pays with it, and can't go below 0") {
            val jace = you.resolves(card("Jace") {
                manaCost = "{0}"; typeLine = "Legendary Planeswalker — Jace"; startingLoyalty = 3
                loyaltyAbility(+1) { effect = gainLife() }
                loyaltyAbility(-5) { effect = gainLife(10) }
            })
            jace.counters(CounterType.LOYALTY) shouldBe 3
            illegal { you.activates(jace, index = 1) }
            you.activates(jace)
            jace.counters(CounterType.LOYALTY) shouldBe 4
        }
        rule("107.3m", "enters with X loyalty counters") {
            you.resolves(permanent("Legendary Planeswalker — Nissa", "{X}{G}") { loyaltyIsX = true }, x = 4, paying = "{4}{G}")
                .counters(CounterType.LOYALTY) shouldBe 4
        }
    }
})
