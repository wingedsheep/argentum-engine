package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GreatIntelligencesPlanScenarioTest : ScenarioTestBase() {

    init {
        test("the opponent chooses discarding after the caster draws") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Great Intelligence's Plan")
                .withLandsOnBattlefield(1, "Island", 5)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Great Intelligence's Plan", 2).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 3
            val question = game.getPendingDecision() as ChooseOptionDecision
            question.playerId shouldBe game.player2Id
            game.submitDecision(OptionChosenResponse(question.id, 0)).error shouldBe null
            game.resolveStack()
            game.handSize(2) shouldBe 0
        }
    }
}
