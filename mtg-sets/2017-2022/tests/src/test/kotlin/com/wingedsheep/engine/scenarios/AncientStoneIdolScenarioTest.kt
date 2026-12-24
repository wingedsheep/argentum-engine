package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class AncientStoneIdolScenarioTest : ScenarioTestBase() {
    init {
        test("the Construct left behind by the Idol is a six power trampler") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ancient Stone Idol")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .build()
            game.castSpell(1, "Murder", game.findPermanent("Ancient Stone Idol")!!).error shouldBe null
            game.resolveStack()
            val construct = game.findPermanent("Construct Token")!!
            game.state.projectedState.getPower(construct) shouldBe 6
            game.state.projectedState.getToughness(construct) shouldBe 12
            game.state.projectedState.hasKeyword(construct, Keyword.TRAMPLE) shouldBe true
        }
    }
}
