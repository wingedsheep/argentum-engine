package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Dream Stalker — when it enters, return a permanent you control to its owner's hand (not targeted). */
class DreamStalkerScenarioTest : ScenarioTestBase() {
    init {
        test("returns the chosen permanent you control to hand") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Dream Stalker")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()

            game.castSpell(1, "Dream Stalker").error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Dream Stalker") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
