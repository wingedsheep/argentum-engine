package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import io.kotest.matchers.shouldBe

class IonStormScenarioTest : ScenarioTestBase() {

    init {
        test("only the two named counter kinds may be spent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ion Storm")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val storm = game.findPermanent("Ion Storm")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Ion Storm")!!.script.activatedAbilities.single()
            val kinds = listOf(CounterType.CHARGE, CounterType.PLUS_ONE_PLUS_ONE, CounterType.STUN)
            game.state = game.state.updateEntity(bears) {
                it.with(CountersComponent(kinds.associateWith { 1 }))
            }
            fun pay(type: CounterType) = game.execute(
                ActivateAbility(
                    game.player1Id, storm, ability.id,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                    costPayment = AdditionalCostPayment(
                        distributedCounterRemovals = listOf(DistributedCounterRemoval(bears, type.printed, 1))
                    )
                )
            )

            (pay(CounterType.STUN).error != null) shouldBe true
            pay(CounterType.CHARGE).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            pay(CounterType.PLUS_ONE_PLUS_ONE).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 16
            game.state.getEntity(bears)!!.get<CountersComponent>()!!.getCount(CounterType.STUN) shouldBe 1
        }
    }
}
