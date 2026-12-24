package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AlternativePaymentChoice
import io.kotest.matchers.shouldBe

class EtherealForagerScenarioTest : ScenarioTestBase() {
    init {
        test("the permanent remembers the cards exiled to pay its delve cost") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ethereal Forager")
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInGraveyard(1, "Island")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            val whale = game.findCardsInHand(1, "Ethereal Forager").single()
            val bolt = game.findCardsInGraveyard(1, "Lightning Bolt").single()
            val island = game.findCardsInGraveyard(1, "Island").single()
            val payment = AlternativePaymentChoice(delvedCards = listOf(bolt, island))
            game.execute(CastSpell(game.player1Id, whale, alternativePayment = payment)).error shouldBe null
            game.resolveStack()
            game.findPermanent("Ethereal Forager") shouldBe whale
            val pile = game.state.getEntity(whale)!!.get<LinkedExileComponent>()!!
            pile.exiledIds.toSet() shouldBe setOf(bolt, island)
        }
    }
}
