package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChishiroTheShatteredBladeScenarioTest : ScenarioTestBase() {

    init {
        test("an Aura creates a menace Spirit and only the modified creature grows at end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Chishiro, the Shattered Blade")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Holy Strength")
                .withLandsOnBattlefield(1, "Plains", 1)
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Holy Strength", bears).error shouldBe null
            game.resolveStack()
            val spirit = game.findPermanent("Spirit Token")!!
            game.state.projectedState.hasKeyword(spirit, Keyword.MENACE) shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getPower(spirit) shouldBe 2
        }
    }
}
