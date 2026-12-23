package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class JestersCapScenarioTest : ScenarioTestBase() {
    init {
        test("the Cap's controller chooses exactly three cards from the opponent's library") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jester's Cap")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Plains")
                .build()
            val lands = listOf("Mountain", "Forest", "Island")
            val selected = lands.map { game.findCardsInLibrary(2, it).single() }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Jester's Cap")!!,
                cardRegistry.getCard("Jester's Cap")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.selectCards(selected).error shouldBe null
            for (land in lands) game.isInExile(2, land) shouldBe true
            game.librarySize(2) shouldBe 1
            game.isInGraveyard(1, "Jester's Cap") shouldBe true
        }
    }
}
