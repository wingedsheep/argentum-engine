package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChromeCourierScenarioTest : ScenarioTestBase() {
    init {
        test("putting the revealed artifact into hand grants life") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Chrome Courier")
                .withCardOnBattlefield(1, "Plains")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Sol Ring")
                .withCardInLibrary(1, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val ring = game.findCardsInLibrary(1, "Sol Ring").single()
            game.castSpell(1, "Chrome Courier").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(ring)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 23
            game.isInHand(1, "Sol Ring") shouldBe true
            game.isInGraveyard(1, "Mountain") shouldBe true
        }
    }
}
