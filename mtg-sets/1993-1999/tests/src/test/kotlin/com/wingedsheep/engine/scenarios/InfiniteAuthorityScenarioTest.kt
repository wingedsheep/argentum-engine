package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Infinite Authority — "Whenever enchanted creature blocks or becomes blocked by
 * a creature with toughness 3 or less, destroy the other creature at end of combat. At the beginning
 * of the next end step, if that creature was destroyed this way, put a +1/+1 counter on the first
 * creature."
 *
 * A delayed trigger that creates a delayed trigger: the cases pin that the partner dies at end of
 * combat (after damage), that the counter waits for the end step, that it lands only when the
 * destroy actually destroyed something (an indestructible partner gives nothing), that the
 * toughness filter excludes bigger partners, and that "the first creature" stays the creature that
 * blocked even after the Aura is gone.
 */
class InfiniteAuthorityScenarioTest : ScenarioTestBase() {

    private fun TestGame.plusOneCounters(name: String): Int =
        state.getEntity(findPermanent(name)!!)?.get<CountersComponent>()
            ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    /** Player 2 attacks with [attacker] into Player 1's enchanted Wall of Granite, which blocks it. */
    private fun blockWithEnchantedWall(attacker: String): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Wall of Granite")
            .withCardAttachedTo(1, "Infinite Authority", "Wall of Granite")
            .withCardOnBattlefield(2, attacker)
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf(attacker to 1)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareBlockers(mapOf("Wall of Granite" to listOf(attacker))).error shouldBe null
        return game
    }

    init {
        // Attaches the one Aura in play to the target creature.
        cardRegistry.register(card("Move The Attachment") {
            manaCost = "{0}"
            typeLine = "Instant"
            spell {
                val creature = target(TargetFilter.Creature)
                effect = Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Enchantment),
                    Effects.AttachTargetEquipmentToCreature(EffectTarget.IterationEntity, creature)
                )
            }
        })

        context("Infinite Authority") {

            test("the blocked attacker dies at end of combat and the Wall gets a counter at the end step") {
                val game = blockWithEnchantedWall("Centaur Courser")

                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                withClue("the 3/3 survived combat damage, then the end-of-combat trigger destroyed it") {
                    game.isInGraveyard(2, "Centaur Courser") shouldBe true
                }
                withClue("the counter waits for the end step") { game.plusOneCounters("Wall of Granite") shouldBe 0 }

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.plusOneCounters("Wall of Granite") shouldBe 1
            }

            test("the first creature is the one that blocked, even after the Aura moved in response") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Wall of Granite")
                    .withCardAttachedTo(1, "Infinite Authority", "Wall of Granite")
                    .withCardOnBattlefield(1, "Craw Wurm")
                    .withCardInHand(1, "Move The Attachment")
                    .withCardOnBattlefield(2, "Centaur Courser")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Centaur Courser" to 1)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Wall of Granite" to listOf("Centaur Courser"))).error shouldBe null
                if (game.state.priorityPlayerId != game.player1Id) game.passPriority()
                game.castSpell(1, "Move The Attachment", game.findPermanent("Craw Wurm")!!).error shouldBe null

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.isInGraveyard(2, "Centaur Courser") shouldBe true
                game.plusOneCounters("Wall of Granite") shouldBe 1
                game.plusOneCounters("Craw Wurm") shouldBe 0
            }

            test("a partner with toughness 4 or more does not trigger it") {
                val game = blockWithEnchantedWall("Craw Wurm")

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.isOnBattlefield("Craw Wurm") shouldBe true
                game.plusOneCounters("Wall of Granite") shouldBe 0
            }

            test("an indestructible partner isn't destroyed this way, so no counter") {
                val game = blockWithEnchantedWall("Darksteel Myr")

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.isOnBattlefield("Darksteel Myr") shouldBe true
                withClue("the end-step half is conditional on the destroy") {
                    game.plusOneCounters("Wall of Granite") shouldBe 0
                }
            }

            test("when the enchanted attacker becomes blocked by a partner that dies in combat, no counter") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Craw Wurm")
                    .withCardAttachedTo(1, "Infinite Authority", "Craw Wurm")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Craw Wurm" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Craw Wurm"))).error shouldBe null

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                withClue("combat damage killed the Bears, so the end-of-combat destroy destroyed nothing") {
                    game.plusOneCounters("Craw Wurm") shouldBe 0
                }
            }

            test("the first creature still gets the counter after the Aura has left") {
                val game = blockWithEnchantedWall("Centaur Courser")

                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.isInGraveyard(2, "Centaur Courser") shouldBe true
                val aura = game.findPermanent("Infinite Authority")!!
                game.state = game.zones.moveToZone(game.state, aura, Zone.GRAVEYARD).state

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()
                withClue("'the first creature' was fixed when the block triggered, not re-read off the Aura") {
                    game.plusOneCounters("Wall of Granite") shouldBe 1
                }
            }
        }
    }
}
