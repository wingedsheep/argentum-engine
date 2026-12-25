package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SeleniaTheCursedHeartScenarioTest : ScenarioTestBase() {

    init {
        test("life gain from a spell doubles for the controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Selenia, the Cursed Heart")
                .withCardInHand(1, "Natural Spring")
                .withLandsOnBattlefield(1, "Forest", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Natural Spring", 1).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 36
        }
    }
}
