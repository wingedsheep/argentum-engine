package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheReaperKingNoMoreScenarioTest : ScenarioTestBase() {

    init {
        test("a creature killed by the entry counter can return under your control") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Reaper, King No More")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "The Reaper, King No More").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val elves = game.findPermanent("Llanowar Elves")!!
            game.selectTargets(listOf(elves)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(elves) shouldBe game.player1Id
            game.state.projectedState.getPower(elves) shouldBe 1
        }
    }
}
