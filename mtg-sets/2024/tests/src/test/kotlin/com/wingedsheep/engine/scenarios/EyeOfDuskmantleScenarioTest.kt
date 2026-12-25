package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EyeOfDuskmantleScenarioTest : ScenarioTestBase() {

    init {
        test("only the surveilled creature can be cast for life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Eye of Duskmantle")
                .withCardInHand(1, "Ransom Note")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ransom Note").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val selection = game.getPendingDecision() as SelectCardsDecision
            game.selectCards(selection.options).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val giant = game.findCardsInGraveyard(1, "Hill Giant").single()
            val casts = game.getLegalActions(1).mapNotNull { it.action as? CastSpell }
            casts.any { it.cardId == giant } shouldBe false
            game.execute(casts.first { it.cardId == bears }).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 18
        }
    }
}
