package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.vis.cards.SnakeBasket
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe

class SnakeBasketScenarioTest : ScenarioTestBase() {

    init {
        test("the announced X survives sacrificing the Basket as a cost") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Snake Basket")
                .withLandsOnBattlefield(1, "Forest", 4)
                .build()

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Snake Basket")!!,
                    abilityId = SnakeBasket.activatedAbilities.single().id,
                    xValue = 3
                )
            ).error shouldBe null

            game.isInGraveyard(1, "Snake Basket") shouldBe true
            game.findPermanents("Snake Token").size shouldBe 0
            game.resolveStack()

            val snakes = game.findPermanents("Snake Token")
            snakes.size shouldBe 3
            val projected = game.state.projectedState
            snakes.forEach {
                projected.getController(it) shouldBe game.player1Id
                projected.getPower(it) shouldBe 1
                projected.getToughness(it) shouldBe 1
                projected.getColors(it) shouldBe setOf(Color.GREEN.name)
            }
        }
    }
}
