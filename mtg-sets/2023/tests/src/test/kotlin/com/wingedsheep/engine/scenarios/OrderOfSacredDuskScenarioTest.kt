package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OrderOfSacredDuskScenarioTest : ScenarioTestBase() {

    init {
        test("both exalted instances pump the lone attacking Vampire") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Order of Sacred Dusk")
                .withCardOnBattlefield(1, "Vampire Nighthawk")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Vampire Nighthawk" to 2)).error shouldBe null

            (game.getPendingDecision() as? OrderTriggersDecision)?.let {
                game.submitDecision(TriggerOrderResponse(it.id, it.triggers.indices.toList())).error shouldBe null
            }
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Vampire Nighthawk")!!) shouldBe 4
        }
    }
}
