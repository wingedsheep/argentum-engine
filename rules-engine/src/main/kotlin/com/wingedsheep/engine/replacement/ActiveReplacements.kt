package com.wingedsheep.engine.replacement

import com.wingedsheep.engine.event.GrantedReplacementEffect
import com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplacementEffect
import kotlinx.serialization.Serializable

/**
 * A replacement effect that is currently in force, together with the player its
 * controller filters ("you" / "an opponent") are measured against and the object it
 * hangs off.
 *
 * @property effect The replacement effect itself
 * @property controllerId The player who controls it — a permanent's *projected* controller
 *   for a printed ability, or the recorded granting player for a durational grant
 * @property sourceId The object it is anchored to. For a grant this is the anchor the
 *   grant was recorded against, which may already have left the battlefield
 * @property granted True when this came from [GameState.grantedReplacementEffects] rather
 *   than a permanent's printed [ReplacementEffectSourceComponent]
 */
@Serializable
data class ActiveReplacement(
    val effect: ReplacementEffect,
    val controllerId: EntityId,
    val sourceId: EntityId,
    val granted: Boolean
) {
    /**
     * True when this is a printed replacement whose source permanent entered the battlefield in
     * the simultaneous entry event [entryGroup] (`ZoneEntryOptions.simultaneousEntryGroup`). A
     * replacement effect must already exist before the event it would modify, so a permanent
     * entering alongside another can't apply its "[filter] enter tapped/untapped" to it (Urabrask
     * the Hidden ruling, 2017-11-17: creatures entering at the same time as it aren't affected).
     * A grant or an emblem is never part of an entry event.
     */
    fun enteredWith(state: GameState, entryGroup: String?): Boolean =
        entryGroup != null && !granted &&
            state.getEntity(sourceId)?.get<BattlefieldEntryTimestampComponent>()?.simultaneousEntryGroup == entryGroup
}

/**
 * Enumerates the replacement effects in force for read sites that resolve a replacement
 * *at the point of use* rather than through [ReplacementEffectProcessor]'s
 * `PendingGameEvent` pipeline — today the token-creation helpers.
 *
 * Three sources, and **all matter**:
 *
 *  1. **Printed** — battlefield permanents carrying a [ReplacementEffectSourceComponent]
 *     (Anointed Procession, Worldwalker Helm). Their controller is read from *projected*
 *     state, because control change is a layer-2 effect: a stolen Doubling Season still
 *     names its original controller in its base `ControllerComponent`.
 *  2. **Granted** — the durational riders in [GameState.grantedReplacementEffects] recorded
 *     by `GrantReplacementEffectExecutor` (Kaya, Geist Hunter's "until end of turn, if one
 *     or more tokens would be created under your control, twice that many … instead").
 *  3. **Emblems** — replacement effects an emblem has itself
 *     ([com.wingedsheep.sdk.scripting.effects.CreatePermanentEmblemEffect.ownedReplacementEffects]),
 *     listed by [GameState.emblemReplacementHolders]; controlled by the player who got the emblem.
 *
 * A grant deliberately survives its anchor leaving the battlefield — the one-shot ability
 * that created it is done, and the resulting continuous effect stands on its own until its
 * [com.wingedsheep.sdk.scripting.Duration] expires in the cleanup step. So grants are read
 * straight off [GameState], never re-derived from the anchor entity.
 *
 * This is deliberately *not* a match: callers still apply their own event-pattern and
 * filter tests. It only guarantees that a read site which forgets to look at grants can't
 * silently make `Effects.GrantReplacementEffect` a no-op.
 */
object ActiveReplacements {

    /**
     * Every printed-on-the-battlefield, emblem-held and granted replacement effect currently in
     * force — or, with [accept], only those it admits. The filter runs before a printed source's
     * projected controller is read, so a read site interested in one kind (the enter-tapped
     * kernel) never forces a layer projection over sources that hold none of it — a granted
     * kind is looked up in projection only while some permanent grants one
     * ([GameState.hasReplacementEffectGrants]).
     */
    fun all(state: GameState, accept: (ReplacementEffect) -> Boolean = { true }): List<ActiveReplacement> {
        val results = mutableListOf<ActiveReplacement>()

        for (entityId in state.abilitySources()) {
            val container = state.getEntity(entityId) ?: continue
            // Filter on the base component first: reading the active source projects the state. A
            // permanent with no printed match may still hold a granted one (GrantReplacementEffect).
            if (container.get<ReplacementEffectSourceComponent>()?.replacementEffects?.none(accept) != false &&
                (!state.hasReplacementEffectGrants || state.projectedState.getGrantedReplacementEffects(entityId).none(accept))
            ) continue
            val replacementSource = state.activeReplacementSource(entityId) ?: continue
            val controllerId = state.projectedState.getController(entityId)
                ?: container.get<ControllerComponent>()?.playerId
                ?: continue
            for (effect in replacementSource.replacementEffects) {
                if (!accept(effect)) continue
                results.add(
                    ActiveReplacement(
                        effect = effect,
                        controllerId = controllerId,
                        sourceId = entityId,
                        granted = false
                    )
                )
            }
        }

        // Emblems (CR 114) aren't in any zone scan; their controller is the player who got them
        // and never changes.
        for (emblemId in state.emblemReplacementHolders) {
            val container = state.getEntity(emblemId) ?: continue
            val replacementSource = state.activeReplacementSource(emblemId) ?: continue
            val controllerId = container.get<ControllerComponent>()?.playerId ?: continue
            for (effect in replacementSource.replacementEffects) {
                if (!accept(effect)) continue
                results.add(
                    ActiveReplacement(
                        effect = effect,
                        controllerId = controllerId,
                        sourceId = emblemId,
                        granted = false
                    )
                )
            }
        }

        for (grant in state.grantedReplacementEffects) {
            if (!accept(grant.replacement)) continue
            results.add(
                ActiveReplacement(
                    effect = grant.replacement,
                    controllerId = grant.controllerId,
                    sourceId = grant.entityId,
                    granted = true
                )
            )
        }

        return results
    }

    /**
     * Drop every one-shot ([com.wingedsheep.sdk.scripting.Duration.NextUse]) grant that has
     * modified an event. Called at event boundaries — after each effect instruction finishes and
     * when an action settles — so a grant spent by the first of several objects entering
     * simultaneously still applies to the rest of them, and never to a later event. The boundary
     * is any completed instruction, nested ones included: an executor that enters several objects
     * simultaneously must do so within one instruction (as the token and mass-return executors do),
     * not through per-object nested instructions. The exception is a loop whose tokens are one creation
     * event ([TokenEntryGroups]): nothing is purged until that event is over. The enters-with read path spends
     * grants this way, and the damage chain settles its own ([purgeSpentOnDamage]); a NextUse grant of
     * another replacement kind is never spent and lasts the turn. Returns the same instance when nothing
     * is spent (the common case: this runs on every instruction).
     */
    fun purgeSpent(state: GameState): GameState {
        if (state.grantedReplacementEffects.none { it.spent } || TokenEntryGroups.anyOpen(state)) return state
        return state.copy(grantedReplacementEffects = state.grantedReplacementEffects.filterNot { it.spent })
    }

    /** [state] with the one-shot grant at [index] marked as having modified the current event. */
    fun spend(state: GameState, index: Int): GameState = state.copy(
        grantedReplacementEffects = state.grantedReplacementEffects.mapIndexed { i, grant ->
            if (i == index) grant.copy(spent = true) else grant
        }
    )

    /**
     * Drop the one-shot grants a damage event used up, once every replacement of that event is settled:
     * later damage in the same instruction or step is another event, which they must not see.
     */
    fun purgeSpentOnDamage(state: GameState): GameState {
        fun GrantedReplacementEffect.done() = spent && replacement.appliesTo is EventPattern.DamageEvent
        if (state.grantedReplacementEffects.none { it.done() }) return state
        return state.copy(grantedReplacementEffects = state.grantedReplacementEffects.filterNot { it.done() })
    }
}
