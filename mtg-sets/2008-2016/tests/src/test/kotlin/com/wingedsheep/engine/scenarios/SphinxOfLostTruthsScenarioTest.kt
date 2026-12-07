package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

/**
 * Sphinx of Lost Truths (ZEN #69) — "When this creature enters, draw three cards. Then if it
 * wasn't kicked, discard three cards." The kicked check gates only the discard, at resolution.
 */
class SphinxOfLostTruthsScenarioTest : ScenarioTestBase() {
    private fun setup(islands: Int) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Sphinx of Lost Truths")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Island")
        .withLandsOnBattlefield(1, "Island", islands)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("kicked, it draws three cards and discards nothing") {
            val game = setup(7)
            val sphinx = game.findCardsInHand(1, "Sphinx of Lost Truths").single()
            game.execute(CastSpell(game.player1Id, sphinx, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            (game.findPermanent("Sphinx of Lost Truths") != null) shouldBe true
            game.handSize(1) shouldBe 3
        }

        test("unkicked, it draws three cards then discards three") {
            val game = setup(5)
            game.castSpell(1, "Sphinx of Lost Truths").error shouldBe null
            game.resolveStack()

            // The three drawn cards are the whole hand, so the discard takes them all without a choice.
            game.handSize(1) shouldBe 0
            game.findCardsInGraveyard(1, "Island").size shouldBe 3
        }
    }
}
