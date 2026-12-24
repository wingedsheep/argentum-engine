package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MaularTheNextEvolutionScenarioTest : ScenarioTestBase() {

    init {
        test("Maular doubles its own stats only when attacking") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Maular, the Next Evolution")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Maular, the Next Evolution" to 2)).error shouldBe null

            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Maular, the Next Evolution")!!) shouldBe 20
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
