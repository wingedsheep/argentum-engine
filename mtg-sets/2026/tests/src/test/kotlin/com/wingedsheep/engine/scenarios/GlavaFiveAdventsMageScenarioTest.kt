package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GlavaFiveAdventsMageScenarioTest : ScenarioTestBase() {

    init {
        test("a permanent cast for one enters with X set to five") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Glava, Five-Advents Mage")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInHand(1, "Stonecoil Serpent")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Stonecoil Serpent", 1).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Stonecoil Serpent")!!
            game.state.projectedState.getPower(permanent) shouldBe 5
            game.state.projectedState.getToughness(permanent) shouldBe 5
        }
    }
}
