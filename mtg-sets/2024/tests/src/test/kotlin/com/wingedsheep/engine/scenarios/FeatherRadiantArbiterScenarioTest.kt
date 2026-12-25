package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FeatherRadiantArbiterScenarioTest : ScenarioTestBase() {

    init {
        test("Feather offers other legal creatures and excludes the original target") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Feather, Radiant Arbiter")
                .withCardInHand(1, "Giant Growth")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val feather = game.findPermanent("Feather, Radiant Arbiter")!!
            game.castSpell(1, "Giant Growth", feather).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val options = game.getPendingDecision() as SelectCardsDecision
            options.options.toSet() shouldBe setOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Hill Giant")!!)
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision() && game.getPendingDecision() is YesNoDecision) game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 5
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
