package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class IriniSengirScenarioTest : ScenarioTestBase() {
    init {
        test("a green and white enchantment is taxed once even when Irini's controller casts it") {
            fun setup(forests: Int) = scenario().withPlayers()
                .withCardOnBattlefield(1, "Irini Sengir")
                .withCardInHand(1, "Sterling Grove")
                .withCardOnBattlefield(1, "Plains")
                .withLandsOnBattlefield(1, "Forest", forests)
                .build()

            setup(2).castSpell(1, "Sterling Grove").error shouldNotBe null
            setup(3).castSpell(1, "Sterling Grove").error shouldBe null
        }
    }
}
