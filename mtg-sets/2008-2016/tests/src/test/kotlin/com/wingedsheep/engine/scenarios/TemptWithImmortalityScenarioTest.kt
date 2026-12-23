package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class TemptWithImmortalityScenarioTest : ScenarioTestBase() {
    init {
        test("an opponent accepting returns a creature for each player after the first") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tempt with Immortality")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Llanowar Elves")
                .withCardInGraveyard(2, "Serra Angel")
                .build()
            game.castSpell(1, "Tempt with Immortality").error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInGraveyard(1, "Grizzly Bears")).error shouldBe null
            game.resolveStack()
            game.state.pendingDecision!!.playerId shouldBe game.player2Id
            game.selectCards(game.findCardsInGraveyard(2, "Serra Angel")).error shouldBe null
            game.resolveStack()
            if (game.state.pendingDecision is SelectCardsDecision) {
                game.selectCards(game.findCardsInGraveyard(1, "Llanowar Elves")).error shouldBe null
                game.resolveStack()
            }
            game.state.projectedState.getController(game.findPermanent("Serra Angel")!!) shouldBe game.player2Id
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }
    }
}
