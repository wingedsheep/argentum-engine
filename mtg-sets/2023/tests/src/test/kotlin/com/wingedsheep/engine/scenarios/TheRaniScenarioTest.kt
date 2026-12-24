package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheRaniScenarioTest : ScenarioTestBase() {

    init {
        test("the new Aura grants +2/+2 to its host") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Rani")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Island", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "The Rani").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectTargets(listOf(game.findPermanent("Hill Giant")!!))
                game.resolveStack()
            }
            game.findPermanents("Mark of the Rani").size shouldBe 1
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 5
        }
    }
}
