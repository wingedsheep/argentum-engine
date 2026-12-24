package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ProsshSkyraiderOfKherScenarioTest : ScenarioTestBase() {
    init {
        test("the cast trigger makes six Kobolds before Prossh resolves") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Prossh, Skyraider of Kher")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 4)
                .build()
            game.castSpell(1, "Prossh, Skyraider of Kher").error shouldBe null
            game.passPriority()
            game.passPriority()
            game.findPermanents("Kobolds of Kher Keep").size shouldBe 6
            game.isOnBattlefield("Prossh, Skyraider of Kher") shouldBe false
        }
    }
}
