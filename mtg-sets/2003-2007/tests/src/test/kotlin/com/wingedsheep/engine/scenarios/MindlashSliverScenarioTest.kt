package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mindlash Sliver — All Slivers have "{1}, Sacrifice this permanent: Each player discards a card."
 */
class MindlashSliverScenarioTest : ScenarioTestBase() {

    private val grantedId by lazy {
        cardRegistry.requireCard("Mindlash Sliver").staticAbilities
            .filterIsInstance<GrantActivatedAbility>().single().ability.id
    }

    /** It is player 1's turn; player 1 has the Mindlash Sliver and player 2 a Metallic Sliver. */
    private fun board(priorityPlayer: Int) = scenario()
        .withPlayers("First", "Second")
        .withCardOnBattlefield(1, "Mindlash Sliver")
        .withCardOnBattlefield(1, "Hill Giant")
        .withLandsOnBattlefield(1, "Swamp", 1)
        .withCardOnBattlefield(2, "Metallic Sliver")
        .withLandsOnBattlefield(2, "Swamp", 1)
        .withCardInHand(2, "Savannah Lions")
        .withCardInHand(2, "Shock")
        .withActivePlayer(1)
        .withPriorityPlayer(priorityPlayer)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.activate(playerNumber: Int, source: String): ExecutionResult = execute(
        ActivateAbility(
            playerId = if (playerNumber == 1) player1Id else player2Id,
            sourceId = findPermanent(source)!!,
            abilityId = grantedId
        )
    )

    init {
        test("an opponent's Sliver can use it; players choose in turn order, then discard together") {
            val game = board(priorityPlayer = 2)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Centaur Courser")
                .build()

            game.activate(2, "Metallic Sliver").error shouldBe null
            withClue("the Sliver with the ability is sacrificed as a cost, not the Mindlash Sliver") {
                game.isInGraveyard(2, "Metallic Sliver") shouldBe true
                game.isOnBattlefield("Mindlash Sliver") shouldBe true
            }
            game.resolveStack()

            withClue("the active player chooses first, though the opponent activated it") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player1Id
            }
            game.selectCards(game.findCardsInHand(1, "Centaur Courser")).error shouldBe null

            withClue("nothing is discarded until every player has chosen") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player2Id
                game.handSize(1) shouldBe 2
            }
            game.selectCards(game.findCardsInHand(2, "Shock")).error shouldBe null

            game.isInGraveyard(1, "Centaur Courser") shouldBe true
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Shock") shouldBe true
            game.isInHand(2, "Savannah Lions") shouldBe true
        }

        test("Mindlash Sliver can sacrifice itself, and a player with no hand discards nothing") {
            val game = board(priorityPlayer = 1).build()

            game.activate(1, "Mindlash Sliver").error shouldBe null
            game.isInGraveyard(1, "Mindlash Sliver") shouldBe true
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player2Id
            game.selectCards(game.findCardsInHand(2, "Savannah Lions")).error shouldBe null

            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(2, "Savannah Lions") shouldBe true
            game.handSize(2) shouldBe 1
            withClue("only the sacrificed Sliver is in the empty-handed player's graveyard") {
                game.graveyardSize(1) shouldBe 1
            }
        }

        test("a permanent that isn't a Sliver doesn't have the ability") {
            val game = board(priorityPlayer = 1).build()

            game.activate(1, "Hill Giant").error shouldNotBe null
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
