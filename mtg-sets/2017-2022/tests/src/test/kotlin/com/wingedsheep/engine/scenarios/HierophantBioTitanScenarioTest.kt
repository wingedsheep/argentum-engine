package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import io.kotest.matchers.shouldBe

class HierophantBioTitanScenarioTest : ScenarioTestBase() {
    init {
        test("five counters across two creatures pay the generic part of the cost") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Hierophant Bio-Titan")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val titan = game.state.getHand(game.player1Id).single()
            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            for ((id, count) in listOf(bear to 3, giant to 2)) {
                game.state = game.state.updateEntity(id) {
                    it.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, count))
                }
            }
            game.getLegalActions(1).any {
                (it.action as? CastSpell)?.cardId == titan && it.isAffordable && it.maxAffordableX == 5
            } shouldBe true
            game.execute(CastSpell(
                game.player1Id, titan, xValue = 5,
                additionalCostPayment = AdditionalCostPayment(
                    distributedCounterRemovals = listOf(
                        DistributedCounterRemoval(bear, "+1/+1", 3),
                        DistributedCounterRemoval(giant, "+1/+1", 2)
                    )
                )
            )).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hierophant Bio-Titan") shouldBe true
            game.state.projectedState.getPower(bear) shouldBe 2
            game.state.projectedState.getPower(giant) shouldBe 3
        }
    }
}
