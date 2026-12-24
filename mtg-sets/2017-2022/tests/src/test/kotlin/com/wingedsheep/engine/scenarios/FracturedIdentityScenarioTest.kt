package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FracturedIdentityScenarioTest : ScenarioTestBase() {
    init {
        test("exile the permanent and give the copy to the other seat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Fractured Identity")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            val target = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Fractured Identity", target).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            val copy = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(copy) shouldBe game.player1Id
        }
    }
}
