package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.WheelOfFate
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Wheel of Fate — Suspend 4—{1}{R}. Each player discards their hand, then draws seven cards. */
class WheelOfFateScenarioTest : ScenarioTestBase() {

    /** Player 1's next upkeep, with its triggers resolved as far as the first decision. */
    private fun TestGame.nextOwnUpkeep() {
        do {
            passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        } while (state.activePlayerId != player1Id)
        resolveStack()
    }

    /** Suspend Wheel of Fate and wait out its four time counters, up to the "you may cast it" choice. */
    private fun suspendedUntilCastChoice(): TestGame {
        val game = scenario().withPlayers()
            .withLandsOnBattlefield(1, "Mountain", 2)
            .withCardInHand(1, "Wheel of Fate")
            .withCardInHand(2, "Hill Giant")
            .withCardInHand(2, "Grizzly Bears")
            .also { b -> repeat(20) { b.withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Forest") } }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val card = game.findCardsInHand(1, "Wheel of Fate").single()
        game.execute(SuspendCardFromHand(game.player1Id, card)).error shouldBe null
        game.isInExile(1, "Wheel of Fate") shouldBe true
        repeat(4) { upkeep ->
            withClue("nothing to cast before the fourth upkeep (now ${upkeep + 1})") {
                game.hasPendingDecision() shouldBe false
            }
            game.nextOwnUpkeep()
        }
        game.hasPendingDecision() shouldBe true
        return game
    }

    init {
        test("each player discards their whole hand and draws seven new cards") {
            val game = suspendedUntilCastChoice()
            val players = listOf(game.player1Id, game.player2Id)
            val hands = players.associateWith { game.state.getHand(it).toList() }
            val libraries = players.associateWith { game.state.getLibrary(it).toList() }
            withClue("the hands differ, so each player's own discard is visible") {
                hands.getValue(game.player1Id).size shouldNotBe hands.getValue(game.player2Id).size
            }

            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            for (player in players) {
                val newHand = game.state.getHand(player)
                newHand.size shouldBe 7
                libraries.getValue(player) shouldContainAll newHand
                game.state.getLibrary(player).size shouldBe libraries.getValue(player).size - 7
            }
            game.state.getGraveyard(game.player2Id) shouldContainExactlyInAnyOrder hands.getValue(game.player2Id)
            game.state.getGraveyard(game.player1Id) shouldContainAll hands.getValue(game.player1Id)
            withClue("player 1's old hand plus Wheel of Fate itself") {
                game.graveyardSize(1) shouldBe hands.getValue(game.player1Id).size + 1
                game.isInGraveyard(1, "Wheel of Fate") shouldBe true
            }
        }

        test("declining to cast it leaves it in exile and every hand alone") {
            val game = suspendedUntilCastChoice()
            val handSizes = game.handSize(1) to game.handSize(2)

            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isInExile(1, "Wheel of Fate") shouldBe true
            (game.handSize(1) to game.handSize(2)) shouldBe handSizes
            game.graveyardSize(2) shouldBe 0
        }

        test("it is red but has no mana cost, so it can't be cast from hand") {
            WheelOfFate.colors shouldBe setOf(Color.RED)
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Wheel of Fate")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Wheel of Fate").error shouldNotBe null
            game.isInHand(1, "Wheel of Fate") shouldBe true
        }
    }
}
