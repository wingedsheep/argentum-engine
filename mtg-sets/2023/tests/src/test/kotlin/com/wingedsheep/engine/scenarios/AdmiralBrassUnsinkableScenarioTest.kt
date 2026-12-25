package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AdmiralBrassUnsinkableScenarioTest : ScenarioTestBase() {

    init {
        test("entry mills exactly four cards") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Admiral Brass, Unsinkable")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Admiral Brass, Unsinkable").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.findCardsInGraveyard(1, "Forest").size shouldBe 4
            game.findCardsInLibrary(1, "Forest").size shouldBe 6
        }
    }
}
