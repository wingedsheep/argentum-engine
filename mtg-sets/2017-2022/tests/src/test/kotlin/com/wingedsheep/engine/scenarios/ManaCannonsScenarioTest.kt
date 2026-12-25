package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ManaCannonsScenarioTest : ScenarioTestBase() {

    init {
        test("the spell contributes its own two colors") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mana Cannons")
                .withCardInHand(1, "Watchwolf")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Watchwolf").error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            game.isOnBattlefield("Watchwolf") shouldBe true
        }
    }
}
