package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Shivan Wumpus — "When this creature enters, any player may sacrifice a land of their choice.
 * If a player does, put this creature on top of its owner's library."
 *
 * The 2007-02-01 ruling is the one worth pinning: the active player is asked first, then each other
 * player, and once someone sacrifices "all remaining players still get the option" — the second
 * move finds the Wumpus already gone and does nothing.
 */
class ShivanWumpusScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.castable() = this
        .withCardInHand(1, "Shivan Wumpus")
        .withLandsOnBattlefield(1, "Mountain", 4)
        .withCardInLibrary(1, "Grizzly Bears")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.castWumpusAndResolveTrigger() {
        castSpell(1, "Shivan Wumpus").error shouldBe null
        resolveStack()
    }

    private fun TestGame.topOfLibraryName(playerNumber: Int): String? {
        val playerId = if (playerNumber == 1) player1Id else player2Id
        return state.getLibrary(playerId).firstOrNull()
            ?.let { state.getEntity(it)?.get<CardComponent>()?.name }
    }

    init {
        test("when every player declines, Shivan Wumpus stays on the battlefield") {
            val game = scenario().withPlayers()
                .castable()
                .withLandsOnBattlefield(2, "Forest", 1)
                .build()

            game.castWumpusAndResolveTrigger()

            withClue("the active player is asked first") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player1Id
            }
            game.skipSelection().error shouldBe null
            withClue("then the next player in turn order") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player2Id
            }
            game.skipSelection().error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Shivan Wumpus") shouldBe true
            game.findPermanents("Mountain") shouldHaveSize 4
            game.isOnBattlefield("Forest") shouldBe true
        }

        test("an opponent sacrificing a land puts Shivan Wumpus on top of its owner's library") {
            val game = scenario().withPlayers()
                .castable()
                .withLandsOnBattlefield(2, "Forest", 1)
                .build()

            game.castWumpusAndResolveTrigger()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player1Id
            game.skipSelection().error shouldBe null
            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player2Id
            game.selectCards(listOf(game.findPermanent("Forest")!!)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Forest") shouldBe true
            game.isOnBattlefield("Shivan Wumpus") shouldBe false
            withClue("it goes to its owner's library, not the sacrificing player's") {
                game.topOfLibraryName(1) shouldBe "Shivan Wumpus"
                game.findCardsInLibrary(2, "Shivan Wumpus") shouldHaveSize 0
            }
        }

        test("ruling: after one player sacrifices, the remaining players still get the option") {
            val game = scenario().withPlayers()
                .castable()
                .withLandsOnBattlefield(2, "Forest", 1)
                .build()
            val libraryBefore = game.librarySize(1)

            game.castWumpusAndResolveTrigger()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player1Id
            game.selectCards(listOf(game.findPermanents("Mountain").first())).error shouldBe null

            withClue("the opponent is still asked once the Wumpus is already on top of the library") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player2Id
            }
            game.selectCards(listOf(game.findPermanent("Forest")!!)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Mountain") shouldBe true
            game.isInGraveyard(2, "Forest") shouldBe true
            game.findPermanents("Mountain") shouldHaveSize 3
            game.isOnBattlefield("Shivan Wumpus") shouldBe false
            withClue("the second payer's move finds the Wumpus already gone and does nothing") {
                game.topOfLibraryName(1) shouldBe "Shivan Wumpus"
                game.findCardsInLibrary(1, "Shivan Wumpus") shouldHaveSize 1
                game.librarySize(1) shouldBe libraryBefore + 1
            }
        }

        test("a player who controls no land is not offered the sacrifice") {
            val game = scenario().withPlayers()
                .castable()
                .build()

            game.castWumpusAndResolveTrigger()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player1Id
            game.skipSelection().error shouldBe null
            game.resolveStack()

            game.getPendingDecision() shouldBe null
            game.isOnBattlefield("Shivan Wumpus") shouldBe true
        }
    }
}
