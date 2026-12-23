package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HydroblastScenarioTest : ScenarioTestBase() {
    init {
        test("a nonred permanent is legal but survives, while a red one is destroyed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Goblin Piker")
                .withCardsInHand(1, "Hydroblast", 2)
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            for (name in listOf("Grizzly Bears", "Goblin Piker")) {
                game.castSpellWithMode(1, "Hydroblast", 1, game.findPermanent(name)!!).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Goblin Piker") shouldBe true
        }
    }
}
