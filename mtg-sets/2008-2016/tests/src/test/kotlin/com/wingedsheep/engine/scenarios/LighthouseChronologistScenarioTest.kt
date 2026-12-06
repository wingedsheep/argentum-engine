package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Lighthouse Chronologist (ROE #75) — {1}{U} 1/3, Level up {U}.
 * LEVEL 4-6 — 2/4
 * LEVEL 7+ — 3/5, "At the beginning of each end step, if it's not your turn, take an extra turn
 * after this one."
 *
 * The level 7 ability is a granted any-player end-step trigger with an intervening "if it's not
 * your turn": it fires on the opponent's end step (giving its controller the next turn and the one
 * after it — ruling 2010-06-15), never on its controller's own end step, and not below level 7.
 */
class LighthouseChronologistScenarioTest : ScenarioTestBase() {

    private fun TestGame.addLevels(id: EntityId, n: Int) {
        state = state.updateEntity(id) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.LEVEL, n))
        }
    }

    private fun TestGame.pt(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }

    private fun TestGame.pendingExtraTurns(playerId: EntityId): Int =
        state.getEntity(playerId)?.get<ExtraTurnsComponent>()?.pending?.size ?: 0

    private fun TestGame.skippedTurns(playerId: EntityId): Int =
        state.getEntity(playerId)?.get<SkipNextTurnComponent>()?.turns ?: 0

    /** A board with the Chronologist at [levels] level counters, starting in [activePlayer]'s main phase. */
    private fun board(activePlayer: Int, levels: Int): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Lighthouse Chronologist")
            .apply { repeat(5) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Island") } }
            .withActivePlayer(activePlayer)
            .withPriorityPlayer(activePlayer)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val chronologist = game.findPermanent("Lighthouse Chronologist").shouldNotBeNull()
        if (levels > 0) game.addLevels(chronologist, levels)
        return game
    }

    init {
        test("power and toughness follow the level striations") {
            val game = board(activePlayer = 1, levels = 0)
            val chronologist = game.findPermanent("Lighthouse Chronologist")!!
            game.pt(chronologist) shouldBe (1 to 3)
            game.addLevels(chronologist, 4)
            game.pt(chronologist) shouldBe (2 to 4)
            game.addLevels(chronologist, 3)
            game.pt(chronologist) shouldBe (3 to 5)
        }

        test("level 7: on the opponent's end step its controller takes an extra turn after this one") {
            val game = board(activePlayer = 2, levels = 7)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            withClue("the extra turn is created for the Chronologist's controller") {
                game.pendingExtraTurns(game.player1Id) shouldBe 1
                game.skippedTurns(game.player2Id) shouldBe 1
            }

            // Turn order from here: Player1 (extra), Player1, then Player2.
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.activePlayerId shouldBe game.player1Id
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            withClue("Player1 takes a second turn in a row") {
                game.state.activePlayerId shouldBe game.player1Id
            }
        }

        test("level 7: nothing happens on its controller's own end step") {
            val game = board(activePlayer = 1, levels = 7)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.pendingExtraTurns(game.player1Id) shouldBe 0
            game.skippedTurns(game.player2Id) shouldBe 0
        }

        test("below level 7 the opponent's end step grants no extra turn") {
            val game = board(activePlayer = 2, levels = 6)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.pendingExtraTurns(game.player1Id) shouldBe 0
            game.skippedTurns(game.player2Id) shouldBe 0
        }
    }
}
