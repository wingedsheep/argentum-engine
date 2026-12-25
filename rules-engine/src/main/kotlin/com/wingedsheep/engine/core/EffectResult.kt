package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.model.EntityId

/**
 * Result of executing an effect within the effect pipeline.
 *
 * Extends the core [ExecutionResult] fields with pipeline-internal data
 * ([updatedCollections], [updatedSubtypeGroups]) that composite executors
 * merge into [com.wingedsheep.engine.handlers.PipelineState] between
 * sub-effect steps. These fields never leave the effect execution subsystem.
 */
data class EffectResult(
    val state: GameState,
    val events: List<GameEvent> = emptyList(),
    val outcome: Outcome = Outcome.Done,
    /** Card collections produced by pipeline effects (GatherCards, SelectFromCollection, etc.) */
    val updatedCollections: Map<String, List<EntityId>> = emptyMap(),
    /** Subtype-group lists produced by pipeline effects (GatherSubtypes, etc.) */
    val updatedSubtypeGroups: Map<String, List<Set<String>>> = emptyMap(),
    /** Named numeric values produced by pipeline effects (StoreNumber, etc.). */
    val updatedStoredNumbers: Map<String, Int> = emptyMap(),
    /** Named string values produced by pipeline effects (StoreCardName, etc.). */
    val updatedChosenValues: Map<String, String> = emptyMap(),
    /**
     * LKI snapshots of permanents sacrificed by a sacrifice *effect* during this step.
     * Composite executors merge these into [EffectContext.sacrificedPermanents] so a
     * following sibling effect (e.g. "gain life equal to its toughness") can read the
     * sacrificed permanent's characteristics as it last existed (Rule 608.2h). Mirrors
     * the cost-sacrifice path, which captures the same snapshots at cost-payment time.
     */
    val updatedSacrificedPermanents: List<EntitySnapshot> = emptyList(),
    /**
     * LKI snapshots of every permanent this step moved off the battlefield (any move — exile,
     * destroy, bounce, sacrifice). Composite executors merge these into
     * [com.wingedsheep.engine.handlers.EffectContext.departedPermanents] so a later instruction
     * iterating "each permanent exiled this way" reads them as they last existed (CR 608.2h).
     */
    val updatedDepartedPermanents: List<EntitySnapshot> = emptyList(),
    /**
     * Named string lists the step stored. Only an effect program fills it: its scopes and its
     * finish carry out the lists a creature-type choice wrote into the program's frame
     * (`CreatureTypeChoiceContinuationResumer`), the one producer of string lists.
     */
    val updatedStringLists: Map<String, List<String>> = emptyMap(),
    /**
     * Object moves the step authorised that its [events] may not show — a program finishing after a
     * pause reports the moves made before it. Merged with any the caller authorises from [events].
     */
    val updatedPermittedMoves: List<com.wingedsheep.engine.handlers.PermittedObjectMove> = emptyList(),
    /** The mana this step spent on a cost it asked for; see [com.wingedsheep.engine.handlers.PipelineState.manaPaid]. */
    val updatedManaPaid: com.wingedsheep.engine.mechanics.mana.SpentMana? = null,
) {
    /** The rejection's message, or null when the effect was not rejected. */
    val error: String? get() = (outcome as? Outcome.Rejected)?.reason?.message

    /** The question the effect stopped on, or null when it did not pause. */
    val pendingDecision: PendingDecision? get() = (outcome as? Outcome.Paused)?.decision
    val newState: GameState get() = state

    /** The innermost resolving effect owns the move, including after a choice resumes. */
    internal fun withDepartureController(controllerId: EntityId): EffectResult {
        fun GameEvent.unattributed() = this is ZoneChangeEvent && isBattlefieldDeparture && movedByEffectController == null
        if (events.none { it.unattributed() }) return this
        return copy(events = events.map {
            if (it is ZoneChangeEvent && it.unattributed()) it.copy(movedByEffectController = controllerId) else it
        })
    }

    /**
     * What a resolution carries on from once this instruction is over: one that couldn't be carried
     * out ("put a counter on this creature", with that creature gone) does nothing (CR 609.3), and
     * the rest still happens. An effect program skips such a step itself. A resumer that runs an
     * effect on the way back from a player's answer has to say so, because a rejection there refuses
     * the answer and leaves the game stuck on the question. Not for paying a cost, which can fail.
     */
    fun orNothing(): EffectResult = if (outcome is Outcome.Rejected) copy(outcome = Outcome.Done) else this

    fun toExecutionResult() =
        ExecutionResult(state, events, outcome)

    companion object {
        /** Wrap an [ExecutionResult] from a non-effect subsystem (e.g., StackResolver). */
        fun from(result: ExecutionResult) = EffectResult(result.state, result.events, result.outcome)

        fun success(state: GameState): EffectResult =
            EffectResult(state)

        fun success(state: GameState, events: List<GameEvent>): EffectResult =
            EffectResult(state, events)

        /** See [ExecutionResult.error]. */
        fun error(state: GameState, message: String): EffectResult =
            EffectResult(state, outcome = Outcome.Rejected(Rejection.ExecutionFailed(message)))

        /** Propagate an existing suspension without allocating or installing another question. */
        fun propagatePause(state: GameState, events: List<GameEvent> = emptyList()): EffectResult =
            from(ExecutionResult.propagatePause(state, events))
    }
}
