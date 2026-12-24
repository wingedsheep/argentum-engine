package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class HumilityScenarioTest : ScenarioTestBase() {
    init {
        test("removes flying and sets base stats without removing a later pump") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Humility")
                .withCardOnBattlefield(1, "Serra Angel")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            val angel = game.findPermanent("Serra Angel")!!
            game.state.projectedState.getPower(angel) shouldBe 1
            game.state.projectedState.hasKeyword(angel, Keyword.FLYING) shouldBe false
            game.castSpell(1, "Giant Growth", angel).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(angel) shouldBe 4
        }
    }
}
