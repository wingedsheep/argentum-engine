package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AetherRefineryScenarioTest : ScenarioTestBase() {

    init {
        test("the refinery doubles energy before choosing the token size") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aether Refinery")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Aether Refinery")!!
            val ability = cardRegistry.getCard("Aether Refinery")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.chooseNumber(2).error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Aetherborn Token")!!
            game.state.projectedState.getPower(permanent) shouldBe 2
            game.state.projectedState.getToughness(permanent) shouldBe 2
        }
    }
}
