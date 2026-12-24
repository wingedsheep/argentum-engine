package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AkimTheSoaringWindScenarioTest : ScenarioTestBase() {
    init {
        test("first token creation fires once for a batch and ignores the Bird it creates") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Akim, the Soaring Wind")
                .withCardInHand(1, "Raise the Alarm")
                .withCardInHand(1, "Raise the Alarm")
                .withLandsOnBattlefield(1, "Plains", 4)
                .build()
            repeat(2) {
                game.castSpell(1, "Raise the Alarm").error shouldBe null
                game.resolveStack()
            }
            game.findAllPermanents("Soldier Token").size shouldBe 4
            game.findAllPermanents("Bird Token").size shouldBe 1
        }
    }
}
