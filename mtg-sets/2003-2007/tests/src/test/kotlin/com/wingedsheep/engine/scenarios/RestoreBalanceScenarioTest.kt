package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.RestoreBalance
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Restore Balance — Suspend 6—{W}. Balance, except that creatures are sacrificed before cards are
 * discarded: lands, then creatures, then hands, each counted when its own part starts.
 */
class RestoreBalanceScenarioTest : ScenarioTestBase() {
    private fun TestGame.nameOf(id: EntityId): String? = state.getEntity(id)?.get<CardComponent>()?.name

    private fun TestGame.controlled(playerId: EntityId, name: String): Int =
        state.getBattlefield().count { state.projectedState.getController(it) == playerId && nameOf(it) == name }

    /** The pending card choice, which must belong to [playerId] and keep exactly [keep]. */
    private fun TestGame.choice(playerId: EntityId, keep: Int): SelectCardsDecision {
        val decision = getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe playerId
        decision.minSelections shouldBe keep
        decision.maxSelections shouldBe keep
        return decision
    }

    /** Player 1's next upkeep, with its triggers resolved as far as the first decision. */
    private fun TestGame.nextOwnUpkeep() {
        do {
            passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        } while (state.activePlayerId != player1Id)
        resolveStack()
    }

    /**
     * Suspend Restore Balance, wait out its six time counters and cast it, up to its first choice.
     * Player 2 has drawn one more card than player 1 by then, so the hands always differ.
     */
    private fun ScenarioBuilder.castRestoreBalance(): TestGame {
        val game = withCardInHand(1, "Restore Balance")
            .also { b -> repeat(12) { b.withCardInLibrary(1, "Plains").withCardInLibrary(2, "Forest") } }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val card = game.findCardsInHand(1, "Restore Balance").single()
        game.execute(SuspendCardFromHand(game.player1Id, card)).error shouldBe null
        repeat(6) { upkeep ->
            withClue("nothing to cast before the sixth upkeep (now ${upkeep + 1})") {
                game.hasPendingDecision() shouldBe false
            }
            game.nextOwnUpkeep()
        }
        game.answerYesNo(true).error shouldBe null
        game.resolveStack()
        return game
    }

    init {
        test("it evens out lands, then creatures, then hands") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Plains", 5)
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Hill Giant")
                .castRestoreBalance()
            val handBefore = game.handSize(2)
            val fewestCards = game.handSize(1)
            handBefore shouldBe fewestCards + 1

            game.selectCards(game.choice(game.player1Id, keep = 2).options.take(2)).error shouldBe null
            game.controlled(game.player1Id, "Plains") shouldBe 2
            game.controlled(game.player2Id, "Forest") shouldBe 2

            val creatures = game.choice(game.player2Id, keep = 1)
            withClue("creatures come before the discard, unlike Balance") {
                creatures.options.all { game.nameOf(it) == "Hill Giant" } shouldBe true
                game.handSize(2) shouldBe handBefore
            }
            game.selectCards(creatures.options.take(1)).error shouldBe null
            game.controlled(game.player1Id, "Grizzly Bears") shouldBe 1
            game.controlled(game.player2Id, "Hill Giant") shouldBe 1

            val hand = game.choice(game.player2Id, keep = fewestCards)
            game.selectCards(hand.options.take(fewestCards)).error shouldBe null
            game.handSize(1) shouldBe fewestCards
            game.handSize(2) shouldBe fewestCards
            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(1, "Restore Balance") shouldBe true
        }

        test("a land creature sacrificed with the lands isn't counted as a creature") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(1, "Dryad Arbor")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Hill Giant")
                .castRestoreBalance()

            val lands = game.choice(game.player1Id, keep = 2)
            game.selectCards(lands.options.filter { game.nameOf(it) == "Plains" }).error shouldBe null
            game.isInGraveyard(1, "Dryad Arbor") shouldBe true

            withClue("counted before the lands were sacrificed, player 2 would keep two") {
                game.choice(game.player2Id, keep = 1)
            }
        }

        test("a player with no lands or creatures makes everyone sacrifice all of theirs unasked") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .castRestoreBalance()

            withClue("the first question is already about hands") {
                game.choice(game.player2Id, keep = game.handSize(1))
            }
            game.controlled(game.player1Id, "Plains") shouldBe 0
            game.controlled(game.player1Id, "Grizzly Bears") shouldBe 0
        }

        test("it is white but has no mana cost, so it can't be cast from hand") {
            RestoreBalance.colors shouldBe setOf(Color.WHITE)
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInHand(1, "Restore Balance")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Restore Balance").error shouldNotBe null
            game.isInHand(1, "Restore Balance") shouldBe true
        }
    }
}
