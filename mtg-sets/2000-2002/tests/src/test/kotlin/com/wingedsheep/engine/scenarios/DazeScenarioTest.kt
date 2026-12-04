package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

class DazeScenarioTest : ScenarioTestBase() {

    private fun bearsOnStack(forests: Int, defenderLand: String) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Forest", forests)
        .withCardInHand(2, "Daze")
        .withLandsOnBattlefield(2, defenderLand, 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()
        .also { game ->
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.passPriority()
        }

    private fun TestGame.dazeByReturning(landName: String): ExecutionResult {
        val daze = findCardsInHand(2, "Daze").single()
        val bears = state.stack.single { state.getEntity(it)?.get<CardComponent>()?.name == "Grizzly Bears" }
        val land = state.getBattlefield(player2Id).single { state.getEntity(it)?.get<CardComponent>()?.name == landName }
        return execute(
            CastSpell(
                playerId = player2Id,
                cardId = daze,
                targets = listOf(ChosenTarget.Spell(bears)),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
                additionalCostPayment = AdditionalCostPayment(bouncedPermanents = listOf(land))
            )
        )
    }

    init {
        test("returning an Island casts Daze and counters the spell when its controller declines to pay") {
            val game = bearsOnStack(forests = 3, defenderLand = "Island")
            game.dazeByReturning("Island").error shouldBe null

            game.isInHand(2, "Island") shouldBe true
            game.isOnBattlefield("Island") shouldBe false

            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(false)
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Daze") shouldBe true
        }

        test("the spell resolves when its controller pays {1}") {
            val game = bearsOnStack(forests = 3, defenderLand = "Island")
            game.dazeByReturning("Island").error shouldBe null

            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true)
            game.getPendingDecision().shouldBeInstanceOf<SelectManaSourcesDecision>()
            game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("a land that isn't an Island can't pay the alternative cost") {
            val game = bearsOnStack(forests = 2, defenderLand = "Plains")
            game.dazeByReturning("Plains").error shouldNotBe null

            game.isOnBattlefield("Plains") shouldBe true
            game.isInHand(2, "Daze") shouldBe true
        }
    }
}
