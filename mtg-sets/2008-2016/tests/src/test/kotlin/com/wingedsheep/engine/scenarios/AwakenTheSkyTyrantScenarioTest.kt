package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class AwakenTheSkyTyrantScenarioTest : ScenarioTestBase() {
    init {
        test("damage from an opponent sacrifices the enchantment for a flying Dragon") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Awaken the Sky Tyrant")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Awaken the Sky Tyrant") shouldBe true
            val dragon = game.findPermanent("Dragon Token")!!
            game.state.projectedState.getPower(dragon) shouldBe 5
            game.state.projectedState.getToughness(dragon) shouldBe 5
            game.state.projectedState.hasKeyword(dragon, Keyword.FLYING) shouldBe true
        }
    }
}
