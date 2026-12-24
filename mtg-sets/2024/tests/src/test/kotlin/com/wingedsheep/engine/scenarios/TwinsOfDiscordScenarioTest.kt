package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TwinsOfDiscordScenarioTest : ScenarioTestBase() {

    init {
        test("a colorless creature gets bloodthirst only after damage to an opponent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Twins of Discord")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Ornithopter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Ornithopter").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Ornithopter")!!
            game.state.projectedState.getPower(permanent) shouldBe 2
            game.state.projectedState.getToughness(permanent) shouldBe 4
        }
    }
}
