package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EligethCrossroadsAugurScenarioTest : ScenarioTestBase() {
    init {
        test("replaces all of a scry before offering any library choices") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Eligeth, Crossroads Augur")
                .withCardInHand(1, "Preordain")
                .withLandsOnBattlefield(1, "Island", 1)
                .apply { repeat(4) { withCardInLibrary(1, "Plains") } }
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Preordain").error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.state.getHand(game.player1Id).size shouldBe 3
            game.findCardsInLibrary(1, "Plains").size shouldBe 1
        }
    }
}
