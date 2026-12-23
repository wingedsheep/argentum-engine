package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class EssenceVortexScenarioTest : ScenarioTestBase() {
    init {
        test("the controller may pay current toughness in life to keep the creature") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInHand(1, "Essence Vortex")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.castSpell(1, "Essence Vortex", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
