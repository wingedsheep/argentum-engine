package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class KrovikanSorcererScenarioTest : ScenarioTestBase() {
    init {
        test("discarding a black card allows keeping only one of the new draws") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Krovikan Sorcerer")
                .withCardInHand(1, "Dark Ritual")
                .withCardInHand(1, "Forest")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Plains")
                .build()
            val draws = game.findCardsInLibrary(1, "Island") + game.findCardsInLibrary(1, "Plains")
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Krovikan Sorcerer")!!,
                cardRegistry.getCard("Krovikan Sorcerer")!!.script.activatedAbilities[1].id,
                costPayment = AdditionalCostPayment(discardedCards = game.findCardsInHand(1, "Dark Ritual"))
            )).error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as SelectCardsDecision).options.toSet() shouldBe draws.toSet()
            game.selectCards(listOf(draws.first())).error shouldBe null
            game.isInGraveyard(1, "Dark Ritual") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
            game.isInHand(1, "Plains") shouldBe true
            game.isInHand(1, "Forest") shouldBe true
        }
    }
}
