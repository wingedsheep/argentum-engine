package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class ParadoxZoneScenarioTest : ScenarioTestBase() {
    init {
        test("double before measuring and read the current growth count") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Paradox Zone")
                .withLandsOnBattlefield(1, "Forest", 5)
                .build()
            game.castSpell(1, "Paradox Zone").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Fractal Token")!!) shouldBe 2
        }
    }
}
