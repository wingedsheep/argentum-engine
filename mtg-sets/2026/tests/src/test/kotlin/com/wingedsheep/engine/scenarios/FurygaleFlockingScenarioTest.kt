package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FurygaleFlockingScenarioTest : ScenarioTestBase() {
    init {
        test("The two Elementals are controlled by the caster and get haste") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Furygale Flocking")
                .withCardInGraveyard(1, "Shock")
                .withCardInGraveyard(1, "Divination")
                .withLandsOnBattlefield(1, "Mountain", 8)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Furygale Flocking").error shouldBe null
            game.resolveStack()
            val tokens = game.findPermanents("Elemental Token")
            tokens.size shouldBe 2
            for (token in tokens) {
                game.state.projectedState.getController(token) shouldBe game.player1Id
                game.state.projectedState.hasKeyword(token, Keyword.HASTE) shouldBe true
                game.state.projectedState.hasKeyword(token, Keyword.FLYING) shouldBe true
            }
        }
    }
}
