package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class MoggInfestationScenarioTest : ScenarioTestBase() {
    init {
        test("Only creatures destroyed this way produce Goblins for their controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Darksteel Myr")
                .withCardInHand(1, "Mogg Infestation")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            game.castSpellTargetingPlayer(1, "Mogg Infestation", 2).error shouldBe null
            game.resolveStack()
            game.findPermanent("Darksteel Myr") shouldNotBe null
            val goblins = game.findPermanents("Goblin Token")
            goblins.size shouldBe 2
            goblins.all { game.state.projectedState.getController(it) == game.player2Id } shouldBe true
        }
        test("A creature exiled instead of dying makes no Goblins") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rest in Peace")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Mogg Infestation")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            game.castSpellTargetingPlayer(1, "Mogg Infestation", 2).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.findPermanents("Goblin Token").size shouldBe 0
        }
    }
}
