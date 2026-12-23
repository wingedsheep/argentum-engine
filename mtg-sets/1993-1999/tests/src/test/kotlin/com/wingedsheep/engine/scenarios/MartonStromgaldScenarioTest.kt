package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MartonStromgaldScenarioTest : ScenarioTestBase() {
    init {
        test("each other attacker counts itself and leaves Márton out") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Márton Stromgald")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Márton Stromgald" to 2, "Hill Giant" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Márton Stromgald")!!) shouldBe 1
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 4
            projected.getPower(game.findPermanent("Hill Giant")!!) shouldBe 5
        }
    }
}
