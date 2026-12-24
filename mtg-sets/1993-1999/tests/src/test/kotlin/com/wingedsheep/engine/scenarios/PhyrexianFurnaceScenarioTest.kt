package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PhyrexianFurnaceScenarioTest : ScenarioTestBase() {
    init {
        test("the oldest card of the selected graveyard is exiled") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Phyrexian Furnace")
                .withCardInGraveyard(2, "Island")
                .withCardInGraveyard(2, "Mountain")
                .withCardInGraveyard(1, "Plains")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Phyrexian Furnace")!!,
                cardRegistry.getCard("Phyrexian Furnace")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            cardRegistry.getCard("Phyrexian Furnace")!!.readsGraveyardOrder shouldBe true
            game.isInExile(2, "Island") shouldBe true
            game.isInGraveyard(2, "Mountain") shouldBe true
            game.isInGraveyard(1, "Plains") shouldBe true
        }
    }
}
