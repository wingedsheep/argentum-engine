package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VernalSovereignScenarioTest : ScenarioTestBase() {

    init {
        test("the token counts itself and changes size as the team grows") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Vernal Sovereign")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInHand(1, "Ornithopter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Vernal Sovereign").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val token = game.findPermanent("Elemental Token")!!
            game.state.projectedState.getPower(token) shouldBe 2
            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(token) shouldBe 3
            game.state.projectedState.getToughness(token) shouldBe 3
        }
    }
}
