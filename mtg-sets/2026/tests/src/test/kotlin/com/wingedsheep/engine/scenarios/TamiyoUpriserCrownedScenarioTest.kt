package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TamiyoUpriserCrownedScenarioTest : ScenarioTestBase() {

    init {
        test("a single damage batch stuns both attackers even if the crown changes hands") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Tamiyo, Upriser Crowned")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.copy(monarch = game.player2Id)

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Savannah Lions" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            val order = game.state.pendingDecision
            if (order is OrderTriggersDecision) {
                game.submitDecision(TriggerOrderResponse(order.id, order.triggers.indices.toList())).error shouldBe null
            }
            game.resolveStack()

            for (name in listOf("Grizzly Bears", "Savannah Lions")) {
                val creature = game.findPermanent(name)!!
                game.state.getEntity(creature)!!.get<CountersComponent>()!!.getCount(CounterType.STUN) shouldBe 1
            }
        }

        test("damage to a player without the crown does not stun attackers") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Tamiyo, Upriser Crowned")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Savannah Lions" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            val order = game.state.pendingDecision
            if (order is OrderTriggersDecision) {
                game.submitDecision(TriggerOrderResponse(order.id, order.triggers.indices.toList())).error shouldBe null
            }
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(bears)!!.has<CountersComponent>() shouldBe false
        }
    }
}
