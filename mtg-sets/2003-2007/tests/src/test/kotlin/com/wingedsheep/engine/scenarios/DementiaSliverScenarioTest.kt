package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Dementia Sliver — All Slivers have "{T}: Choose a card name. Target opponent reveals a card at
 * random from their hand. If that card has the chosen name, that player discards it. Activate only
 * during your turn."
 */
class DementiaSliverScenarioTest : ScenarioTestBase() {

    private val grantedId by lazy {
        cardRegistry.requireCard("Dementia Sliver").staticAbilities
            .filterIsInstance<GrantActivatedAbility>().single().ability.id
    }

    /** Player 1 has the Dementia Sliver; [sliverController] has the Metallic Sliver that uses the grant. */
    private fun board(sliverController: Int, activePlayer: Int, priorityPlayer: Int = activePlayer) = scenario()
        .withPlayers("First", "Second")
        .withCardOnBattlefield(1, "Dementia Sliver")
        .withCardOnBattlefield(sliverController, "Metallic Sliver")
        .withCardsInHand(1, "Grizzly Bears", 2)
        .withCardsInHand(2, "Grizzly Bears", 2)
        .withActivePlayer(activePlayer)
        .withPriorityPlayer(priorityPlayer)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.activateMetallic(playerNumber: Int): ExecutionResult {
        val (me, opponent) = if (playerNumber == 1) player1Id to player2Id else player2Id to player1Id
        return execute(
            ActivateAbility(
                playerId = me,
                sourceId = findPermanent("Metallic Sliver")!!,
                abilityId = grantedId,
                targets = listOf(ChosenTarget.Player(opponent))
            )
        )
    }

    /** Resolve the ability up to the name choice, name [cardName], and return that step's result. */
    private fun TestGame.resolveNaming(playerNumber: Int, cardName: String): ExecutionResult {
        resolveStack()
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        decision.playerId shouldBe if (playerNumber == 1) player1Id else player2Id
        val result = submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf(cardName)))
        result.error shouldBe null
        return result
    }

    init {
        test("naming the revealed card discards that one card, not every card with the name") {
            val game = board(sliverController = 1, activePlayer = 1)

            game.activateMetallic(1).error shouldBe null
            val result = game.resolveNaming(1, "Grizzly Bears")

            val reveal = result.events.filterIsInstance<CardsRevealedEvent>().single()
            reveal.cardNames shouldBe listOf("Grizzly Bears")
            game.findCardsInGraveyard(2, "Grizzly Bears") shouldBe reveal.cardIds
            game.handSize(2) shouldBe 1
            game.handSize(1) shouldBe 2
        }

        test("a wrong name still reveals a card but discards nothing") {
            val game = board(sliverController = 1, activePlayer = 1)

            game.activateMetallic(1).error shouldBe null
            val result = game.resolveNaming(1, "Hill Giant")

            result.events.filterIsInstance<CardsRevealedEvent>().single().cardIds.size shouldBe 1
            game.handSize(2) shouldBe 2
            game.graveyardSize(2) shouldBe 0
        }

        test("an opponent's Sliver has the ability, aimed at that player's opponent on that player's turn") {
            val game = board(sliverController = 2, activePlayer = 2)

            game.activateMetallic(2).error shouldBe null
            game.resolveNaming(2, "Grizzly Bears")

            game.handSize(1) shouldBe 1
            game.graveyardSize(1) shouldBe 1
            game.handSize(2) shouldBe 2
        }

        test("a Sliver's controller can't activate it during another player's turn") {
            val game = board(sliverController = 2, activePlayer = 1, priorityPlayer = 2)

            game.activateMetallic(2).error shouldNotBe null
            game.state.stack.isEmpty() shouldBe true
        }
    }
}
