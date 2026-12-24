package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class VoiceOfManyScenarioTest : ScenarioTestBase() {
    init {
        test("draws once for a smaller opposing creature count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Voice of Many")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInLibrary(1, "Island")
                .build()
            game.castSpell(1, "Voice of Many").error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
        }
    }
}
