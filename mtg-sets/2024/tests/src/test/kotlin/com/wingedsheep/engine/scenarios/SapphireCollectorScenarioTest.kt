package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SapphireCollectorScenarioTest : ScenarioTestBase() {

    init {
        test("the second noncreature spell conjures a Sapphire") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sapphire Collector")
                .withCardInHand(1, "Shock")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Mox Sapphire") shouldBe false
            game.state.projectedState.getPower(game.findPermanent("Sapphire Collector")!!) shouldBe 4
            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Mox Sapphire") shouldBe true
        }
    }
}
