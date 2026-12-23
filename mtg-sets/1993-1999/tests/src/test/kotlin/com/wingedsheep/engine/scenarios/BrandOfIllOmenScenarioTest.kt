package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BrandOfIllOmenScenarioTest : ScenarioTestBase() {
    init {
        test("the player controlling the enchanted creature cannot cast another creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(2, "Brand of Ill Omen", "Hill Giant")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Giant Growth")
                .build()
            (game.castSpell(1, "Grizzly Bears").error != null) shouldBe true
            game.castSpell(1, "Giant Growth", game.findPermanent("Hill Giant")!!).error shouldBe null
        }
    }
}
