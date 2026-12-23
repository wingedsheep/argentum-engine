package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BlessedWineScenarioTest : ScenarioTestBase() {
    init {
        test("draw waits for the next player’s upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Blessed Wine")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInLibrary(1, "Swamp")
                .build()

            game.castSpell(1, "Blessed Wine").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 21
            game.isInHand(1, "Swamp") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
