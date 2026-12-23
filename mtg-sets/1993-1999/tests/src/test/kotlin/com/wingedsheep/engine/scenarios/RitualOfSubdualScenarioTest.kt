package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class RitualOfSubdualScenarioTest : ScenarioTestBase() {
    init {
        test("a Forest only pays generic costs while the Ritual is active") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(2, "Ritual of Subdual")
                .withCardInHand(1, "Llanowar Elves")
                .withCardInHand(1, "Sol Ring")
                .build()
            (game.castSpell(1, "Llanowar Elves").error != null) shouldBe true
            game.castSpell(1, "Sol Ring").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Sol Ring") shouldBe true
        }
    }
}
