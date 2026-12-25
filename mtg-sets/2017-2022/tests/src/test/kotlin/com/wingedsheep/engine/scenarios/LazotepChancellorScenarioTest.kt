package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class LazotepChancellorScenarioTest : ScenarioTestBase() {

    init {
        test("discarding to an ability lets you pay one to amass") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lazotep Chancellor")
                .withCardOnBattlefield(1, "Putrid Imp")
                .withCardInHand(1, "Swamp")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val imp = game.findPermanent("Putrid Imp")!!
            val ability = cardRegistry.getCard("Putrid Imp")!!.script.activatedAbilities.single()
            val discard = game.findCardsInHand(1, "Swamp").single()
            game.execute(
                ActivateAbility(
                    game.player1Id, imp, ability.id,
                    costPayment = AdditionalCostPayment(discardedCards = listOf(discard))
                )
            ).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val army = game.findPermanent("Zombie Army")!!
            game.state.projectedState.getPower(army) shouldBe 2
        }
    }
}
