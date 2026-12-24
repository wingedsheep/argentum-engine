package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MarvoDeepOperativeScenarioTest : ScenarioTestBase() {

    init {
        test("winning the attack clash draws the top card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marvo, Deep Operative")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(2, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Marvo, Deep Operative" to 2)).error shouldBe null

            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            repeat(2) {
                game.skipSelection().error shouldBe null
                game.resolveStack()
            }
            game.isInHand(1, "Hill Giant") shouldBe true
        }
    }
}
