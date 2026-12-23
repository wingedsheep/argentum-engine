package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SacredBoonScenarioTest : ScenarioTestBase() {
    init {
        test("the shield places counters for prevented damage at the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Sacred Boon")
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Sacred Boon", bear).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", bear).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getToughness(bear) shouldBe 2
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.state.projectedState.getToughness(bear) shouldBe 5
        }
    }
}
