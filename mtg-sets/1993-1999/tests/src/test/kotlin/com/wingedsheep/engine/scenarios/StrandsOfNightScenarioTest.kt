package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class StrandsOfNightScenarioTest : ScenarioTestBase() {
    init {
        test("a Swamp and two life are paid before the creature returns") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Strands of Night")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .build()
            val bear = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Strands of Night")!!,
                cardRegistry.getCard("Strands of Night")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Card(bear, game.player1Id, Zone.GRAVEYARD)),
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanents("Swamp").last()))
            )).error shouldBe null
            game.getLifeTotal(1) shouldBe 18
            game.findPermanents("Swamp").size shouldBe 2
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
