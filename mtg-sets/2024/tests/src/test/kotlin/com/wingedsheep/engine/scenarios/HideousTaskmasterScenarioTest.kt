package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HideousTaskmasterScenarioTest : ScenarioTestBase() {

    init {
        test("the cast trigger gives control and haste before combat") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Hideous Taskmaster")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Hideous Taskmaster").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(giant)).error shouldBe null
            }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.state.projectedState.getController(giant) shouldBe game.player1Id
            game.state.projectedState.hasKeyword(giant, Keyword.HASTE) shouldBe true
            game.state.projectedState.hasKeyword(giant, Keyword.TRAMPLE) shouldBe true
        }
    }
}
