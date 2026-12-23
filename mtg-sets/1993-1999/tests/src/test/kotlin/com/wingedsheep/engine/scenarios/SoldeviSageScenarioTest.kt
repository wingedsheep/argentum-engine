package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class SoldeviSageScenarioTest : ScenarioTestBase() {
    init {
        test("the discard cannot be paid with an older card in hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Soldevi Sage")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInHand(1, "Plains")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Mountain")
                .build()
            val newCards = game.state.getLibrary(game.player1Id)
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Soldevi Sage")!!,
                cardRegistry.getCard("Soldevi Sage")!!.script.activatedAbilities.single().id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = game.findPermanents("Island")),
            )).error shouldBe null
            game.resolveStack()
            val discard = game.state.pendingDecision as SelectCardsDecision
            discard.options.toSet() shouldBe newCards.toSet()
            game.selectCards(listOf(newCards.first())).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 3
            game.isInHand(1, "Plains") shouldBe true
        }
    }
}
