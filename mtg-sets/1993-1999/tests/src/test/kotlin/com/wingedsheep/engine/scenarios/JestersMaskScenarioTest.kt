package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class JestersMaskScenarioTest : ScenarioTestBase() {
    init {
        test("the controller chooses a new hand from the opponent's library including the old hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jester's Mask")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInHand(2, "Counterspell")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Forest")
                .build()
            val forest = game.findCardsInLibrary(2, "Forest").single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Jester's Mask")!!,
                cardRegistry.getCard("Jester's Mask")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.keepLibraryOrder().error shouldBe null
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.selectCards(listOf(forest)).error shouldBe null
            game.handSize(2) shouldBe 1
            game.isInHand(2, "Forest") shouldBe true
            game.findCardsInLibrary(2, "Counterspell").size shouldBe 1
            game.isInGraveyard(1, "Jester's Mask") shouldBe true
        }
    }
}
