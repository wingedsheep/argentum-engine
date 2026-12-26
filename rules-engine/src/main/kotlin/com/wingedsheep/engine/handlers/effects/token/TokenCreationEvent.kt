package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.AdditionalTokensContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.ActiveReplacements
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenBatchEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.Effect

/**
 * One token-creation event, from the board before it to its "those tokens plus …" replacements
 * ([com.wingedsheep.sdk.scripting.CreateAdditionalToken]) — whatever creates the tokens: any one of
 * the token executors, or a whole "for each …" loop over one ([TokenEntryGroups.createsTokens]).
 *
 * Whoever opens the event allocates its entry group, and everything that runs with that group in its
 * context is part of the event. So the additional tokens are added in this one place, once per
 * event and player who created tokens in it (CR 614.5), never by the executor that made the tokens.
 */
internal class TokenCreationEvent(
    private val cardRegistry: CardRegistry,
    private val staticAbilityHandler: StaticAbilityHandler?,
    private val predicateEvaluator: PredicateEvaluator,
) {
    /**
     * Run [create], the resolution of [instruction]. Inside an event already open that is all; else
     * it opens one, and finishes it — now, or once the questions [create] paused for are answered.
     */
    fun run(
        state: GameState,
        instruction: Effect,
        context: EffectContext,
        create: (GameState, EffectContext) -> EffectResult,
    ): EffectResult {
        if (TokenEntryGroups.group(context) != null) return create(state, context)
        val (group, opened) = state.newRoutingId()
        val scoped = TokenEntryGroups.withGroup(context, group)
        val riders = TokenCreationReplacementHelper.additionalTokenRiders(state, predicateEvaluator)
        val finish = AdditionalTokensContinuation(
            group, state.nextEntityId, riders, definedTapped(instruction), BoardBeforeTokens.of(state))
        val created = create(opened.pushContinuation(finish), scoped)
        if (created.outcome is Outcome.Paused) return created
        val done = created.copy(state = created.state.popContinuation().second)
        if (created.error != null) return done
        val added = finish(done.state, finish)
        return done.copy(state = added.state, events = entriesLast(done.events, group) + added.events)
    }

    /**
     * Add the additional tokens of the event [frame] belongs to. They enter with the tokens created
     * (same entry group), but aren't "those tokens": the result publishes no collection.
     * [state] no longer has the frame on its continuation stack.
     */
    fun finish(
        state: GameState,
        frame: AdditionalTokensContinuation,
    ): EffectResult {
        if (frame.riders.isEmpty()) return EffectResult.success(state)
        val board = frame.before?.over(state) ?: TokenEntryGroups.withoutEntrants(state, frame.group)
        var current = state
        val events = mutableListOf<GameEvent>()
        // The player who creates a token owns it (CR 111.2), also one that went elsewhere instead.
        for ((playerId, tokens) in createdIn(state, frame).groupBy { state.getEntity(it)?.get<CardComponent>()?.ownerId }) {
            if (playerId == null) continue
            val (after, added) = TokenCreationReplacementHelper.applyAdditionalTokenReplacements(
                current, playerId, tokens, frame.tapped, frame.riders, cardRegistry, staticAbilityHandler,
                predicateEvaluator, board,
            )
            current = after
            events += added
        }
        return TokenEntryGroups.finishEntries(EffectResult.success(current, events), frame.group, cardRegistry, predicateEvaluator)
    }

    /**
     * The tokens created in the event, oldest first: those on the battlefield carry its entry group.
     * One that a battlefield-entry replacement sent elsewhere was still created.
     */
    private fun createdIn(state: GameState, frame: AdditionalTokensContinuation): List<EntityId> =
        (frame.firstEntity until state.nextEntityId).map { EntityId("e$it") }.filter { id ->
            val token = state.getEntity(id)
            token?.has<TokenComponent>() == true && (id !in state.getBattlefield() ||
                token.get<BattlefieldEntryTimestampComponent>()?.simultaneousEntryGroup == frame.group)
        }

    /**
     * End the event [frame] kept open while it asked questions: [events] are those since the last
     * answer. The entries held meanwhile are emitted with the rest, and the additional tokens follow.
     */
    fun resume(state: GameState, frame: AdditionalTokensContinuation, events: List<GameEvent>): EffectResult {
        val added = finish(state, frame)
        return added.copy(
            state = ActiveReplacements.purgeSpent(added.state),
            events = entriesLast(frame.heldEntries + events, frame.group) + added.events,
        )
    }

    /**
     * [events] with the entries of event [group] after everything else that happened in it: what a
     * token devoured, or a price that was paid, was gone before any of the tokens was there.
     */
    private fun entriesLast(events: List<GameEvent>, group: String): List<GameEvent> {
        val (entries, others) = events.partition {
            it is ZoneChangeEvent && it.toZone == Zone.BATTLEFIELD && it.simultaneousEntryGroup == group
        }
        return if (entries.size < 2) events else others + entries
    }

    /** Whether [instruction] creates its tokens tapped, for additional tokens that follow it in that. */
    private fun definedTapped(instruction: Effect): Boolean = when (instruction) {
        is CreateTokenEffect -> instruction.tapped
        is CreatePredefinedTokenEffect -> instruction.tapped
        is CreateTokenCopyOfTargetEffect -> instruction.tapped
        is CreateTokenBatchEffect -> instruction.groups.isNotEmpty() && instruction.groups.all(::definedTapped)
        else -> false
    }
}
