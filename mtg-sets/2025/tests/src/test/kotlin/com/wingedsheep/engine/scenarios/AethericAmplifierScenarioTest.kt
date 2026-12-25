package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AethericAmplifierScenarioTest : ScenarioTestBase() {

    init {
        test("second mode doubles every kind of player counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aetheric Amplifier")
                .withLandsOnBattlefield(1, "Forest", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 3, CounterType.POISON to 2)))
            }
            val amplifier = game.findPermanent("Aetheric Amplifier")!!
            val ability = cardRegistry.getCard("Aetheric Amplifier")!!.script.activatedAbilities.last()
            game.execute(
                ActivateAbility(
                    game.player1Id, amplifier, ability.id,
                    chosenModes = listOf(1), modeTargetsOrdered = listOf(emptyList())
                )
            ).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val counters = game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!
            counters.getCount(CounterType.ENERGY) shouldBe 6
            counters.getCount(CounterType.POISON) shouldBe 4
        }
    }
}
