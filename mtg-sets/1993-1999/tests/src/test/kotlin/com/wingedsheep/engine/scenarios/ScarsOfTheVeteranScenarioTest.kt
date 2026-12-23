package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class ScarsOfTheVeteranScenarioTest : ScenarioTestBase() {
    init {
        test("damage prevention awards toughness counters to the creature only at end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Scars of the Veteran")
                .withCardInHand(1, "Healing Salve")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardsInHand(1, "Lightning Bolt", 2)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val pitched = game.findCardsInHand(1, "Healing Salve").single()
            game.execute(CastSpell(
                game.player1Id,
                game.findCardsInHand(1, "Scars of the Veteran").single(),
                targets = listOf(ChosenTarget.Permanent(bears)),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
                additionalCostPayment = AdditionalCostPayment(exiledCards = listOf(pitched))
            )).error shouldBe null
            game.resolveStack()
            game.state.getExile(game.player1Id) shouldBe listOf(pitched)
            repeat(2) {
                game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
                game.resolveStack()
            }
            game.state.projectedState.getToughness(bears) shouldBe 2
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.state.projectedState.getToughness(bears) shouldBe 8
        }
    }
}
