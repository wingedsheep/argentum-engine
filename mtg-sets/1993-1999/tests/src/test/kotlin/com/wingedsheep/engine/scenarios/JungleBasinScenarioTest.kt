package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class JungleBasinScenarioTest : ScenarioTestBase() {
    init {
        test("choose an untapped Forest on resolution, including nonbasic Forests") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Jungle Basin")
                .withCardOnBattlefield(1, "Forest", tapped = true)
                .withCardOnBattlefield(1, "Tropical Island")
                .withCardOnBattlefield(2, "Forest")
                .build()
            val basin = game.findCardsInHand(1, "Jungle Basin").single()
            val dual = game.findPermanent("Tropical Island")!!
            game.execute(PlayLand(game.player1Id, basin)).error shouldBe null
            game.state.getEntity(basin)!!.has<TappedComponent>() shouldBe true
            game.state.stack.size shouldBe 1
            game.resolveStack()

            val choice = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            choice.options shouldBe listOf(dual)
            choice.minSelections shouldBe 0
            game.selectCards(listOf(dual)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Tropical Island") shouldBe true
            game.isOnBattlefield("Jungle Basin") shouldBe true
        }

        test("with only a tapped Forest the land is sacrificed") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Jungle Basin")
                .withCardOnBattlefield(1, "Forest", tapped = true)
                .build()
            val basin = game.findCardsInHand(1, "Jungle Basin").single()
            game.execute(PlayLand(game.player1Id, basin)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Jungle Basin") shouldBe true
            game.isOnBattlefield("Forest") shouldBe true
        }
    }
}
