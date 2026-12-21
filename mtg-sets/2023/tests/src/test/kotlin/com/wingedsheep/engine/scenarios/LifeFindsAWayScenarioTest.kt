package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LifeFindsAWayScenarioTest : ScenarioTestBase() {
    init {
        test("a four-power creature populates once even when the copied token also has four power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Life Finds a Way")
                .withCardOnBattlefield(1, "Serra Angel", isToken = true)
                .withCardOnBattlefield(2, "Dragon Egg", isToken = true)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Ripjaw Raptor")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.findPermanents("Serra Angel").size shouldBe 1

            game.castSpell(1, "Ripjaw Raptor").error shouldBe null
            game.resolveStack()
            game.findPermanents("Serra Angel").size shouldBe 2
            game.state.stack.size shouldBe 0
            game.hasPendingDecision() shouldBe false
        }
    }
}
