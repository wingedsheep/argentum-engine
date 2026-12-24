package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ThranTomeScenarioTest : ScenarioTestBase() {
    init {
        test("the targeted opponent chooses the graveyard card before two draws") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Thran Tome")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Plains")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Thran Tome")!!,
                cardRegistry.getCard("Thran Tome")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.selectCards(game.findCardsInLibrary(1, "Hill Giant")).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInHand(1, "Island") shouldBe true
            game.isInHand(1, "Plains") shouldBe true
        }
    }
}
