package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ExperimentTwelveScenarioTest : ScenarioTestBase() {

    init {
        test("turning face up adds counters equal to the revealed power") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Experiment Twelve")
                .withLandsOnBattlefield(1, "Forest", 8)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val hidden = game.findCardsInHand(1, "Experiment Twelve").single()
            game.execute(CastSpell(game.player1Id, hidden, castFaceDown = true)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.isFaceDown(hidden) shouldBe true
            game.execute(TurnFaceUp(game.player1Id, hidden)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Experiment Twelve")!!) shouldBe 8
        }
    }
}
