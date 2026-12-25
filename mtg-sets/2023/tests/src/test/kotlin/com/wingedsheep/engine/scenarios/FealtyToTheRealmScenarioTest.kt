package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FealtyToTheRealmScenarioTest : ScenarioTestBase() {

    init {
        test("control changes with the crown even if the Aura stays put") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Fealty to the Realm", "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.state = game.state.copy(monarch = game.player1Id)
            game.state.projectedState.getController(giant) shouldBe game.player1Id
            game.state = game.state.copy(monarch = game.player2Id)
            game.state.projectedState.getController(giant) shouldBe game.player2Id
            game.state.projectedState.getController(game.findPermanent("Fealty to the Realm")!!) shouldBe game.player1Id
        }
    }
}
