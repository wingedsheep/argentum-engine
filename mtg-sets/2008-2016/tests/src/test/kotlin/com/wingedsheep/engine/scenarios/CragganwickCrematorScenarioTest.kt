package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Cragganwick Cremator (SHM #87) — "When this creature enters, discard a card at random. If you
 * discard a creature card this way, this creature deals damage equal to that card's power to
 * target player or planeswalker."
 *
 * A one-card hand makes the random discard deterministic: the power is read off the discarded
 * card in the graveyard, and a noncreature discard deals nothing.
 */
class CragganwickCrematorScenarioTest : ScenarioTestBase() {

    init {
        context("Cragganwick Cremator") {

            fun board(otherCard: String) = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Cragganwick Cremator")
                .withCardInHand(1, otherCard)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            test("discarding a creature card deals its power to the target player") {
                val game = board("Hill Giant")

                game.castSpell(1, "Cragganwick Cremator").error shouldBe null
                game.resolveStack()
                if (game.hasPendingDecision()) game.selectTargets(listOf(game.player2Id))
                game.resolveStack()

                game.isInGraveyard(1, "Hill Giant") shouldBe true
                game.getLifeTotal(2) shouldBe 17
            }

            test("discarding a noncreature card deals no damage") {
                val game = board("Shock")

                game.castSpell(1, "Cragganwick Cremator").error shouldBe null
                game.resolveStack()
                if (game.hasPendingDecision()) game.selectTargets(listOf(game.player2Id))
                game.resolveStack()

                game.isInGraveyard(1, "Shock") shouldBe true
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
