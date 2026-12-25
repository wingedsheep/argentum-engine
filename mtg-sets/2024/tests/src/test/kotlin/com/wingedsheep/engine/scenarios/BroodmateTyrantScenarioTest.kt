package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BroodmateTyrantScenarioTest : ScenarioTestBase() {

    init {
        test("the second Dragon is a flying token") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Broodmate Tyrant")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Broodmate Tyrant").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Dragon Token")!!
            game.state.projectedState.getPower(permanent) shouldBe 5
            game.state.projectedState.getToughness(permanent) shouldBe 5
            game.state.projectedState.hasKeyword(permanent, Keyword.FLYING) shouldBe true
        }
    }
}
