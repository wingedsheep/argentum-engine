package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Oculus (MBS #29) — {1}{U} Creature — Phyrexian Homunculus, 1/1.
 *
 * "When this creature dies, you may draw a card."
 */
class OculusScenarioTest : ScenarioTestBase() {

    private fun killOculus(): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Oculus")
            .withCardInHand(1, "Shock")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withCardInLibrary(1, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        game.castSpell(1, "Shock", game.findPermanent("Oculus")!!).error shouldBe null
        game.resolveStack()
        game.isInGraveyard(1, "Oculus") shouldBe true
        withClue("the dies trigger asks whether to draw") { game.hasPendingDecision() shouldBe true }
        return game
    }

    init {
        context("Oculus") {
            test("dying lets you draw a card") {
                val game = killOculus()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()
                game.handSize(1) shouldBe 1
                game.librarySize(1) shouldBe 0
            }

            test("declining leaves the library alone") {
                val game = killOculus()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()
                game.handSize(1) shouldBe 0
                game.librarySize(1) shouldBe 1
            }
        }
    }
}
