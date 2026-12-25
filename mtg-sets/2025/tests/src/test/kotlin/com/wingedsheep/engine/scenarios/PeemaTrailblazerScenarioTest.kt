package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PeemaTrailblazerScenarioTest : ScenarioTestBase() {

    init {
        test("the exhaust draw uses the new power and cannot be repeated") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Peema Trailblazer")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 12)))
            }
            val source = game.findPermanent("Peema Trailblazer")!!
            val ability = cardRegistry.getCard("Peema Trailblazer")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe 5
            game.state.projectedState.getPower(source) shouldBe 5
            (game.execute(ActivateAbility(game.player1Id, source, ability.id)).error != null) shouldBe true
            (game.state.getEntity(game.player1Id)!!.get<CountersComponent>()?.getCount(CounterType.ENERGY) ?: 0) shouldBe 6
        }
    }
}
