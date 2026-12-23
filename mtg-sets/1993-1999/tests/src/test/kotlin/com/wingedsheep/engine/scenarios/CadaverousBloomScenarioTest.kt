package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class CadaverousBloomScenarioTest : ScenarioTestBase() {
    init {
        test("exiling one card immediately adds two mana of the chosen color") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cadaverous Bloom")
                .withCardInHand(1, "Forest")
                .build()
            val payment = AdditionalCostPayment(exiledCards = game.findCardsInHand(1, "Forest"))
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Cadaverous Bloom")!!,
                cardRegistry.getCard("Cadaverous Bloom")!!.activatedAbilities.single().id,
                costPayment = payment, manaColorChoice = Color.GREEN
            )).error shouldBe null
            game.isInExile(1, "Forest") shouldBe true
            game.state.stack.isEmpty() shouldBe true
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()?.green shouldBe 2
        }
    }
}
