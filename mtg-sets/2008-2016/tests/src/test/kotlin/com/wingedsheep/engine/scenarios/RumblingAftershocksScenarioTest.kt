package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Rumbling Aftershocks (WWK #89) — {4}{R} Enchantment. "Whenever you cast a kicked spell, you may
 * have this enchantment deal damage to any target equal to the number of times that spell was
 * kicked."
 *
 * Everflowing Chalice (multikicker {2}) is the multikicked spell; Murasa Sproutling (kicker {1}{G})
 * the singly kicked one; Wastescape Battlemage (kicker {G} and/or {1}{U}) is kicked twice by paying both.
 */
class RumblingAftershocksScenarioTest : ScenarioTestBase() {

    private fun TestGame.acceptTriggerAt(target: EntityId) {
        selectTargets(listOf(target)).error shouldBe null
        resolveStack()
        hasPendingDecision() shouldBe true
        answerYesNo(true).error shouldBe null
    }

    init {
        test("a spell multikicked twice deals 2") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Rumbling Aftershocks")
                .withCardInHand(1, "Everflowing Chalice")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val chalice = game.findCardsInHand(1, "Everflowing Chalice").single()
            game.execute(
                CastSpell(game.player1Id, chalice, declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 2)
            ).error shouldBe null
            game.acceptTriggerAt(game.player2Id)
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.findPermanent("Everflowing Chalice") shouldNotBe null
        }

        test("a spell kicked once deals 1") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Rumbling Aftershocks")
                .withCardInHand(1, "Murasa Sproutling")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val sproutling = game.findCardsInHand(1, "Murasa Sproutling").single()
            game.execute(CastSpell(game.player1Id, sproutling, declaredCostSlot = ChoiceSlot.KICKED))
                .error shouldBe null
            game.acceptTriggerAt(game.player2Id)
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 19
        }

        test("a spell with both of its two kicker costs paid deals 2") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Rumbling Aftershocks")
                .withCardInHand(1, "Wastescape Battlemage")
                .withLandsOnBattlefield(1, "Snow-Covered Wastes", 1)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(1, "Island", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            // The opponent has no permanents, so the Battlemage's own kicker triggers have no targets.
            val bothKickers = game.getLegalActions(1)
                .single { it.description == "Cast Wastescape Battlemage (Kicked {G} + {1}{U})" }
            game.execute(bothKickers.action).error shouldBe null
            game.acceptTriggerAt(game.player2Id)
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
        }

        test("an unkicked spell doesn't trigger it") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Rumbling Aftershocks")
                .withCardInHand(1, "Everflowing Chalice")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val chalice = game.findCardsInHand(1, "Everflowing Chalice").single()
            game.execute(CastSpell(game.player1Id, chalice)).error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 20
        }

        test("the count survives the kicked spell being countered in response") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Rumbling Aftershocks")
                .withCardInHand(1, "Everflowing Chalice")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardInHand(2, "Cancel")
                .withLandsOnBattlefield(2, "Island", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val chalice = game.findCardsInHand(1, "Everflowing Chalice").single()
            game.execute(
                CastSpell(game.player1Id, chalice, declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 3)
            ).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null

            // Player 1 passes with the trigger on top; Player 2 counters the Chalice above it.
            game.passPriority().error shouldBe null
            game.castSpellTargetingStackSpell(2, "Cancel", "Everflowing Chalice").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Everflowing Chalice") shouldBe true

            game.hasPendingDecision() shouldBe true
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 17
        }

        test("declining deals no damage") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Rumbling Aftershocks")
                .withCardInHand(1, "Everflowing Chalice")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val chalice = game.findCardsInHand(1, "Everflowing Chalice").single()
            game.execute(
                CastSpell(game.player1Id, chalice, declaredCostSlot = ChoiceSlot.KICKED, declaredCostTimes = 1)
            ).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 20
        }
    }
}
