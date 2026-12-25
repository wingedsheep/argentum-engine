package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FlatlineScenarioTest : ScenarioTestBase() {

    init {
        test("only opposing creatures are flattened") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Flatline")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Flatline").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 0
            game.state.projectedState.getToughness(game.findPermanent("Hill Giant")!!) shouldBe 1
        }
    }
}
