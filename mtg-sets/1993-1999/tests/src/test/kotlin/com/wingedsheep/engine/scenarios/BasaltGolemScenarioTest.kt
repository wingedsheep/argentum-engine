package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BasaltGolemScenarioTest : ScenarioTestBase() {
    init {
        test("the surviving blocker is sacrificed for a Wall at end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Basalt Golem", summoningSickness = false)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Basalt Golem" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Basalt Golem"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            val wall = game.state.getBattlefield().single { game.state.projectedState.getController(it) == game.player2Id }
            game.state.projectedState.getPower(wall) shouldBe 0
            game.state.projectedState.getToughness(wall) shouldBe 2
            game.state.projectedState.hasType(wall, "ARTIFACT") shouldBe true
        }
    }
}
