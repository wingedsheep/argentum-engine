package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class DreamHallsScenarioTest : ScenarioTestBase() {
    init {
        test("Both players may discard a card sharing a color with the spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Dream Halls")
                .withCardInHand(1, "Giant Growth")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Grizzly Bears")
                .build()
            fun castWith(discard: String) = game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Grizzly Bears").single(),
                useAlternativeCost = true,
                additionalCostPayment = AdditionalCostPayment(discardedCards = game.findCardsInHand(1, discard))
            ))
            castWith("Lightning Bolt").error shouldNotBe null
            castWith("Giant Growth").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Giant Growth") shouldBe true
            game.findPermanent("Grizzly Bears") shouldNotBe null
        }
    }
}
