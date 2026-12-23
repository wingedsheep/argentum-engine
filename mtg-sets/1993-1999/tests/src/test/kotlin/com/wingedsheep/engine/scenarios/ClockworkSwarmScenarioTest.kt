package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ClockworkSwarmScenarioTest : ScenarioTestBase() {
    init {
        test("the blocker restriction and loss of a counter at end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Clockwork Swarm")
                .withCardOnBattlefield(2, "Wall of Stone")
                .build()
            val id = game.findPermanent("Clockwork Swarm")!!
            game.state = game.state.updateEntity(id) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ZERO to 4)))
            }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Clockwork Swarm" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            (game.declareBlockers(mapOf("Wall of Stone" to listOf("Clockwork Swarm"))).error != null) shouldBe true
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
            game.state.projectedState.getPower(id) shouldBe 3
        }
    }
}
