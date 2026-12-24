package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class PortcullisScenarioTest : ScenarioTestBase() {
    init {
        test("Exile a third creature and release it when the artifact leaves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Portcullis")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.castSpell(1, "Disenchant", game.findPermanent("Portcullis")!!).error shouldBe null
            game.resolveStack()
            game.findPermanent("Grizzly Bears") shouldNotBe null
        }
    }
}
