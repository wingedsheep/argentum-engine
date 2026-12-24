package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class StoneIdolGeneratorScenarioTest : ScenarioTestBase() {

    init {
        test("six energy makes a trampling artifact creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Stone Idol Generator")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 6)))
            }
            val source = game.findPermanent("Stone Idol Generator")!!
            val ability = cardRegistry.getCard("Stone Idol Generator")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Construct Token")!!
            game.state.projectedState.getPower(permanent) shouldBe 6
            game.state.projectedState.getToughness(permanent) shouldBe 12

            game.state.projectedState.hasKeyword(permanent, Keyword.TRAMPLE) shouldBe true
            game.state.projectedState.hasType(permanent, "ARTIFACT") shouldBe true
        }
    }
}
