package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PestRescuerScenarioTest : ScenarioTestBase() {
    init {
        test("A Pest made on upkeep grants two life when it dies") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Pest Rescuer")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val pest = game.findPermanents("Pest Token").single()
            game.castSpell(1, "Shock", pest).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 22
            game.findPermanents("Pest Token").size shouldBe 0
        }
    }
}
