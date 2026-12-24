package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LocthwainLancerScenarioTest : ScenarioTestBase() {

    init {
        test("a nontoken Knight dying drains and draws but a token does neither") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Locthwain Lancer")
                .withCardOnBattlefield(1, "White Knight")
                .withCardOnBattlefield(1, "Black Knight", isToken = true)
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Wrath of God").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            game.handSize(1) shouldBe 2
        }
    }
}
