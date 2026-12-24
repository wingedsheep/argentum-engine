package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.actions.ActionHandlerRegistry
import com.wingedsheep.engine.handlers.actions.ability.AbilityModule
import com.wingedsheep.engine.handlers.actions.combat.CombatModule
import com.wingedsheep.engine.handlers.actions.decision.DecisionModule
import com.wingedsheep.engine.handlers.actions.land.LandModule
import com.wingedsheep.engine.handlers.actions.morph.MorphModule
import com.wingedsheep.engine.handlers.actions.mulligan.MulliganModule
import com.wingedsheep.engine.handlers.actions.priority.PriorityModule
import com.wingedsheep.engine.handlers.actions.room.RoomModule
import com.wingedsheep.engine.handlers.actions.special.SpecialActionsModule
import com.wingedsheep.engine.handlers.actions.spell.SpellModule
import com.wingedsheep.engine.mechanics.SplitSecond
import com.wingedsheep.engine.replacement.OptionalReplacements
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.core.UndoPolicyComputer

/**
 * Wraps the result of [ActionProcessor.process] with an undo checkpoint policy.
 *
 * The engine computes the policy; the server follows it mechanically.
 */
data class ProcessedAction(
    val result: ExecutionResult,
    val undoPolicy: UndoCheckpointAction = UndoCheckpointAction.CLEAR
)

/**
 * The central action processor for the game engine.
 *
 * This is the main entry point for all game actions. It validates actions,
 * executes them against the game state, and returns the result.
 *
 * The processor is stateless - it's a pure function:
 * (GameState, GameAction) -> ProcessedAction(ExecutionResult, UndoCheckpointAction)
 *
 * Action handling is delegated to specialized handlers registered in the
 * ActionHandlerRegistry. This class serves as a thin facade that:
 * 1. Performs basic validation (game not over, player exists)
 * 2. Delegates to the appropriate handler via the registry
 */
class ActionProcessor(
    private val services: EngineServices,
    private val computeUndo: Boolean = true
) {
    /**
     * Backward-compatible constructor: wraps a CardRegistry in EngineServices.
     */
    constructor(cardRegistry: CardRegistry) : this(EngineServices(cardRegistry))

    /**
     * Registry that maps action types to their handlers.
     */
    private val registry = ActionHandlerRegistry().apply {
        registerModule(SpecialActionsModule(services))
        registerModule(PriorityModule(services))
        registerModule(LandModule(services))
        registerModule(MulliganModule(services))
        registerModule(CombatModule(services))
        registerModule(AbilityModule(services))
        registerModule(MorphModule(services))
        registerModule(RoomModule(services))
        registerModule(SpellModule(services))
        registerModule(DecisionModule(services))
    }

    private val forcedManaPaymentSafety = com.wingedsheep.engine.mechanics.mana.ForcedManaPaymentSafety(services)

    /**
     * Process a game action and return the result.
     *
     * @param state The current game state
     * @param action The action to process
     * @return ExecutionResult with new state, events, and its [Outcome]
     */
    fun process(state: GameState, action: GameAction): ProcessedAction {
        val validationError = validate(state, action)
        if (validationError != null) {
            return ProcessedAction(ExecutionResult.rejected(state, Rejection.IllegalAction(validationError)))
        }

        // The answer to an optional replacement's question: record it and replay the action that
        // asked it, from the state that action started from (OptionalReplacements).
        if (OptionalReplacements.answersReplay(state, action)) {
            val (restored, original, submitted) = OptionalReplacements.resume(state, action as SubmitDecision)
            val replayed = process(restored, original)
            val result = replayed.result
            if (result.outcome is Outcome.Rejected) return ProcessedAction(ExecutionResult.rejected(state, result.outcome.reason))
            return replayed.copy(result = result.copy(events = listOf(submitted) + result.events))
        }
        val start = OptionalReplacements.begin(state)

        // Handlers never detect triggers or check state-based actions themselves. The one settle
        // boundary does that for every action, paused or not (CR 117.5, 603.3).
        val initialized = ControlHistory.initialize(start)
        val executed = services.settler.settle(registry.execute(initialized, action), before = initialized).let {
            it.copy(state = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.settle(it.state))
        }
        val paymentError = forcedManaPaymentSafety.rejection(state, executed, action)
        val checked = paymentError?.let { ExecutionResult.error(state, it) } ?: executed

        // Action handlers may compose several immutable intermediate states before a nested
        // handler or resumed continuation rejects a later step. The public action contract is
        // atomic on error: retain only the rejection and hand back the entry state itself. A
        // rejected attempt therefore skips event-driven post-action bookkeeping entirely — its
        // events describe work that is being thrown away and must not reach the tracker. The
        // typed reason survives: validation refusals above are IllegalAction, and anything
        // execution rejects keeps its own reason.
        // The run met an optional replacement it has no answer for (or arrivals on top of a library
        // that its owner still has to order): throw the run away and ask on the starting state.
        OptionalReplacements.question(start, action, checked)?.let { return ProcessedAction(it) }

        val outcome = checked.outcome
        val result = if (outcome is Outcome.Rejected) {
            ExecutionResult.rejected(state, outcome.reason)
        } else {
            // Cards revealed into hand or bounced back to hand stay visible until a same-named
            // card is played — see [RevealedInHandTracker]. Paused actions are accepted in-flight
            // actions, so they retain this existing bookkeeping just like completed successes.
            com.wingedsheep.engine.mechanics.RevealedInHandTracker.applyAfterAction(OptionalReplacements.finish(checked))
        }
        val undoPolicy = if (computeUndo) {
            UndoPolicyComputer.compute(action, state, result, services.cardRegistry)
        } else {
            UndoCheckpointAction.CLEAR
        }
        return ProcessedAction(result, undoPolicy)
    }

    /**
     * Take a freshly initialized game to the point a player first acts.
     *
     * With a mulligan phase, nothing happens here: the last keep or bottom starts the game. With
     * [GameConfig.skipMulligans] every hand is kept at setup, so this runs the same tail the last
     * keep would — the opening-hand actions (CR 103.6), then turn 1, whose untap step gives no
     * one priority (CR 502.4) — and the first decision is a Leyline question or upkeep priority.
     * Every host that starts a game from [GameInitializer.initializeGame] calls this once.
     */
    fun beginGame(state: GameState, events: List<GameEvent> = emptyList()): ExecutionResult {
        val mulligans = state.turnOrder.map {
            state.getEntity(it)?.get<com.wingedsheep.engine.state.components.player.MulliganStateComponent>()
        }
        if (mulligans.any { it == null || !it.skipped || it.leylinePhaseStarted }) return ExecutionResult.success(state, events)
        val initialized = ControlHistory.initialize(state)
        return services.settler.settle(services.mulliganHandler.tryAdvancePastMulliganPhase(
            initialized, events, services.turnManager,
        ), before = initialized)
    }

    /**
     * The verdict [process] gives [action] before executing it: `null` when it is legal, otherwise
     * why not. The legal-action enumerators must never offer a fully-specified action this refuses —
     * `LegalActionsPassValidateTest` holds them to it.
     */
    fun validate(state: GameState, action: GameAction): String? =
        // Basic validation that applies to all actions, then the handler's own.
        validateBasics(state, action) ?: samePaymentTwice(action) ?: registry.validate(state, action)

    /** One card or permanent pays a cost once: naming it again doesn't make it two (CR 118.3). */
    private fun samePaymentTwice(action: GameAction): String? {
        val payment = when (action) {
            is CastSpell -> action.additionalCostPayment
            is ActivateAbility -> action.costPayment
            is CycleCard -> action.costPayment
            is TypecycleCard -> action.costPayment
            else -> null
        } ?: return null
        val chosen = listOf(
            payment.sacrificedPermanents, payment.discardedCards, payment.exiledCards, payment.variableCostPermanents.orEmpty(),
            payment.beheldCards, payment.revealedCards, payment.cardsPutOnLibrary, payment.tappedPermanents, payment.bouncedPermanents,
        )
        return "The same object can't pay a cost twice".takeIf { chosen.any { it.size != it.toSet().size } }
    }

    /**
     * Basic validation that applies to all actions.
     */
    private fun validateBasics(state: GameState, action: GameAction): String? {
        // Check game is not over
        if (state.gameOver) {
            return "Game is already over"
        }

        // Check player exists
        if (!state.turnOrder.contains(action.playerId)) {
            return "Unknown player: ${action.playerId}"
        }

        // Nobody has priority before the first turn (CR 103.8): until every player has kept and
        // bottomed, only mulligan decisions are made. A restarted game (CR 727) is back at that point.
        if (action !is TakeMulligan && action !is KeepHand && action !is BottomCards && action !is Concede &&
            com.wingedsheep.engine.handlers.MulliganHandler.openingHandsPending(state)
        ) {
            return "Opening hands are still being decided"
        }

        if (state.continuationStack.any { it is FinishForcedPlayContinuation } && state.pendingDecision != null &&
            action !is SubmitDecision && action !is Concede &&
            !(action is ActivateAbility && com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow.openFor(state, state.actorFor(action.playerId)) != null)) {
            return "Answer the current casting decision"
        }

        // Split second (CR 702.61): no spells, no non-mana activated abilities. An ActivateAbility
        // is decided by ActivationValidator, the only place that knows whether it's a mana ability.
        if (action !is ActivateAbility && SplitSecond.forbids(action) &&
            SplitSecond.isLocked(state, services.cardRegistry, services.conditionEvaluator)
        ) {
            return SplitSecond.REJECTION
        }

        return null
    }
}
