package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.AdditionalTokensContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineOutputs
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.continuations.exposeOutputsToNextFrame
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.handlers.pipelineOutputs
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.ActiveReplacements
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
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
        val (top, closed) = created.state.popContinuation()
        if (created.error != null) return created.copy(state = closed)
        val frame = top as AdditionalTokensContinuation
        val done = created.copy(state = closed, updatedCollections = thoseTokens(closed, frame) + created.updatedCollections)
        val added = finish(closed, frame, done.pipelineOutputs)
        val events = entriesLast(done.events, group) + added.events
        return if (added.outcome is Outcome.Paused) added.copy(events = events) else done.copy(state = added.state, events = events)
    }

    /**
     * Finish the event [frame] belongs to: add its additional tokens, then ask each token what it has
     * to choose as it enters. The additional tokens enter with the tokens created (same entry group),
     * but aren't "those tokens": the result publishes no collection. [state] no longer has the frame on
     * its continuation stack. [outputs] is what the creation stored for the steps after it, which a
     * question hands to the frame beneath.
     */
    private fun finish(
        state: GameState,
        frame: AdditionalTokensContinuation,
        outputs: PipelineOutputs = PipelineOutputs(),
    ): EffectResult {
        val (added, choosing) = withAdditionalTokens(state, frame)
        return askEntryChoices(added, frame.copy(riders = emptyList(), heldEntries = emptyList(), published = true), frame.choosing + choosing, outputs)
    }

    /** The additional tokens of the event, and those of them that have a choice to make as they enter. */
    private fun withAdditionalTokens(state: GameState, frame: AdditionalTokensContinuation): Pair<EffectResult, List<EntityId>> {
        if (frame.riders.isEmpty()) return EffectResult.success(state) to emptyList()
        val board = boardBefore(state, frame)
        val choosing = mutableListOf<EntityId>()
        var current = state
        val events = mutableListOf<GameEvent>()
        // The player who creates a token owns it (CR 111.2), also one that went elsewhere instead.
        for ((playerId, tokens) in createdIn(state, frame).groupBy { state.getEntity(it)?.get<CardComponent>()?.ownerId }) {
            if (playerId == null) continue
            val added = TokenCreationReplacementHelper.applyAdditionalTokenReplacements(
                current, playerId, tokens, frame.tapped, frame.riders, cardRegistry, staticAbilityHandler,
                predicateEvaluator, board, frame.group,
            )
            current = added.state
            events += added.events
            choosing += added.choosing
        }
        return finishEntries(current, events, frame) to choosing
    }

    /**
     * Ask the tokens in [choosing], which entered with the others, what each has to choose as it
     * enters (CR 614.12), one question at a time. [frame] waits beneath the question with the tokens
     * still to ask, so the event isn't over, and no entry seen, until the last one has answered.
     */
    private fun askEntryChoices(
        entered: EffectResult, frame: AdditionalTokensContinuation, choosing: List<EntityId>, outputs: PipelineOutputs,
    ): EffectResult {
        var state = entered.state
        val events = entered.events.toMutableList()
        for ((index, tokenId) in choosing.withIndex()) {
            // Its controller left the game while another token's choice was being made.
            if (tokenId !in state.getBattlefield()) continue
            val token = state.getEntity(tokenId) ?: continue
            val plan = TokenEntryReplacements.firstEntersWithChoice(
                state, tokenId, boardBefore(state, frame), cardRegistry, predicateEvaluator)
            val asked = plan?.let {
                PermanentEntryReplacements.pauseForEntersWithChoice(
                    state = exposeOutputsToNextFrame(state, outputs)
                        .pushContinuation(frame.copy(choosing = choosing.drop(index + 1))),
                    entityId = tokenId,
                    controllerId = token.get<ControllerComponent>()!!.playerId,
                    cardComponent = token.get<CardComponent>()!!,
                    choice = it.choice,
                    fromZone = null,
                    syntheticRiot = it.syntheticRiot,
                    syntheticRiotRemaining = it.syntheticRiotRemaining,
                    simultaneousEntryGroup = frame.group,
                )
            }
            if (asked != null) return EffectResult.from(asked).let { it.copy(events = events + it.events) }
            // There is nothing to choose from: it simply enters.
            val finished = finishEntries(state, listOf(TokenEntryReplacements.entryEvent(state, tokenId)), frame)
            state = finished.state
            events += finished.events
        }
        return entered.copy(state = state, events = events)
    }

    private fun boardBefore(state: GameState, frame: AdditionalTokensContinuation): GameState =
        frame.before?.over(state) ?: TokenEntryGroups.withoutEntrants(state, frame.group)

    private fun finishEntries(state: GameState, events: List<GameEvent>, frame: AdditionalTokensContinuation): EffectResult =
        TokenEntryGroups.finishEntries(EffectResult.success(state, events), frame.group, cardRegistry, predicateEvaluator)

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
     * "Those tokens", for the steps after the event ("that token gains haste"): the ones it created,
     * before any additional token joins them. One that went elsewhere instead isn't among them.
     */
    private fun thoseTokens(state: GameState, frame: AdditionalTokensContinuation): Map<String, List<EntityId>> =
        mapOf(CREATED_TOKENS to createdIn(state, frame).filter { it in state.getBattlefield() })

    /**
     * End the event [frame] kept open while it asked questions: [events] are those since the last
     * answer. The entries held meanwhile are emitted with the rest, and the additional tokens follow.
     */
    fun resume(state: GameState, frame: AdditionalTokensContinuation, events: List<GameEvent>): EffectResult {
        val outputs = if (frame.published) PipelineOutputs() else PipelineOutputs(collections = thoseTokens(state, frame))
        val added = finish(state, frame, outputs)
        // A question of its own already handed them on.
        val handedOn = if (added.outcome is Outcome.Paused) added.state else exposeOutputsToNextFrame(added.state, outputs)
        return added.copy(
            state = ActiveReplacements.purgeSpent(handedOn),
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
