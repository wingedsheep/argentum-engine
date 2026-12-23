package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HealScenarioTest : ScenarioTestBase() {
    init {
        test("draw waits for the next player’s upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Heal")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInLibrary(1, "Swamp")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            game.castSpellTargetingPlayer(1, "Heal", 1).error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            game.isInHand(1, "Swamp") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
