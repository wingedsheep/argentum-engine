package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import io.kotest.matchers.shouldBe

class XavierSalInfestedCaptainScenarioTest : ScenarioTestBase() {

    init {
        test("removing a counter from a different permanent pays for populate") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Xavier Sal, Infested Captain")
                .withCardOnBattlefield(1, "Grizzly Bears", isToken = true)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(bears) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
            }
            val source = game.findPermanent("Xavier Sal, Infested Captain")!!
            val ability = cardRegistry.getCard("Xavier Sal, Infested Captain")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(
                game.player1Id, source, ability.id,
                costPayment = AdditionalCostPayment(distributedCounterRemovals = listOf(
                    DistributedCounterRemoval(bears, CounterType.PLUS_ONE_PLUS_ONE.printed, 1)
                ))
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Grizzly Bears").size shouldBe 2
            game.state.projectedState.getPower(bears) shouldBe 2
        }
    }
}
