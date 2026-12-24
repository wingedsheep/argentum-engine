package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DocksideExtortionistScenarioTest : ScenarioTestBase() {
    init {
        test("counts only opposing artifacts and enchantments") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(2, "Ornithopter")
                .withCardOnBattlefield(2, "Glorious Anthem")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Dockside Extortionist")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            game.castSpell(1, "Dockside Extortionist").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Treasure").size shouldBe 2
        }
    }
}
