package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class TayamLuminousEnigmaScenarioTest : ScenarioTestBase() {
    init {
        test("only other creatures enter with a vigilance counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tayam, Luminous Enigma")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.VIGILANCE) shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Tayam, Luminous Enigma")!!, Keyword.VIGILANCE) shouldBe false
        }
    }
}
