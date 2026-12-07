package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Messenger Falcons (Alara Reborn #145) — {2}{G/U}{W} Creature — Bird 2/2.
 *
 * "Flying. When this creature enters, draw a card."
 */
class MessengerFalconsScenarioTest : ScenarioTestBase() {
    init {
        test("casting it with the hybrid paid by blue draws a card on entering") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Messenger Falcons")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Messenger Falcons").error shouldBe null
            game.resolveStack()

            val falcons = game.findPermanent("Messenger Falcons")!!
            game.state.projectedState.hasKeyword(falcons, Keyword.FLYING) shouldBe true
            game.handSize(1) shouldBe 1
            game.librarySize(1) shouldBe 0
        }
    }
}
