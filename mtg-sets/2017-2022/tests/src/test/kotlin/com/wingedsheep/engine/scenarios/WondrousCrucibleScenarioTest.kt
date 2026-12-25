package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WondrousCrucibleScenarioTest : ScenarioTestBase() {
    init {
        test("end step mills before it exiles the only nonland and offers the copy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wondrous Crucible")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInExile(1, "Hill Giant") shouldBe true
            game.hasPendingDecision() shouldBe true
            game.skipSelection().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe false
        }
    }
}
