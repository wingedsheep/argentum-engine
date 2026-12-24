package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KnowledgeIsPowerScenarioTest : ScenarioTestBase() {

    init {
        test("the anthem counts both draws and only boosts friendly creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Knowledge Is Power")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 3)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Divination").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 4
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
