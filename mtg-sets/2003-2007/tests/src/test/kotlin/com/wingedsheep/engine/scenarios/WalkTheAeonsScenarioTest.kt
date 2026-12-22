package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Walk the Aeons (TSP #93) — {4}{U}{U} Sorcery.
 * "Buyback—Sacrifice three Islands. Target player takes an extra turn after this one."
 *
 * The first card whose buyback is a non-mana cost: declaring buyback sacrifices three Islands as
 * the spell is cast and returns the card to hand as it resolves. Non-Island lands can't pay it.
 */
class WalkTheAeonsScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Walk the Aeons")
        .withLandsOnBattlefield(1, "Island", 6)
        .withLandsOnBattlefield(1, "Plains", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.castWalk(
        targetPlayer: EntityId,
        buyback: Boolean,
        sacrificed: List<EntityId> = emptyList(),
    ): ExecutionResult {
        val spell = findCardsInHand(1, "Walk the Aeons").first()
        return execute(
            CastSpell(
                playerId = player1Id,
                cardId = spell,
                targets = listOf(ChosenTarget.Player(targetPlayer)),
                declaredCostSlot = if (buyback) ChoiceSlot.BOUGHT_BACK else null,
                additionalCostPayment = if (buyback) AdditionalCostPayment(sacrificedPermanents = sacrificed) else null,
            )
        )
    }

    private fun TestGame.pendingExtraTurns(playerId: EntityId): Int =
        state.getEntity(playerId)?.get<ExtraTurnsComponent>()?.pending?.size ?: 0

    init {
        test("with buyback it sacrifices three Islands, grants the extra turn, and returns to hand") {
            val game = board()
            val islands = game.findPermanents("Island").take(3)

            game.castWalk(game.player2Id, buyback = true, sacrificed = islands).error shouldBe null
            withClue("the three chosen Islands are sacrificed as the spell is cast") {
                game.findPermanents("Island").size shouldBe 3
                islands.none { it in game.findPermanents("Island") } shouldBe true
            }
            game.resolveStack()

            game.pendingExtraTurns(game.player2Id) shouldBe 1
            game.pendingExtraTurns(game.player1Id) shouldBe 0
            game.isInHand(1, "Walk the Aeons") shouldBe true
            game.isInGraveyard(1, "Walk the Aeons") shouldBe false
        }

        test("without buyback the caster takes the extra turn and the card goes to the graveyard") {
            val game = board()

            game.castWalk(game.player1Id, buyback = false).error shouldBe null
            game.resolveStack()

            game.pendingExtraTurns(game.player1Id) shouldBe 1
            game.findPermanents("Island").size shouldBe 6
            game.isInGraveyard(1, "Walk the Aeons") shouldBe true
        }

        test("the buyback cast option names its non-mana cost") {
            val game = board()
            game.getLegalActions(1).map { it.description } shouldContain
                "Cast Walk the Aeons (Buyback — Sacrifice three Island lands)"
        }

        test("Plains can't pay the buyback cost") {
            val game = board()
            val plains = game.findPermanents("Plains").take(3)

            game.castWalk(game.player1Id, buyback = true, sacrificed = plains).error.shouldNotBeNull()
            game.findPermanents("Plains").size shouldBe 4
            game.isInHand(1, "Walk the Aeons") shouldBe true
        }

        test("two Islands can't pay the buyback cost") {
            val game = board()

            game.castWalk(game.player1Id, buyback = true, sacrificed = game.findPermanents("Island").take(2))
                .error.shouldNotBeNull()
            game.findPermanents("Island").size shouldBe 6
        }
    }
}
