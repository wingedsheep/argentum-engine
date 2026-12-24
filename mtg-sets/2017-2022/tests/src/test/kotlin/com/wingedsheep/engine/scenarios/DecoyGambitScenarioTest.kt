package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DecoyGambitScenarioTest : ScenarioTestBase() {
    init {
        test("a controller who allows a draw keeps the targeted creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Decoy Gambit")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Island")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Decoy Gambit", bear).error shouldBe null
            game.resolveStack()
            game.state.pendingDecision!!.playerId shouldBe game.player2Id
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
            game.findPermanent("Grizzly Bears") shouldBe bear
        }
    }
}
