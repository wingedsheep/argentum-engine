package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class BenthicExplorersScenarioTest : ScenarioTestBase() {
    init {
        test("only a tapped opposing land pays the cost and its mana types determine the output") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Benthic Explorers")
                .withCardOnBattlefield(1, "Mountain", tapped = true)
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Forest", tapped = true)
                .build()
            fun untap(land: String) = game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Benthic Explorers")!!,
                cardRegistry.getCard("Benthic Explorers")!!.script.activatedAbilities.single().id,
                costPayment = AdditionalCostPayment(tappedPermanents = listOf(game.findPermanent(land)!!)),
            ))
            untap("Mountain").error shouldNotBe null
            untap("Island").error shouldNotBe null
            untap("Forest").error shouldBe null
            game.state.getEntity(game.findPermanent("Forest")!!)!!.has<TappedComponent>() shouldBe false
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.green shouldBe 1
            game.state.stack.size shouldBe 0
        }
    }
}
