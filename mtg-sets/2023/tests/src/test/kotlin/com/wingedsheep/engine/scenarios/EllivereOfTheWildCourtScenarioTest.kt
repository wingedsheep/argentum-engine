package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EllivereOfTheWildCourtScenarioTest : ScenarioTestBase() {

    init {
        test("the Virtuous Role counts itself and follows changes in enchantment count") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ellivere of the Wild Court")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInHand(1, "Holy Strength")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Ellivere of the Wild Court").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
            game.castSpell(1, "Holy Strength", game.findPermanent("Ellivere of the Wild Court")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
        }
    }
}
