package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShimmerScenarioTest : ScenarioTestBase() {
    init {
        test("choose a nonbasic land type and only phase lands with that subtype") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Shimmer")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(2, "Desert")
                .withCardOnBattlefield(2, "Plains")
                .build()
            val desert = game.findPermanent("Desert")!!
            game.castSpell(1, "Shimmer").error shouldBe null
            game.resolveStack()
            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf("Desert"))).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getBattlefield().contains(desert) shouldBe false
            (game.findPermanent("Plains") != null) shouldBe true
        }
    }
}
