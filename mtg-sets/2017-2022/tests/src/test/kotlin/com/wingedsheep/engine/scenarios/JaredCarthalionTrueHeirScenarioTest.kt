package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JaredCarthalionTrueHeirScenarioTest : ScenarioTestBase() {
    init {
        test("the chosen opponent becomes monarch and the controller cannot take it back that turn") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Jared Carthalion, True Heir")
                .withCardInHand(1, "Palace Sentinels")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Jared Carthalion, True Heir").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectTargets(listOf(game.player2Id))
                game.resolveStack()
            }
            game.state.monarch shouldBe game.player2Id
            game.castSpell(1, "Palace Sentinels").error shouldBe null
            game.resolveStack()
            game.state.monarch shouldBe game.player2Id
        }
    }
}
