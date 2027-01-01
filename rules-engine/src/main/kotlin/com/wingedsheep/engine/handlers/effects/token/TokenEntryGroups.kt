package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.AdditionalTokensContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.EntersWithChoiceOnBattlefieldContinuation
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EntryRiderReplacements
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreateAuraTokenEffect
import com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect
import com.wingedsheep.sdk.scripting.effects.CreateRandomCreatureTokenWithManaValueEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenBatchEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfChosenPermanentEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfEquippedCreatureEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfSourceEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.InvestigateEffect

/** Durable instruction scope; carried by the existing pipeline context across entry questions. */
internal object TokenEntryGroups {
    private const val KEY = "__simultaneousTokenEntryGroup"
    fun group(context: EffectContext): String? = context.pipeline.chosenValues[KEY]
    fun withGroup(context: EffectContext, group: String): EffectContext = context.copy(
        pipeline = context.pipeline.copy(chosenValues = context.pipeline.chosenValues + (KEY to group)))

    /**
     * The game as it stood before the token-creation event [context] belongs to. A "for each …" loop
     * places its tokens one iteration at a time, but they are all created at once, so a replacement
     * effect that arrived with one of them wasn't there before the event and can't modify the rest of
     * it, while one that left during it (devoured by the first token) still does (CR 614.4). Likewise
     * for static abilities, and for the mere presence of a permanent, where they say what the others
     * are or how they enter (CR 614.12). Every read that decides how many tokens are created, for
     * whom, as what and how they enter asks this board ([BoardBeforeTokens]). [state] itself while
     * nothing has entered or left.
     *
     * What a player may choose or pay as a token enters isn't read here, but from [choosable].
     */
    fun boardBefore(state: GameState, context: EffectContext): GameState = boardBefore(state, group(context))

    fun boardBefore(state: GameState, group: String?): GameState =
        openEvent(state, group)?.before?.over(state) ?: withoutEntrants(state, group)

    /**
     * The permanents a token of the event may still use as it enters: devour or sacrifice, enchant,
     * copy, choose. That is what stands there now, without the tokens made alongside it: they enter
     * at the same time (CR 303.4f, 614.12a, 614.13a), and one already devoured is gone.
     */
    fun choosable(state: GameState, context: EffectContext): GameState = withoutEntrants(state, group(context))

    /** [state] without the permanents that entered in the event [group], but with [except] if it is one. */
    fun withoutEntrants(state: GameState, group: String?, except: EntityId? = null): GameState {
        if (group == null) return state
        val before = openEvent(state, group)?.before?.containers?.keys
        val entered = state.getBattlefield().filterTo(HashSet()) {
            it != except && if (before != null) it !in before
                else state.getEntity(it)?.get<BattlefieldEntryTimestampComponent>()?.simultaneousEntryGroup == group
        }
        if (entered.isEmpty()) return state
        return state.copy(zones = state.zones.mapValues { (zone, ids) ->
            if (zone.zoneType == Zone.BATTLEFIELD) ids.filterNot { it in entered } else ids
        })
    }

    /** The frame of the event [group], while it is being carried out. */
    private fun openEvent(state: GameState, group: String?): AdditionalTokensContinuation? =
        if (group == null) null else openEvents(state).lastOrNull { it.group == group }

    private fun openEvents(state: GameState): List<AdditionalTokensContinuation> =
        state.continuationStack.filterIsInstance<AdditionalTokensContinuation>()

    /** Whether some token-creation event has begun and not ended: more tokens may enter in it. */
    fun anyOpen(state: GameState): Boolean = state.continuationStack.any { it is AdditionalTokensContinuation }

    /** Whether [event] is the entry of a token whose creation event is still open in [state]. */
    fun isOpenEntry(state: GameState, event: GameEvent): Boolean =
        event is ZoneChangeEvent && event.toZone == Zone.BATTLEFIELD && openEvent(state, event.simultaneousEntryGroup) != null

    /**
     * The settle boundary's half of an event that stopped for a question: the entries that already
     * happened are taken out of [events] and held on the event, which emits them when it is over.
     */
    fun holdEntries(state: GameState, events: List<GameEvent>): Pair<GameState, List<GameEvent>> {
        val (held, rest) = events.partition { isOpenEntry(state, it) }
        if (held.isEmpty()) return state to events
        return state.copy(continuationStack = state.continuationStack.map { frame ->
            if (frame !is AdditionalTokensContinuation) frame
            else frame.copy(heldEntries = frame.heldEntries + held.filter { (it as ZoneChangeEvent).simultaneousEntryGroup == frame.group })
        }) to rest
    }

    /**
     * Record on the open event [group] that [tokens], which entered in it, still have a choice to make
     * as they enter: [TokenCreationEvent] asks it once every token of the event is there.
     */
    fun oweChoices(state: GameState, group: String?, tokens: List<EntityId>): GameState {
        if (group == null || tokens.isEmpty()) return state
        return inGroup(state, tokens, group).copy(continuationStack = state.continuationStack.map { frame ->
            if (frame is AdditionalTokensContinuation && frame.group == group) frame.copy(choosing = frame.choosing + tokens) else frame
        })
    }

    /** Change permanent [id] both where it is and on the board before the event, if it has left since. */
    fun updateBefore(
        state: GameState, context: EffectContext, id: EntityId, update: (ComponentContainer) -> ComponentContainer,
    ): GameState {
        val live = if (id in state.getBattlefield()) state.updateEntity(id, update) else state
        return live.copy(continuationStack = live.continuationStack.map { frame ->
            val before = (frame as? AdditionalTokensContinuation)?.takeIf { it.group == group(context) }?.before
            val container = before?.containers?.get(id)
            if (container == null) frame
            else frame.copy(before = before.copy(containers = before.containers + (id to update(container))))
        })
    }

    /**
     * Whether [effect] is one token-creation instruction — the effect types [TokenExecutors]
     * scopes to a single entry group. A "for each …" loop over such a body is still one
     * instruction, so it shares one group across its iterations.
     */
    fun createsTokens(effect: Effect): Boolean = effect::class in TOKEN_EFFECT_TYPES

    private val TOKEN_EFFECT_TYPES = setOf(
        CreateTokenBatchEffect::class, CreateTokenEffect::class, CreatePredefinedTokenEffect::class,
        InvestigateEffect::class, CreateAuraTokenEffect::class, CreateTokenCopyOfSourceEffect::class,
        CreateTokenCopyOfEquippedCreatureEffect::class, CreateTokenCopyOfChosenPermanentEffect::class,
        CreateTokenCopyOfTargetEffect::class, CreateRandomCreatureTokenWithManaValueEffect::class,
    )

    /**
     * Finish the battlefield entries of one token-creation instruction, however far it got: every
     * token it created entered in the same event, so they all carry [group], and each one's own
     * "as this enters, …" ([com.wingedsheep.sdk.scripting.OnEnterRun]) is queued
     * ([EntryRiderReplacements.queueOnEnterRun]) — a token copy has the copied card's (CR 707.2,
     * 707.5). Every exit of the token path calls this: the executors, and the resumers that create
     * the rest of an interrupted batch.
     *
     * A token still waiting on its own "as this enters, choose …" has no entry event yet; its
     * resumer queues the clause, once the choice is made. A heterogeneous batch passes its
     * sub-instructions' finished entries through here again: those already carry a group.
     */
    fun finishEntries(
        result: EffectResult,
        group: String?,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): EffectResult {
        val created = result.events.mapNotNull { event ->
            (event as? ZoneChangeEvent)?.takeIf {
                it.toZone == Zone.BATTLEFIELD && it.fromZone == null && it.simultaneousEntryGroup == null &&
                    result.state.getEntity(it.entityId)?.has<TokenComponent>() == true
            }?.entityId
        }
        val grouped = if (group == null) result else inGroup(result, created, group)
        var state = grouped.state
        for (tokenId in created) {
            state = EntryRiderReplacements.queueOnEnterRun(state, tokenId, cardRegistry, predicateEvaluator)
        }
        return grouped.copy(state = state)
    }

    private fun inGroup(result: EffectResult, created: List<EntityId>, group: String): EffectResult {
        val choosing = mutableListOf<EntityId>()
        val frames = result.state.continuationStack.map { frame ->
            val suspension = frame as? Suspension
            val answer = suspension?.answer as? EntersWithChoiceOnBattlefieldContinuation
            if (answer == null || answer.simultaneousEntryGroup != null ||
                suspension.question.id != result.pendingDecision?.id) frame
            else {
                choosing += answer.entityId
                suspension.copy(answer = answer.copy(simultaneousEntryGroup = group))
            }
        }
        val state = inGroup(result.state.copy(continuationStack = frames), created + choosing, group)
        return result.copy(state = state, events = result.events.map {
            if (it is ZoneChangeEvent && it.toZone == Zone.BATTLEFIELD) it.copy(simultaneousEntryGroup = group)
            else it
        })
    }

    /** Mark [tokens] as entered in the event [group]. */
    private fun inGroup(state: GameState, tokens: List<EntityId>, group: String): GameState =
        tokens.fold(state) { acc, tokenId ->
            acc.updateEntity(tokenId) { container ->
                val entry = container.get<BattlefieldEntryTimestampComponent>()
                if (entry == null) container else container.with(entry.copy(simultaneousEntryGroup = group))
            }
        }
}
