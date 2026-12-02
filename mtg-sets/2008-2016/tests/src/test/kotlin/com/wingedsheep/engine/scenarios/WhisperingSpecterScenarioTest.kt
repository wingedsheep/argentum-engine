package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Whispering Specter (NPH #77) — {1}{B}{B} Creature — Phyrexian Specter, 1/1.
 *
 *   Flying, infect
 *   Whenever this creature deals combat damage to a player, you may sacrifice it. If you do, that
 *   player discards a card for each poison counter they have.
 */
class WhisperingSpecterScenarioTest : ScenarioTestBase() {

    private fun poison(game: TestGame): Int =
        game.state.getEntity(game.player2Id)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    private fun addPoison(game: TestGame, amount: Int) {
        game.state = game.state.updateEntity(game.player2Id) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.POISON, amount))
        }
    }

    /** The Specter has connected and its trigger is on the stack. */
    private fun specterConnects(vararg opponentHand: String, poisonBefore: Int = 0): TestGame {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Whispering Specter")
            .withCardInHand(1, "Lightning Bolt")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        opponentHand.forEach { builder = builder.withCardInHand(2, it) }
        val game = builder.build()
        if (poisonBefore > 0) addPoison(game, poisonBefore)

        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Whispering Specter" to 2)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareNoBlockers().error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        withClue("infect deals poison, not life loss") {
            game.getLifeTotal(2) shouldBe 20
            poison(game) shouldBe poisonBefore + 1
        }
        return game
    }

    init {
        test("the damaged player chooses a discard for each poison counter, including the new one") {
            val game = specterConnects("Hill Giant", "Centaur Courser", "Savannah Lions", poisonBefore = 1)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null

            game.isInGraveyard(1, "Whispering Specter") shouldBe true
            withClue("the damaged player chooses") {
                game.getPendingDecision()!!.playerId shouldBe game.player2Id
            }
            game.selectCards(
                game.findCardsInHand(2, "Hill Giant") + game.findCardsInHand(2, "Savannah Lions")
            ).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInGraveyard(2, "Savannah Lions") shouldBe true
            game.isInHand(2, "Centaur Courser") shouldBe true
            withClue("only the damaged player discards") { game.handSize(1) shouldBe 1 }
        }

        test("poison counters are counted on resolution, and a short hand is discarded whole") {
            val game = specterConnects("Hill Giant", "Centaur Courser")
            addPoison(game, 3)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.hasPendingDecision()) {
                game.selectCards(
                    game.findCardsInHand(2, "Hill Giant") + game.findCardsInHand(2, "Centaur Courser")
                ).error shouldBe null
            }
            game.resolveStack()

            game.handSize(2) shouldBe 0
        }

        test("declining keeps the Specter and the hand") {
            val game = specterConnects("Hill Giant", "Centaur Courser")
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Whispering Specter") shouldBe true
            game.handSize(2) shouldBe 2
        }

        test("if the Specter leaves before the trigger resolves, nothing is discarded") {
            val game = specterConnects("Hill Giant", "Centaur Courser")
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Whispering Specter")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Whispering Specter") shouldBe true

            if (game.hasPendingDecision()) {
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()
            }
            game.handSize(2) shouldBe 2
        }
    }
}
