package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class BattleScreechScenarioTest : ScenarioTestBase() {

    init {
        test("a flashback taps three white creatures and leaves two flying Birds") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Battle Screech")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val lions = game.findPermanents("Savannah Lions")
            game.execute(CastSpell(
                game.player1Id, game.findCardsInGraveyard(1, "Battle Screech").single(),
                useAlternativeCost = true, alternativeCostType = AlternativeCostType.FLASHBACK,
                additionalCostPayment = AdditionalCostPayment(tappedPermanents = lions)
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Battle Screech") shouldBe true
            lions.forEach { game.state.getEntity(it)!!.has<TappedComponent>() shouldBe true }
            val birds = game.findPermanents("Bird Token")
            birds.size shouldBe 2
            birds.forEach { game.state.projectedState.hasKeyword(it, Keyword.FLYING) shouldBe true }
        }
    }
}
