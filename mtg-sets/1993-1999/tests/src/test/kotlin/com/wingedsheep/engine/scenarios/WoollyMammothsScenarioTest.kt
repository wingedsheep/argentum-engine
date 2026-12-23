package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class WoollyMammothsScenarioTest : ScenarioTestBase() {
    init {
        test("a snow land grants trample") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Woolly Mammoths")
                .withCardOnBattlefield(1, "Snow-Covered Plains")
                .build()

            val mammoths = game.findPermanent("Woolly Mammoths")!!
            game.state.projectedState.hasKeyword(mammoths, Keyword.TRAMPLE) shouldBe true
        }
    }
}
