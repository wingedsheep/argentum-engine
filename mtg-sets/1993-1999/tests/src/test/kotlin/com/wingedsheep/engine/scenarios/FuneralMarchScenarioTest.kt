package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FuneralMarchScenarioTest : ScenarioTestBase() {
    init {
        test("a bounced creature makes its former controller sacrifice a different creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Dwarven Trader")
                .withCardInHand(1, "Unsummon")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Funeral March", "Hill Giant")
                .build()

            game.castSpell(1, "Unsummon", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.getPendingDecision()!!.playerId shouldBe game.player2Id
                game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
                game.resolveStack()
            }
            game.isInHand(2, "Hill Giant") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Dwarven Trader") shouldBe true
        }
    }
}
