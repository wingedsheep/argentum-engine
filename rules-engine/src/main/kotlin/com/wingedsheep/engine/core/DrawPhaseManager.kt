package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.drawing.DrawCardsExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.ReplacementEffectProcessor
import com.wingedsheep.engine.handlers.effects.drawing.DrawCardPrimitive
import com.wingedsheep.engine.handlers.effects.drawing.DrawReplacementDispatcher
import com.wingedsheep.engine.handlers.effects.drawing.DrawLoop
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.state.components.player.SkipDrawStepComponent
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.scripting.DrawDuringOtherDrawSteps
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * Handles draw step execution.
 *
 * Delegates all draw mechanics to [DrawCardsExecutor], which shares the same
 * primitives ([DrawCardPrimitive], [DrawReplacementDispatcher], [DrawLoop])
 * with spell/ability draws.
 *
 * This manager's only job is the draw-step setup: first-turn skip, teammate
 * draws, and the draw-count announcement. Whether the step is skipped by an effect is
 * asked before it begins, by [TurnManager] through [skipDrawStep].
 */
class DrawPhaseManager(
    private val cardRegistry: CardRegistry,
    @Suppress("unused") private val decisionHandler: DecisionHandler,
    effectExecutor: ((GameState, Effect, EffectContext) -> EffectResult)?,
    replacementProcessor: ReplacementEffectProcessor,
    private val predicateEvaluator: PredicateEvaluator,
    private val amountEvaluator: DynamicAmountEvaluator = predicateEvaluator.amounts
) {
    private val drawExecutor = DrawCardsExecutor(
        cardRegistry = cardRegistry,
        effectExecutor = effectExecutor,
        replacementProcessor = replacementProcessor,
        amountEvaluator = amountEvaluator
    )

    /**
     * Perform the draw step (active player draws a card).
     * Skips the draw on the first turn for the first player (standard rule).
     */
    fun performDrawStep(stateIn: GameState): ExecutionResult {
        val activePlayer = stateIn.activePlayerId
            ?: return ExecutionResult.error(stateIn, "No active player")

        // CR 800.4j: a turn whose active player has left the game continues without an
        // active player — there is no one to take the draw turn-based action, so it doesn't
        // happen. (Their library is gone too, so attempting it would be a spurious deck-out.)
        if (stateIn.getEntity(activePlayer)
                ?.has<PlayerLostComponent>() == true
        ) {
            return ExecutionResult.success(
                stateIn.withPriority(activePlayer),
                listOf(StepChangedEvent(Step.DRAW))
            )
        }

        // Snapshot the active player's cards-drawn-this-turn count as the draw step begins,
        // before the turn-based draw (CR 504.1). The first card drawn from here on is "the first
        // card they draw in this draw step" — the one `DrawEvent.firstInDrawStep` singles out (skipped
        // by Orcish Bowmasters, the only one Wiretapping sees). Captured for
        // every draw-step entry (including the first-turn path below) so a later in-step draw
        // is still identified correctly. See GameState.drawStepStartDrawCountByPlayer.
        val drawnSoFar = stateIn.getEntity(activePlayer)
            ?.get<CardsDrawnThisTurnComponent>()?.count ?: 0
        val state = stateIn.copy(
            drawStepStartDrawCountByPlayer = stateIn.drawStepStartDrawCountByPlayer + (activePlayer to drawnSoFar)
        )

        // CR 103.8a / 810.6: the player (or team) that goes first skips the draw step of its first
        // turn; CR 103.8c — no one skips in a game that began with 3+ players. The skip therefore
        // applies only to a genuine heads-up game: exactly two players (a 1v1 — each its own
        // singleton team), or a 2-team Two-Headed Giant pod where the two teams alternate shared
        // turns. A Team vs. Team pod (4/6/8 players taking individual turns) is a 3+-player game, so
        // no one skips — which is why this is gated on sharesTeamTurns, not just `teams.size == 2`.
        if (isStartingDrawSkip(state, activePlayer)) {
            return ExecutionResult.success(
                state.withPriority(activePlayer),
                listOf(StepChangedEvent(Step.DRAW))
            )
        }

        // CR 805.4b — each player on the active team draws during the team's draw step. Draw the
        // teammates first (a team draws in any order it likes, 805.6a), then the active player last.
        // In a non-team game — and in Team vs. Team, where each player draws only on their own turn
        // (CR 808.4) — there are no shared-turn teammates and this list is empty.
        return drawForTeam(state, activePlayer, state.sharedTurnTeam(activePlayer).filter { it != activePlayer })
    }

    /**
     * The draw step's draws from [teammates] onwards, then [activePlayer]'s. A teammate's draw can
     * pause (a miracle reveal, an optional draw replacement); the team's remaining draws wait
     * beneath that question in a [DrawStepTeamDrawsContinuation], which resumes here.
     */
    fun drawForTeam(state: GameState, activePlayer: EntityId, teammates: List<EntityId>): ExecutionResult {
        var s = state
        val teammateEvents = mutableListOf<GameEvent>()
        for ((index, teammate) in teammates.withIndex()) {
            val rest = DrawStepTeamDrawsContinuation(activePlayer, teammates.drop(index + 1))
            val r = drawCards(s.pushContinuation(rest), teammate, 1)
            if (r.outcome is Outcome.Paused) {
                return ExecutionResult.propagatePause(r.newState, teammateEvents + r.events)
            }
            val (popped, afterPop) = r.newState.popContinuation()
            check(popped == rest) { "A completed teammate draw must leave the team's frame on top" }
            s = afterPop
            teammateEvents.addAll(r.events)
        }

        // "You draw a card during each opponent's draw step" (Teferi, Who Slows the Sunset's emblem):
        // those draws follow the active player's, with no priority in between. Their frame sits
        // beneath the active player's draw too, so a pause there still leads to them.
        val otherDraws = otherPlayersDrawStepDraws(s, activePlayer)
        val otherFrame = DrawStepOtherDrawsContinuation(activePlayer, otherDraws)
        val drawResult = drawCards(if (otherDraws.isEmpty()) s else s.pushContinuation(otherFrame), activePlayer, 1)
        if (drawResult.outcome !is Outcome.Done) {
            return drawResult
        }
        if (otherDraws.isEmpty()) {
            val newState = drawResult.newState.withPriority(activePlayer)
            return ExecutionResult.success(newState, teammateEvents + drawResult.events + StepChangedEvent(Step.DRAW))
        }
        val (popped, afterPop) = drawResult.newState.popContinuation()
        check(popped == otherFrame) { "A completed draw-step draw must leave the other players' frame on top" }
        val rest = drawForOthers(afterPop, activePlayer, otherDraws)
        return rest.copy(events = teammateEvents + drawResult.events + rest.events)
    }

    /**
     * The draw step's draws by players other than the active one, one card per entry of [drawers]
     * in order, then priority to [activePlayer]. Each draw sits above a [DrawStepOtherDrawsContinuation]
     * holding the ones after it — including an empty one beneath the last, so a draw that pauses
     * (a miracle reveal: an opponent's draw step is their first draw that turn) still hands priority
     * back to the active player rather than to the drawer.
     */
    fun drawForOthers(state: GameState, activePlayer: EntityId, drawers: List<EntityId>): ExecutionResult {
        var s = state
        val events = mutableListOf<GameEvent>()
        for ((index, drawer) in drawers.withIndex()) {
            val rest = DrawStepOtherDrawsContinuation(activePlayer, drawers.drop(index + 1))
            val r = drawCards(s.pushContinuation(rest), drawer, 1)
            if (r.outcome is Outcome.Paused) {
                return ExecutionResult.propagatePause(r.newState, events + r.events)
            }
            if (r.outcome !is Outcome.Done) return r
            val (popped, afterPop) = r.newState.popContinuation()
            check(popped == rest) { "A completed draw-step draw must leave the other players' frame on top" }
            s = afterPop
            events.addAll(r.events)
        }
        return ExecutionResult.success(s.withPriority(activePlayer), events + StepChangedEvent(Step.DRAW))
    }

    /**
     * One entry per card a non-active player draws during [activePlayer]'s draw step through a
     * [DrawDuringOtherDrawSteps] they control, in APNAP order (CR 101.4) — the active team itself
     * excluded, since it is that team's own draw step. Empty, after one scan, in the usual game.
     */
    private fun otherPlayersDrawStepDraws(state: GameState, activePlayer: EntityId): List<EntityId> {
        val activeTeam = state.sharedTurnTeam(activePlayer)
        fun countFor(drawer: (EntityId) -> Boolean) =
            standingStatics(state, cardRegistry, predicateEvaluator, DrawDuringOtherDrawSteps::class) { ability, _, controller ->
                drawer(controller) && controller !in activeTeam &&
                    actsInStepOf(state, ability.duringStepsOf, controller, activePlayer)
            }.size
        if (countFor { true } == 0) return emptyList()
        return state.apnapOrder.flatMap { player -> List(countFor { it == player }) { player } }
    }

    /** The opening draw skip of CR 103.8a/b; see [performDrawStep] for which games have one. */
    private fun isStartingDrawSkip(state: GameState, activePlayer: EntityId): Boolean {
        val isHeadsUp = state.activePlayers.size == 2 ||
            (state.format.sharesTeamTurns && state.teams.size == 2)
        return state.turnNumber == 1 && activePlayer == state.turnOrder.first() && isHeadsUp
    }

    /**
     * Asked as [activePlayer]'s draw step would begin: null when the step happens, otherwise the
     * state with the skip that took it accounted for. Once the step has begun it can no longer be
     * skipped (CR 614.10), so nothing in the step itself asks again.
     *
     * A player's skip is their team's (CR 805.8). One skipped step uses up one pending skip on the
     * team and the rest wait for later ones (CR 614.10a); a standing skip isn't used up. A pending
     * skip also waits out the starting player's opening skip, which it had no part in.
     */
    fun skipDrawStep(state: GameState, activePlayer: EntityId): GameState? {
        val team = state.sharedTurnTeam(activePlayer)
        val pending = team.firstOrNull { state.getEntity(it)?.has<SkipDrawStepComponent>() == true }
        if (pending != null && !isStartingDrawSkip(state, activePlayer)) return consumeDrawStepSkip(state, pending)
        return state.takeIf { team.any { member -> skipsDrawStep(state, member) } }
    }

    private fun consumeDrawStepSkip(state: GameState, playerId: EntityId): GameState =
        state.updateEntity(playerId) { container ->
            val remaining = (container.get<SkipDrawStepComponent>()?.steps ?: 1) - 1
            if (remaining > 0) container.with(SkipDrawStepComponent(remaining))
            else container.without<SkipDrawStepComponent>()
        }

    /**
     * Whether a standing [SkipStepOrPhase] for the draw step applies to [playerId] ("Skip your
     * draw step" — Colfenor's Plans). A turn-based scan rather than a continuous-projection value,
     * because a skipped step belongs to the turn, not to a characteristic; the same reader as
     * the untap step's ([hasStandingSkip]), so a Room face's static counts only while its door is
     * unlocked (CR 709.5) and a permanent that lost its abilities no longer skips anything.
     */
    private fun skipsDrawStep(state: GameState, playerId: EntityId): Boolean =
        hasStandingSkip(state, cardRegistry, predicateEvaluator, playerId, TurnPart.DRAW_STEP)

    /**
     * Draw [count] cards for [playerId] as part of the draw step.
     *
     * Delegates to [DrawCardsExecutor.executeDraws] so the draw-step path and
     * the spell/ability path share the same primitives.
     *
     * @param announce `false` when [count] is the tail of a draw that was already
     *     announced and then paused — see [DrawCardsExecutor.executeDraws].
     */
    fun drawCards(
        state: GameState,
        playerId: EntityId,
        count: Int,
        announce: Boolean = true
    ): ExecutionResult {
        return drawExecutor.executeDraws(
            state = state,
            playerId = playerId,
            count = count,
            isDrawStep = true,
            emptyLibraryReason = "Library is empty",
            announce = announce
        ).toExecutionResult()
    }
}
