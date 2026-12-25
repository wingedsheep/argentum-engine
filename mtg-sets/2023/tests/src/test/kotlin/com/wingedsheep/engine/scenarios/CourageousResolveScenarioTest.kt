package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CourageousResolveScenarioTest : ScenarioTestBase() {

    init {
        test("fateful hour prevents life loss even with no protection target") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Courageous Resolve")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .withLifeTotal(1, 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Courageous Resolve").error shouldBe null
            game.resolveStack()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 5
            game.handSize(1) shouldBe 1
        }
    }
}
