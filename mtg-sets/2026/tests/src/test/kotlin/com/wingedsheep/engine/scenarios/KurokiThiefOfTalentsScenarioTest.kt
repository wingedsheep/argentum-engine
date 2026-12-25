package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KurokiThiefOfTalentsScenarioTest : ScenarioTestBase() {

    init {
        test("when the opponent declines Kuroki gets two counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kuroki, Thief of Talents")
                .apply { repeat(4) { withCardInLibrary(2, "Mountain") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()
            }
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Kuroki, Thief of Talents")!!
            game.state.projectedState.getPower(permanent) shouldBe 6
            game.state.projectedState.getToughness(permanent) shouldBe 6
        }
    }
}
