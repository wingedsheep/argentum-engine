package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.EntersWithChoiceOnBattlefieldContinuation
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EntryRiderReplacements
import com.wingedsheep.engine.registry.CardRegistry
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
     * The game as it stood before the token-creation event [context] belongs to: [state] without the
     * permanents that already entered in it. A "for each …" loop places its tokens one iteration at
     * a time, but they are all created at once, so a replacement effect that arrived with one of
     * them wasn't there before the event and can't modify the rest of it (CR 614.4) — nor can its
     * static abilities, or its mere presence, change what the others are or how they enter
     * (CR 614.12). Every read that decides how many tokens are created, for whom, as what and how
     * they enter asks this board. [state] itself while nothing has entered yet.
     */
    fun boardBefore(state: GameState, context: EffectContext): GameState = boardBefore(state, group(context))

    fun boardBefore(state: GameState, group: String?): GameState {
        if (group == null) return state
        val entered = state.getBattlefield().filterTo(HashSet()) {
            state.getEntity(it)?.get<BattlefieldEntryTimestampComponent>()?.simultaneousEntryGroup == group
        }
        if (entered.isEmpty()) return state
        return state.copy(zones = state.zones.mapValues { (zone, ids) ->
            if (zone.zoneType == Zone.BATTLEFIELD) ids.filterNot { it in entered } else ids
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
        var state = result.state.copy(continuationStack = frames)
        for (tokenId in created + choosing) {
            state = state.updateEntity(tokenId) { container ->
                val entry = container.get<BattlefieldEntryTimestampComponent>()
                if (entry == null) container else container.with(entry.copy(simultaneousEntryGroup = group))
            }
        }
        return result.copy(state = state, events = result.events.map {
            if (it is ZoneChangeEvent && it.toZone == Zone.BATTLEFIELD) it.copy(simultaneousEntryGroup = group)
            else it
        })
    }
}
