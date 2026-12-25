package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BarbflareGremlinScenarioTest : ScenarioTestBase() {
    init {
        test("a tapped Gremlin doubles land mana and the land damages its controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Barbflare Gremlin", tapped = true)
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
