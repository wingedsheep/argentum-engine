package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class UlashtTheHateSeedScenarioTest : ScenarioTestBase() {

    init {
        test("a red and green creature contributes twice while opposing creatures do not count") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ulasht, the Hate Seed")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(1, "Burning-Tree Emissary")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.castSpell(1, "Ulasht, the Hate Seed").error shouldBe null
            game.resolveStack()
            val ulasht = game.findPermanent("Ulasht, the Hate Seed")!!
            game.state.projectedState.getPower(ulasht) shouldBe 3
        }
    }
}
