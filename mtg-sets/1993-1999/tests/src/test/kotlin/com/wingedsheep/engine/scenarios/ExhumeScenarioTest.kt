package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ExhumeScenarioTest : ScenarioTestBase() {
    init {
        test("each player returns their own chosen creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Exhume")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Craw Wurm")
                .withCardInGraveyard(2, "Hill Giant")
                .withCardInGraveyard(2, "Ornithopter")
                .build()
            val bear = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val giant = game.findCardsInGraveyard(2, "Hill Giant").single()
            game.castSpell(1, "Exhume").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(bear) shouldBe game.player1Id
            game.state.projectedState.getController(giant) shouldBe game.player2Id
        }
    }
}
