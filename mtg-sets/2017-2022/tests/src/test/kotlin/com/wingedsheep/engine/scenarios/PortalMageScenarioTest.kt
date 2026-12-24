package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PortalMageScenarioTest : ScenarioTestBase() {
    init {
        test("entering before attackers are declared does not offer a redirection") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Portal Mage")
                .withLandsOnBattlefield(1, "Island", 3)
                .build()
            game.castSpell(1, "Portal Mage").error shouldBe null
            game.resolveStack()
            game.state.pendingDecision shouldBe null
            game.state.stack.size shouldBe 0
        }
    }
}
