package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PerishTheThoughtScenarioTest : ScenarioTestBase() {
    init {
        fun base() = scenario().withPlayers("P1", "P2")
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .withCardInHand(1, "Perish the Thought")
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withCardInLibrary(2, "Island").withCardInLibrary(2, "Island")

        test("caster chooses the card and that player shuffles it into their library") {
            val game = base().withCardInHand(2, "Forest").withCardInHand(2, "Grizzly Bears").build()
            game.castSpellTargetingPlayer(1, "Perish the Thought", 2).error shouldBe null
            game.resolveStack()
            val decision = game.state.pendingDecision as SelectCardsDecision
            decision.playerId shouldBe game.player1Id
            val bear = game.state.getHand(game.player2Id).first {
                game.state.getEntity(it)?.get<CardComponent>()?.name == "Grizzly Bears"
            }
            val result = game.selectCards(listOf(bear))
            result.error shouldBe null
            result.events.filterIsInstance<LibraryShuffledEvent>().map { it.playerId } shouldBe listOf(game.player2Id)
            game.resolveStack()
            game.state.getLibrary(game.player2Id).contains(bear) shouldBe true
            game.isInHand(2, "Forest") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe false
        }

        test("empty hand: no card is chosen and no shuffle occurs") {
            val game = base().build()
            game.castSpellTargetingPlayer(1, "Perish the Thought", 2).error shouldBe null
            val results = game.resolveStack()
            game.state.pendingDecision shouldBe null
            results.flatMap { it.events }.filterIsInstance<LibraryShuffledEvent>().isEmpty() shouldBe true
            game.isInGraveyard(1, "Perish the Thought") shouldBe true
        }
    }
}
