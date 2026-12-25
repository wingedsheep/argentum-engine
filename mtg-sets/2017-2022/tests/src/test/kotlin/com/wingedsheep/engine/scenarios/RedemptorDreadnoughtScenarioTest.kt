package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class RedemptorDreadnoughtScenarioTest : ScenarioTestBase() {
    init {
        test("the optional cost links the exiled creature and adds its power on attack") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Redemptor Dreadnought")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInGraveyard(1, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.state.getHand(game.player1Id).single()
            val giant = game.state.getGraveyard(game.player1Id).single()
            game.execute(CastSpell(
                game.player1Id, card,
                declaredCostSlot = ChoiceSlot.ADDITIONAL_COST_PAID,
                additionalCostPayment = AdditionalCostPayment(exiledCards = listOf(giant))
            )).error shouldBe null
            game.resolveStack()
            game.state.getExile(game.player1Id) shouldBe listOf(giant)
            game.state = game.state.updateEntity(card) { it.without<SummoningSicknessComponent>() }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Redemptor Dreadnought" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(card) shouldBe 7
            game.state.projectedState.getToughness(card) shouldBe 7
        }
    }
}
