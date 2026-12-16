package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Bitter Ordeal (FUT #80) — "Search target player's library for a card and exile it. Then that
 * player shuffles. Gravestorm (When you cast this spell, copy it for each permanent put into a
 * graveyard this turn. You may choose new targets for the copies.)"
 *
 * Gravestorm is a cast trigger whose copy count is the game-wide number of permanents put into a
 * graveyard from the battlefield this turn; each copy may target a different player.
 */
class BitterOrdealScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, "Bitter Ordeal")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Swamp", 3)
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Island")
        .withCardInLibrary(2, "Plains")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.libraryCard(owner: EntityId, name: String): EntityId =
        state.getLibrary(owner).first { state.getEntity(it)?.get<CardComponent>()?.name == name }

    private fun TestGame.searchAndTake(searchedOwner: EntityId, name: String) {
        val search = getPendingDecision()
        search.shouldBeInstanceOf<SelectCardsDecision>()
        search.playerId shouldBe player1Id
        search.minSelections shouldBe 1
        search.maxSelections shouldBe 1
        val card = libraryCard(searchedOwner, name)
        selectCards(listOf(card)).error shouldBe null
        resolveStack()
        state.getExile(searchedOwner).contains(card) shouldBe true
    }

    init {
        context("Bitter Ordeal") {

            test("a creature that died this turn makes one copy, which may target another player") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!

                game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
                game.resolveStack()
                game.findPermanent("Grizzly Bears") shouldBe null

                game.castSpellTargetingPlayer(1, "Bitter Ordeal", 2).error shouldBe null
                withClue("the spell plus its gravestorm trigger") {
                    game.state.stack.size shouldBe 2
                }
                game.resolveStack()

                withClue("one copy is made, and its controller may retarget it") {
                    game.state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
                }
                game.selectTargets(listOf(game.player1Id)).error shouldBe null
                game.resolveStack()

                withClue("the copy resolves first and searches Alice's library") {
                    game.searchAndTake(game.player1Id, "Forest")
                }
                withClue("then the original searches Bob's library") {
                    game.searchAndTake(game.player2Id, "Island")
                }
                game.state.stack.size shouldBe 0
                game.state.getExile(game.player2Id).size shouldBe 1
            }

            test("with no permanent put into a graveyard this turn, it makes no copies") {
                val game = board()

                game.castSpellTargetingPlayer(1, "Bitter Ordeal", 2).error shouldBe null
                game.resolveStack()

                game.searchAndTake(game.player2Id, "Plains")
                game.state.pendingDecision shouldBe null
                game.state.stack.size shouldBe 0
                withClue("Alice's library is untouched") {
                    game.state.getExile(game.player1Id).size shouldBe 0
                }
            }
        }
    }
}
