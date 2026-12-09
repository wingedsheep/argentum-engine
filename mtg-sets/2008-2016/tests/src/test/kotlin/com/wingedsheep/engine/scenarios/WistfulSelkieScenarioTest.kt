package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Wistful Selkie (EVE #165) — {G/U}{G/U}{G/U} Creature — Merfolk Wizard 2/2.
 *
 *   When this creature enters, draw a card.
 */
class WistfulSelkieScenarioTest : ScenarioTestBase() {

    init {
        test("entering draws a card") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Wistful Selkie")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Island", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Wistful Selkie").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Wistful Selkie") shouldBe true
            game.handSize(1) shouldBe 1
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }
    }
}
