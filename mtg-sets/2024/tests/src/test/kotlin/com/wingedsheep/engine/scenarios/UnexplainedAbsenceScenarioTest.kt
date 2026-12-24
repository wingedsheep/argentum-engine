package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UnexplainedAbsenceScenarioTest : ScenarioTestBase() {

    init {
        test("the exiled permanent controller cloaks the top card") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Unexplained Absence")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardInLibrary(2, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Unexplained Absence", game.findPermanent("Hill Giant")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Hill Giant") shouldBe true
            val hidden = game.state.controlledBattlefield(game.player2Id).single()
            game.state.projectedState.isFaceDown(hidden) shouldBe true
            game.state.projectedState.getPower(hidden) shouldBe 2
        }
    }
}
