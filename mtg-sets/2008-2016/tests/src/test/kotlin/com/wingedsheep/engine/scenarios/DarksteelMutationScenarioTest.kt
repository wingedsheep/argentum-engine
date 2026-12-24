package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class DarksteelMutationScenarioTest : ScenarioTestBase() {
    init {
        test("overwrites base stats, removes flying and grants indestructible") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardInHand(1, "Darksteel Mutation")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            val angel = game.findPermanent("Serra Angel")!!
            game.castSpell(1, "Darksteel Mutation", angel).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(angel) shouldBe 0
            game.state.projectedState.getToughness(angel) shouldBe 1
            game.state.projectedState.hasKeyword(angel, Keyword.FLYING) shouldBe false
            game.state.projectedState.hasKeyword(angel, Keyword.INDESTRUCTIBLE) shouldBe true
        }
    }
}
