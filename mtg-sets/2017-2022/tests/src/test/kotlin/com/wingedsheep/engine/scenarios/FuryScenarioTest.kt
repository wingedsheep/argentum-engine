package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FuryScenarioTest : ScenarioTestBase() {

    init {
        test("splits four damage between two creatures") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Fury")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Fury").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            val corpse = game.findPermanent("Walking Corpse")!!
            game.selectTargets(listOf(bears, corpse)).error shouldBe null
            game.submitDistribution(mapOf(bears to 2, corpse to 2)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Walking Corpse") shouldBe true
        }

        test("only a different red card can pay the evoke cost") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Fury")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Divination")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val evoke = game.getLegalActions(1).single {
                (it.action as? CastSpell)?.alternativeCostType == AlternativeCostType.EVOKE
            }
            evoke.additionalCostInfo!!.validExileTargets shouldBe game.findCardsInHand(1, "Lightning Bolt")
        }
    }
}
