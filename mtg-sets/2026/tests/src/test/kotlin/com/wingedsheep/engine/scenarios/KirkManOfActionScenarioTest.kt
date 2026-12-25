package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KirkManOfActionScenarioTest : ScenarioTestBase() {

    init {
        test("a Pilot gets the bonus and Kirk and an unrelated Bear do not") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kirk, Man of Action")
                .withCardOnBattlefield(1, "Sulu, Heroic Helmsman")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val board = game.state.projectedState
            board.getPower(game.findPermanent("Sulu, Heroic Helmsman")!!) shouldBe 4
            board.getPower(game.findPermanent("Kirk, Man of Action")!!) shouldBe 3
            board.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
