package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AurochsScenarioTest : ScenarioTestBase() {
    init {
        test("also counts an attacking changeling") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aurochs")
                .withCardOnBattlefield(1, "Mirror Entity")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Aurochs" to 2, "Mirror Entity" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Aurochs")!!) shouldBe 3
        }
    }
}
