package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ControllerGrantMarker
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ProjectedStaticAbility
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.conditions.Condition

/**
 * The single place a [ControllerGrantMarker]'s "as long as …" gate is evaluated.
 *
 * Player-level grants ("you have shroud", "you can't lose the game") sit outside the Rule 613
 * layer system: `StaticAbilityHandler` stamps a marker component once, as the permanent enters,
 * and readers scan the battlefield for it. A grant written behind a
 * [com.wingedsheep.sdk.scripting.ConditionalStaticAbility] therefore can't be resolved at stamp
 * time — the gate flips later — so the condition rides on the marker and is re-evaluated here
 * against current state on every read.
 *
 * Reading a gated marker with a bare `container.has<M>()` leaves the grant permanently on. Every
 * reader goes through this object (or a mechanic-specific facade over it, like
 * [com.wingedsheep.engine.mechanics.targeting.ControllerHexproof]) so that can't happen.
 */
object ControllerGrants {

    /**
     * Whether a gate held by the permanent [entityId] is satisfied right now. A `null` [condition]
     * is an unconditional grant and is always active.
     *
     * The condition is evaluated with [entityId] as the source and its *projected* controller as
     * "you", so a control-change effect (Layer 2) correctly re-points a "you control …" gate at
     * the permanent's current controller. It reads as [entityId]'s text now does (CR 612.1), so
     * pass the condition as printed.
     */
    fun isActive(state: GameState, entityId: EntityId, condition: Condition?, predicateEvaluator: PredicateEvaluator): Boolean {
        if (condition == null) return true
        val controllerId = state.projectedState.getController(entityId)
            ?: state.getEntity(entityId)?.get<ControllerComponent>()?.playerId
            ?: return false
        return predicateEvaluator.conditions.evaluate(
            state,
            TextChanges.of(state, entityId)?.let(condition::applyTextReplacement) ?: condition,
            EffectContext(sourceId = entityId, controllerId = controllerId),
        )
    }

    /**
     * Whether [marker], carried by [entityId], is granting right now: its gate holds, and the
     * permanent still has its abilities. The marker is stamped once at entry, so a permanent that
     * later loses all abilities (Humility, Turn to Frog on Abyssal Persecutor) must be filtered here
     * — the projected and emblem routes already see the loss.
     */
    fun isGrantingNow(state: GameState, entityId: EntityId, marker: ControllerGrantMarker, predicateEvaluator: PredicateEvaluator): Boolean =
        !state.projectedState.hasNoPrintedAbilities(entityId) &&
            isActive(state, entityId, marker.condition, predicateEvaluator = predicateEvaluator)

    /**
     * Who [entityId] currently grants to — its projected controller, since control change is a
     * Layer 2 floating effect that never writes back to [ControllerComponent]. Reading the base
     * component instead would leave a stolen Sigarda protecting the player it was taken from, and
     * would disagree with [isActive], which resolves "you" the same way when evaluating the gate.
     */
    fun granterController(state: GameState, entityId: EntityId): EntityId? =
        state.projectedState.getController(entityId)
            ?: state.getEntity(entityId)?.get<ControllerComponent>()?.playerId

    /**
     * Whether any permanent on the battlefield currently grants [M] and has a controller
     * satisfying [controllerMatches].
     *
     * [controllerMatches] takes the controller rather than being a plain player id so callers can
     * widen the scope — the CR 810.8a team reach on "can't lose the game", for one, matches any
     * teammate rather than one player.
     */
    inline fun <reified M> anyGranting(
        state: GameState,
        predicateEvaluator: PredicateEvaluator,
        crossinline controllerMatches: (EntityId) -> Boolean
    ): Boolean where M : Component, M : ControllerGrantMarker =
        anyGrantingWhere<M>(state, predicateEvaluator = predicateEvaluator) { _, controllerId -> controllerMatches(controllerId) }

    /**
     * [anyGranting] for markers that carry their own scope (who the grant reaches): [matches] sees
     * the marker beside its controller. "Your opponents can't lose the game" (Abyssal Persecutor)
     * reaches different players than "you can't lose the game" on the same marker type.
     */
    inline fun <reified M> anyGrantingWhere(
        state: GameState,
        predicateEvaluator: PredicateEvaluator,
        crossinline matches: (marker: M, controllerId: EntityId) -> Boolean
    ): Boolean where M : Component, M : ControllerGrantMarker =
        state.abilitySources().any { entityId ->
            val container = state.getEntity(entityId) ?: return@any false
            val marker = container.get<M>() ?: return@any false
            val controllerId = granterController(state, entityId) ?: return@any false
            matches(marker, controllerId) && isGrantingNow(state, entityId, marker, predicateEvaluator = predicateEvaluator)
        }

    /** Whether a battlefield or face-up command-zone source holds an [A] in projected state, granted or printed, that [matches] — see [anyGrantingWhere]. */
    inline fun <reified A : ProjectedStaticAbility> anyHoldingProjectedWhere(
        state: GameState,
        crossinline matches: (ability: A, controllerId: EntityId) -> Boolean
    ): Boolean {
        val projected = state.projectedState
        return state.abilitySources().any { entityId ->
            val held = projected.getStaticAbilities(entityId).filterIsInstance<A>()
            if (held.isEmpty()) return@any false
            val controllerId = granterController(state, entityId) ?: return@any false
            held.any { matches(it, controllerId) }
        }
    }

    /** Whether an emblem holds an active [A] that [matches] — see [anyGrantingWhere]. */
    inline fun <reified A : StaticAbility> anyEmblemGrantingWhere(
        state: GameState,
        predicateEvaluator: PredicateEvaluator,
        crossinline matches: (ability: A, controllerId: EntityId) -> Boolean
    ): Boolean = state.emblemStaticHolders.any { emblemId ->
        val container = state.getEntity(emblemId) ?: return@any false
        val controllerId = container.get<ControllerComponent>()?.playerId ?: return@any false
        val statics = container.get<EmblemStaticAbilityComponent>()?.abilities ?: return@any false
        statics.any { ability ->
            when {
                ability is A -> matches(ability, controllerId)
                ability is ConditionalStaticAbility && ability.ability is A ->
                    matches(ability.ability as A, controllerId) &&
                        isActive(state, emblemId, ability.condition, predicateEvaluator = predicateEvaluator)
                else -> false
            }
        }
    }

    /**
     * Whether a *player* holds an [A] that a resolved effect handed out for a duration
     * ([GameState.grantedStaticAbilities] anchored to a player id) and [matches] it — the third
     * half of a player-level grant read, beside the permanent ([anyGranting] /
     * [anyHoldingProjectedWhere]) and emblem ([anyEmblemGrantingWhere]) routes. Angel's Grace: "You can't
     * lose the game this turn and your opponents can't win the game this turn" is an effect of a
     * resolved spell (CR 611.2), so there is no object to carry it; the caster holds it and is its
     * "you". Read through [com.wingedsheep.engine.mechanics.layers.ProjectedState.liveStaticGrants],
     * so a grant whose duration has ended no longer counts.
     */
    inline fun <reified A : StaticAbility> anyPlayerHoldingWhere(
        state: GameState,
        crossinline matches: (ability: A, holderId: EntityId) -> Boolean
    ): Boolean {
        if (state.grantedStaticAbilities.isEmpty()) return false
        return state.projectedState.liveStaticGrants.any { grant ->
            val ability = grant.ability as? A ?: return@any false
            grant.entityId in state.turnOrder && matches(ability, grant.entityId)
        }
    }

    /** Whether [playerId] controls a permanent currently granting [M]. */
    inline fun <reified M> grantedTo(
        state: GameState,
        playerId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): Boolean where M : Component, M : ControllerGrantMarker =
        anyGranting<M>(state, predicateEvaluator = predicateEvaluator) { it == playerId }

    /**
     * Whether the permanent [entityId] itself carries [M] and its gate holds right now — for the
     * self-scoped markers, where the effect lands on the permanent rather than on its controller
     * ([com.wingedsheep.engine.state.components.battlefield.CantBeTargetedByOpponentAbilitiesComponent]).
     */
    inline fun <reified M> isActiveOn(
        state: GameState,
        entityId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): Boolean where M : Component, M : ControllerGrantMarker {
        val marker = state.getEntity(entityId)?.get<M>() ?: return false
        return isGrantingNow(state, entityId, marker, predicateEvaluator = predicateEvaluator)
    }
}
