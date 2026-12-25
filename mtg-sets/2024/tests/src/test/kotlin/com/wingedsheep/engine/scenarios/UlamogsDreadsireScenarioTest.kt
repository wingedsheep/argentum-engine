package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UlamogsDreadsireScenarioTest : ScenarioTestBase() {

    init {
        test("the warded Eldrazi taps for a ten ten") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ulamog's Dreadsire")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Ulamog's Dreadsire")!!
            val ability = cardRegistry.getCard("Ulamog's Dreadsire")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Eldrazi Token")!!
            game.state.projectedState.getPower(permanent) shouldBe 10
            game.state.projectedState.getToughness(permanent) shouldBe 10
        }
    }
}
