package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BloodbraidChallengerScenarioTest : ScenarioTestBase() {

    init {
        test("three other cards are needed to escape") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Bloodbraid Challenger")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Mountain")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.findCardsInGraveyard(1, "Bloodbraid Challenger").single()
            game.getLegalActions(1).mapNotNull { it.action as? CastSpell }.none { it.cardId == card } shouldBe true
        }
    }
}
