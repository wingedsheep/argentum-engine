package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class EmpyrialArmorScenarioTest : ScenarioTestBase() {
    init {
        test("the bonus follows the Aura controller's changing hand, even on an opposing creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Empyrial Armor", "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Forest")
                .withCardOnBattlefield(1, "Mountain")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bear) shouldBe 4
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 3
        }
    }
}
