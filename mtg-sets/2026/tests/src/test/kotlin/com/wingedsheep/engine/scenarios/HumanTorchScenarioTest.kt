package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HumanTorchScenarioTest : ScenarioTestBase() {

    init {
        test("a spell before combat grants haste and both damage steps") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Human Torch", summoningSickness = true, enteredThisTurn = true)
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            val torch = game.findPermanent("Human Torch")!!
            val projected = game.state.projectedState
            projected.hasKeyword(torch, Keyword.FLYING) shouldBe true
            projected.hasKeyword(torch, Keyword.HASTE) shouldBe true
            projected.hasKeyword(torch, Keyword.DOUBLE_STRIKE) shouldBe true
            game.declareAttackers(mapOf("Human Torch" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 12
        }
    }
}
