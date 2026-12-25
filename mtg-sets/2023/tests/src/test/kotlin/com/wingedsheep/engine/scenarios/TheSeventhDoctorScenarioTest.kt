package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheSeventhDoctorScenarioTest : ScenarioTestBase() {
    init {
        test("a correct guess leaves the card in hand and creates a Clue") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Seventh Doctor")
                .withCardInHand(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("The Seventh Doctor" to 2)).error shouldBe null
            game.resolveStack()

            val bear = game.findCardsInHand(1, "Grizzly Bears").single()
            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(listOf(bear)).error shouldBe null
            }
            val question = game.getPendingDecision() as YesNoDecision
            question.playerId shouldBe game.player2Id

            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.findPermanents("Clue").size shouldBe 1
        }

        test("a wrong guess permits a free spell in combat without a Clue") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Seventh Doctor")
                .withCardInHand(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("The Seventh Doctor" to 2)).error shouldBe null
            game.resolveStack()

            val bear = game.findCardsInHand(1, "Grizzly Bears").single()
            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(listOf(bear)).error shouldBe null
            }
            val question = game.getPendingDecision() as YesNoDecision
            question.playerId shouldBe game.player2Id

            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.findPermanents("Clue").size shouldBe 0
        }
    }
}
