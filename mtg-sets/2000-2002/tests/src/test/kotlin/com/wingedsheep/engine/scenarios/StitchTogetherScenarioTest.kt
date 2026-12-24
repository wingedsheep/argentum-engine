package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class StitchTogetherScenarioTest : ScenarioTestBase() {
    init {
        test("threshold brings the creature back onto the battlefield") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Stitch Together")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Forest")
                .build()
            game.castSpellTargetingGraveyardCard(1, "Stitch Together", 1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("without threshold the card goes to hand; the spell itself is not in the graveyard yet") {
            var s = scenario().withPlayers()
                .withCardInHand(1, "Stitch Together")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInGraveyard(1, "Grizzly Bears")
            repeat(5) { s = s.withCardInGraveyard(1, "Forest") }
            val game = s.build()
            game.castSpellTargetingGraveyardCard(1, "Stitch Together", 1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }
    }
}
