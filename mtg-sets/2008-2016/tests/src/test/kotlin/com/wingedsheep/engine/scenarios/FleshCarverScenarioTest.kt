package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class FleshCarverScenarioTest : ScenarioTestBase() {
    init {
        test("the Horror uses the last power including counters from the sacrifice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Flesh Carver")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Flesh Carver")!!,
                cardRegistry.getCard("Flesh Carver")!!.activatedAbilities[0].id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Murder", game.findPermanent("Flesh Carver")!!).error shouldBe null
            game.resolveStack()
            val horror = game.findAllPermanents("Horror Token").single()
            game.state.projectedState.getPower(horror) shouldBe 4
            game.state.projectedState.getToughness(horror) shouldBe 4
        }
    }
}
