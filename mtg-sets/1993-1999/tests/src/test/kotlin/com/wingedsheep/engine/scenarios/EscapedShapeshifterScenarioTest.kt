package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class EscapedShapeshifterScenarioTest : ScenarioTestBase() {
    init {
        test("copies flying from the opposing creature only for as long as it remains") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Escaped Shapeshifter")
                .withCardOnBattlefield(1, "Serra Angel")
                .withCardOnBattlefield(2, "Wind Drake")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val shifter = game.findPermanent("Escaped Shapeshifter")!!
            game.state.projectedState.hasKeyword(shifter, Keyword.FLYING) shouldBe true
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Wind Drake")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(shifter, Keyword.FLYING) shouldBe false
        }
    }
}
