package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BazaarOfWondersScenarioTest : ScenarioTestBase() {
    init {
        for (inGraveyard in listOf(true, false)) {
            test("a matching name on the battlefield or in an opponent's graveyard counters a spell, graveyard = $inGraveyard") {
                val setup = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Bazaar of Wonders")
                    .withCardOnBattlefield(1, "Forest")
                    .withCardOnBattlefield(1, "Forest")
                    .withCardInHand(1, "Grizzly Bears")
                if (inGraveyard) setup.withCardInGraveyard(2, "Grizzly Bears")
                else setup.withCardOnBattlefield(2, "Grizzly Bears")
                val game = setup.build()
                game.castSpell(1, "Grizzly Bears").error shouldBe null
                game.resolveStack()
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.findPermanents("Grizzly Bears").size shouldBe if (inGraveyard) 0 else 1
            }
        }

        test("a different name does not counter a spell") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bazaar of Wonders")
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(1, "Forest")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Gray Ogre")
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.findPermanents("Grizzly Bears").size shouldBe 1
        }
    }
}
