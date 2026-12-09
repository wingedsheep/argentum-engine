package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Prince of Thralls: "Whenever a permanent an opponent controls is put into a graveyard, put that
 * card onto the battlefield under your control unless that opponent pays 3 life."
 *
 * Pins that the dead permanent's last-known controller (not Prince's controller) is the one asked
 * to pay, that declining hands the card to Prince's controller, and that paying leaves it in the
 * graveyard.
 */
class PrinceOfThrallsScenarioTest : ScenarioTestBase() {

    private fun setUp(opponentLife: Int = 20) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Prince of Thralls")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withLifeTotal(2, opponentLife)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.boltOpposingBears() {
        castSpell(1, "Lightning Bolt", findPermanent("Grizzly Bears")!!).error shouldBe null
        resolveStack()
    }

    init {
        test("the opponent declines to pay: the card enters under Prince's controller's control") {
            val game = setUp()
            game.boltOpposingBears()

            withClue("the dead permanent's controller is offered the 3 life") {
                game.state.pendingDecision?.playerId shouldBe game.player2Id
            }
            game.answerYesNo(false)

            val bears = game.findPermanent("Grizzly Bears")
            withClue("Grizzly Bears returned to the battlefield") { (bears != null) shouldBe true }
            game.state.projectedState.getController(bears!!) shouldBe game.player1Id
            game.isInGraveyard(2, "Grizzly Bears") shouldBe false
            game.getLifeTotal(2) shouldBe 20
        }

        test("the opponent pays 3 life: the card stays in its owner's graveyard") {
            val game = setUp()
            game.boltOpposingBears()
            game.answerYesNo(true)

            game.getLifeTotal(2) shouldBe 17
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }

        test("an opponent with less than 3 life can't pay, so the card comes over without a choice") {
            val game = setUp(opponentLife = 2)
            game.boltOpposingBears()

            game.hasPendingDecision() shouldBe false
            val bears = game.findPermanent("Grizzly Bears")
            withClue("Grizzly Bears returned to the battlefield") { (bears != null) shouldBe true }
            game.state.projectedState.getController(bears!!) shouldBe game.player1Id
            game.getLifeTotal(2) shouldBe 2
        }
    }
}
