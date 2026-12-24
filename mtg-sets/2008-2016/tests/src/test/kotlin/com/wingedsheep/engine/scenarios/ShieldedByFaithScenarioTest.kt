package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class ShieldedByFaithScenarioTest : ScenarioTestBase() {
    init {
        test("the Aura can move to a new creature without targeting it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Shielded by Faith")
                .withCardInHand(1, "Ornithopter")
                .withLandsOnBattlefield(1, "Plains", 3)
                .build()
            val first = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Shielded by Faith", first).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(first, Keyword.INDESTRUCTIBLE) shouldBe true
            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(first, Keyword.INDESTRUCTIBLE) shouldBe false
            game.state.projectedState.hasKeyword(game.findPermanent("Ornithopter")!!, Keyword.INDESTRUCTIBLE) shouldBe true
        }
    }
}
