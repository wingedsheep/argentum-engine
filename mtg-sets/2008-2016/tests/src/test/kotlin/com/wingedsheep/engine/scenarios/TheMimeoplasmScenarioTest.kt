package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class TheMimeoplasmScenarioTest : ScenarioTestBase() {
    init {
        test("copies one card and gets counters for the power of the other") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Mimeoplasm")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Serra Angel")
                .build()
            game.castSpell(1, "The Mimeoplasm").error shouldBe null
            game.resolveStack()

            val bear = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val angel = game.findCardsInGraveyard(2, "Serra Angel").single()
            game.selectCards(listOf(bear)).error shouldBe null
            game.findCardsInGraveyard(1, "Grizzly Bears") shouldBe listOf(bear)
            game.selectCards(listOf(angel)).error shouldBe null
            game.resolveStack()
            val copy = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(copy) shouldBe 6
            game.state.projectedState.getToughness(copy) shouldBe 6
            game.graveyardSize(1) shouldBe 0
            game.graveyardSize(2) shouldBe 0
        }
    }
}
