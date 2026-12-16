package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Intervention Pact: "The next time a source of your choice would deal damage to you this turn,
 * prevent that damage. You gain life equal to the damage prevented this way.
 * At the beginning of your next upkeep, pay {1}{W}{W}. If you don't, you lose the game."
 *
 * The spell suspends for the source choice and must then carry on to schedule the delayed upkeep
 * trigger — the chosen-source shield followed by a `then` effect, run end to end.
 */
class InterventionPactScenarioTest : ScenarioTestBase() {

    private fun TestGame.chooseSource(sourceName: String) {
        val decision = getPendingDecision()
        decision.shouldNotBeNull()
        decision.shouldBeInstanceOf<SelectCardsDecision>()
        val entityId = decision.options.first { id ->
            state.getEntity(id)?.get<CardComponent>()?.name == sourceName
        }
        submitDecision(CardsSelectedResponse(decision.id, listOf(entityId)))
    }

    /**
     * Player 2 attacks with a 4/2; player 1 casts the Pact naming the attacker, takes no damage and
     * gains 4. Then round to player 1's next upkeep, where the Pact's payment is asked for.
     */
    private fun pactTheAttackerAndReachUpkeep(): TestGame {
        var builder = scenario()
            .withPlayers("Pactmaker", "Attacker")
            .withCardInHand(1, "Intervention Pact")
            .withLandsOnBattlefield(1, "Plains", 3)
            .withCardOnBattlefield(2, "Alpine Grizzly") // 4/2
            .withActivePlayer(2)
            .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        repeat(3) { builder = builder.withCardInLibrary(1, "Plains") }
        repeat(3) { builder = builder.withCardInLibrary(2, "Plains") }
        val game = builder.build()

        game.declareAttackers(mapOf("Alpine Grizzly" to 1)).error shouldBe null
        game.passPriority() // P2 passes; P1 gets priority

        game.castSpell(1, "Intervention Pact").error shouldBe null
        game.passPriority() // P1 passes
        game.passPriority() // P2 passes → the Pact resolves

        game.chooseSource("Alpine Grizzly")

        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareNoBlockers()
        game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

        withClue("the Grizzly's 4 combat damage was prevented and became 4 life") {
            game.getLifeTotal(1) shouldBe 24
        }

        game.passUntilPhase(Phase.ENDING, Step.END)
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.state.activePlayerId shouldBe game.player1Id
        game.resolveStack()
        return game
    }

    init {
        test("prevents the chosen attacker's damage, gains that much life, and paying at upkeep keeps you in") {
            val game = pactTheAttackerAndReachUpkeep()

            game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            game.answerYesNo(true)
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.state.gameOver shouldBe false
            game.getLifeTotal(1) shouldBe 24
        }

        test("declining to pay {1}{W}{W} at your next upkeep loses the game") {
            val game = pactTheAttackerAndReachUpkeep()

            game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(false)
            game.resolveStack()

            game.state.gameOver shouldBe true
            game.state.winnerId shouldBe game.player2Id
        }
    }
}
