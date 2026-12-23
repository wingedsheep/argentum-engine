package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class JokulhaupsScenarioTest : ScenarioTestBase() {
    init {
        test("destroys lands, creatures and artifacts while leaving enchantments alone") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Time Bomb")
                .withCardOnBattlefield(1, "Melting")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Jokulhaups")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .build()
            game.castSpell(1, "Jokulhaups").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Time Bomb") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.findCardsInGraveyard(1, "Mountain").size shouldBe 6
            game.isOnBattlefield("Melting") shouldBe true
        }
    }
}
