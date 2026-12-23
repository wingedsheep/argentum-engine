package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PhantasmalSphereScenarioTest : ScenarioTestBase() {
    init {
        test("declining the new upkeep payment leaves an Orb sized from the last known counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Phantasmal Sphere")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            if (game.state.pendingDecision is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player1Id)).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(2, "Phantasmal Sphere") shouldBe true
            val orb = game.findPermanent("Orb Token")!!
            game.state.projectedState.getController(orb) shouldBe game.player1Id
            game.state.projectedState.getPower(orb) shouldBe 1
            game.state.projectedState.getToughness(orb) shouldBe 1
        }
    }
}
