package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OracleOfTheAlphaScenarioTest : ScenarioTestBase() {

    init {
        test("entering adds all nine cards to the library") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Oracle of the Alpha")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Plains")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Oracle of the Alpha").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.librarySize(1) shouldBe 10
            game.handSize(1) shouldBe 0
        }
    }
}
