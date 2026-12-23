package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MeltingScenarioTest : ScenarioTestBase() {
    init {
        test("a snow basic loses only its snow supertype") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Melting")
                .withCardOnBattlefield(2, "Snow-Covered Forest")
                .build()
            val land = game.findPermanent("Snow-Covered Forest")!!
            game.state.projectedState.isSnow(land) shouldBe false
            game.state.projectedState.hasSubtype(land, "Forest") shouldBe true
        }
    }
}
