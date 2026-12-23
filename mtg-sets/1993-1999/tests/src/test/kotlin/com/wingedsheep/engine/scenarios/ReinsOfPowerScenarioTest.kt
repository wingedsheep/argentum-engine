package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ReinsOfPowerScenarioTest : ScenarioTestBase() {
    init {
        test("control changes simultaneously and expires at cleanup") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardInHand(1, "Reins of Power")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            val angel = game.findPermanent("Serra Angel")!!
            game.castSpellTargetingPlayer(1, "Reins of Power", 2).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(angel) shouldBe game.player1Id
            game.state.projectedState.getController(bear) shouldBe game.player2Id
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getController(bear) shouldBe game.player1Id
            game.state.projectedState.getController(angel) shouldBe game.player2Id
        }
    }
}
