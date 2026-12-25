package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TorWaukiTheYoungerScenarioTest : ScenarioTestBase() {

    init {
        test("an allied spell gets the bonus even against its caster while Tor himself does not") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tor Wauki the Younger")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 18
        }
    }
}
