package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class UnstableShapeshifterScenarioTest : ScenarioTestBase() {
    init {
        test("retains its trigger across successive copies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Unstable Shapeshifter")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Ornithopter")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val shifter = game.findPermanent("Unstable Shapeshifter")!!
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(shifter) shouldBe 2
            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(shifter) shouldBe 0
            game.state.projectedState.hasKeyword(shifter, Keyword.FLYING) shouldBe true
        }
    }
}
