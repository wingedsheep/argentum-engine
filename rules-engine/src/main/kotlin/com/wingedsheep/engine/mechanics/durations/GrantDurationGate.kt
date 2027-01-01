package com.wingedsheep.engine.mechanics.durations

import com.wingedsheep.engine.core.untapCount
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.EncodedOnComponent
import com.wingedsheep.engine.event.GrantedActivatedAbility
import com.wingedsheep.engine.event.GrantedTriggeredAbility
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration

/**
 * The "for as long as …" gates ([Duration] CR 611.2b) as they apply to a **grant** — an ability
 * handed to a permanent and parked in one of the `granted*Abilities` stores, which has no
 * floating-effect representation for [com.wingedsheep.engine.mechanics.layers.StateProjector] to
 * gate per projection frame.
 *
 * A grant needs the same two halves a continuous effect gets:
 *
 *  - a **per-read gate** — the reader (trigger lookup, legal-action enumeration) must not see a
 *    grant whose condition is false *right now*, even if no state-based action has run since the
 *    condition failed. Removing a mannequin counter mid-resolution has to strip the drawback
 *    before the next spell can target the creature, exactly as `StateProjector` drops a floating
 *    effect the moment its counter leaves;
 *  - a **one-way latch** — [com.wingedsheep.engine.mechanics.sba.permanent.EndedDurationExpiryCheck]
 *    physically removes the grant once its condition has failed, so re-adding the counter (or
 *    re-tapping the permanent) cannot resurrect it.
 *
 * Both halves ask this object the same question, which is the point: a gate that disagreed with
 * its own latch would let a grant flicker back on for one read.
 *
 * Every duration this doesn't know about — `EndOfTurn`, `Permanent`, the turn-keyed windows —
 * answers `true`, so callers can apply [holds] unconditionally.
 */
object GrantDurationGate {

    /**
     * Whether the grant's "for as long as …" condition still holds, where [controllerId] is the "you"
     * of its [duration]: the player whose effect made the grant. [projected] is the projection to read
     * who controls what from, for a caller that already has one.
     */
    fun holds(
        state: GameState,
        entityId: EntityId,
        sourceId: EntityId?,
        duration: Duration,
        controllerId: EntityId?,
        projected: ProjectedState? = null,
    ): Boolean = holdsApartFromControl(state, entityId, sourceId, duration) &&
        controlHolds(state, entityId, sourceId, duration, controllerId) {
            (projected ?: state.projectedState).getController(it)
        }

    /**
     * The half of [holds] that reads no projection, for the projector itself, which has to ask before
     * it knows who controls what. It settles the rest with [controlHolds] or a [controlGate].
     */
    fun holdsApartFromControl(
        state: GameState,
        entityId: EntityId,
        sourceId: EntityId?,
        duration: Duration,
    ): Boolean = sourceGateHolds(state, duration, sourceId, entityId) &&
        !affectedGateFails(state, entityId, duration)

    /**
     * The half of [holds] about who controls the source or the object: a steal of either ends the
     * grant (CR 611.2b). A grant with no recorded [controllerId] has no "you" and fails closed rather
     * than lasting forever. True for every duration that doesn't ask.
     */
    fun controlHolds(
        state: GameState,
        entityId: EntityId,
        sourceId: EntityId?,
        duration: Duration,
        controllerId: EntityId?,
        controllerOf: (EntityId) -> EntityId?,
    ): Boolean {
        val watched = controlGate(state, entityId, sourceId, duration) ?: return true
        return controllerId != null && controllerOf(watched) == controllerId
    }

    /**
     * The permanent whose controller [duration] watches, or null when it watches none. An object that
     * isn't on the battlefield has no controller to lose ("for as long as you control it").
     */
    fun controlGate(state: GameState, entityId: EntityId, sourceId: EntityId?, duration: Duration): EntityId? =
        when (duration) {
            is Duration.WhileYouControlSource, is Duration.WhileYouControlSourceAndSourceTapped -> sourceId
            Duration.WhileControlledByController -> entityId.takeIf { it in state.getBattlefield() }
            else -> null
        }

    /**
     * Whether a granted triggered ability is live right now: its duration gate [holds], and no
     * "loses all abilities" effect has stripped it ([survivesAbilityLoss]). Unlike the duration, the
     * second half is not latched: the ability comes back when the removal ends, as an ability-adding
     * effect does once a later removal stops applying. A grant without a timestamp is the object's own
     * ability (a token's, a copy exception), so it is gone while the object is face down (CR 708.2).
     * [projected] is for a caller the projector itself asks, as [holds] has it.
     */
    fun triggeredGrantLive(
        state: GameState,
        grant: GrantedTriggeredAbility,
        strippedAt: Long? = state.projectedState.abilitiesStrippedAt(grant.entityId),
        projected: ProjectedState? = null,
    ): Boolean =
        holds(state, grant.entityId, grant.sourceId, grant.duration, grant.controllerId, projected) &&
            survivesAbilityLoss(grant.timestamp, strippedAt) &&
            !(grant.timestamp == null && (projected ?: state.projectedState).isFaceDown(grant.entityId))

    /**
     * Whether an ability gained at layer-6 timestamp [gainedAt] outlives the object's latest "loses
     * all abilities" effect at [strippedAt] (null: it has its abilities) — only one gained no
     * earlier does (CR 613.7). A null [gainedAt] is an ability of the object itself, always lost.
     */
    fun survivesAbilityLoss(gainedAt: Long?, strippedAt: Long?): Boolean =
        strippedAt == null || (gainedAt != null && gainedAt >= strippedAt)

    /** [triggeredGrantLive] for an activated ability; one that is a mana ability outlives Blood Sun. */
    fun activatedGrantLive(
        state: GameState,
        grant: GrantedActivatedAbility,
        projected: ProjectedState = state.projectedState,
    ): Boolean = holds(state, grant.entityId, grant.sourceId, grant.duration, grant.controllerId, projected) &&
        !activatedGrantLost(projected, grant)

    /** The ability-removal half of [activatedGrantLive], for a reader that leaves durations to the latch. */
    fun activatedGrantLost(projected: ProjectedState, grant: GrantedActivatedAbility): Boolean =
        projected.abilityGrantLost(grant.entityId, grant.timestamp, grant.ability.isManaAbility) ||
            (grant.restrictedActivatorId != null && projected.getController(grant.entityId) != grant.restrictedActivatorId)

    /**
     * Whether a *source-keyed* "for as long as …" gate still holds for the grant/effect made by
     * [sourceId] on [affectedId]. Returns `true` for every other duration, so callers can apply it
     * unconditionally.
     *
     * Depends only on the source's zone, tapped state, and attachment — no projection — which is
     * what lets the granted-ability path (which has no
     * [com.wingedsheep.engine.mechanics.layers.ProjectedState] at hand) share it with the
     * floating-effect path. A missing [sourceId] means there is no source on the battlefield, so
     * the gate is closed.
     */
    fun sourceGateHolds(
        state: GameState,
        duration: Duration,
        sourceId: EntityId?,
        affectedId: EntityId
    ): Boolean = when (duration) {
        // "for as long as this permanent remains on the battlefield" (Kitesail Larcenist), or "for as
        // long as you control it", whose other half is [controlHolds].
        is Duration.WhileSourceOnBattlefield, is Duration.WhileYouControlSource ->
            sourceId != null && state.getBattlefield().contains(sourceId)

        // "for as long as this creature remains tapped" (Old Man of the Sea).
        is Duration.WhileSourceTapped, is Duration.WhileYouControlSourceAndSourceTapped -> sourceTapped(state, sourceId)

        // "for as long as [the source Aura/Equipment] remains attached to it" — the source leaving
        // the battlefield, becoming unattached, or moving to a different host all end it.
        Duration.WhileSourceAttachedToAffected ->
            sourceId != null && state.getBattlefield().contains(sourceId) &&
                state.getEntity(sourceId)?.get<AttachedToComponent>()?.targetId == affectedId

        // The mirror: "until it becomes unattached from that creature" (reconfigure, CR 702.151b) —
        // the affected attachment must still be attached to the source host, which must still be
        // on the battlefield.
        Duration.WhileAffectedAttachedToSource ->
            sourceId != null && state.getBattlefield().contains(sourceId) &&
                state.getEntity(affectedId)?.get<AttachedToComponent>()?.targetId == sourceId

        // Cipher (CR 702.99c): the source card is still the same object in exile, still encoded on
        // the affected creature, which is still on the battlefield. (Its grants are dropped when it
        // re-enters as a new object; until then this keeps a departed creature's grant inert.)
        Duration.WhileSourceEncodedOnAffected -> sourceId != null &&
            state.getBattlefield().contains(affectedId) &&
            state.logicalZone(sourceId)?.zoneType == Zone.EXILE &&
            state.getEntity(sourceId)?.get<EncodedOnComponent>()?.let {
                it.creatureId == affectedId && state.isCurrentObject(it.cardObject)
            } == true

        else -> true
    }

    /**
     * True when [duration] is an affected-object-keyed "for as long as …" duration whose
     * condition no longer holds for [entityId]. False for every other duration.
     */
    fun affectedGateFails(
        state: GameState,
        entityId: EntityId,
        duration: Duration
    ): Boolean = when (duration) {
        is Duration.WhileAffectedHasCounter -> {
            if (!state.getBattlefield().contains(entityId)) true
            else {
                (state.getEntity(entityId)?.get<CountersComponent>()?.getCount(duration.counterType) ?: 0) <= 0
            }
        }

        Duration.WhileAffectedTapped ->
            !state.getBattlefield().contains(entityId) ||
                state.getEntity(entityId)?.has<TappedComponent>() != true

        Duration.WhileAffectedEnchanted ->
            !state.getBattlefield().contains(entityId) || !isEnchanted(state, entityId)

        else -> false
    }

    /**
     * "Enchanted" (CR 303.4): at least one Aura is attached to [entityId]. Reads base data,
     * so it is safe mid-projection: whatever stays attached without being an Equipment or a
     * Fortification is an Aura (CR 704.5p), a creature that became one (the Licids) included.
     */
    fun isEnchanted(state: GameState, entityId: EntityId): Boolean {
        val attached = state.getEntity(entityId)?.get<AttachmentsComponent>()?.attachedIds ?: return false
        return attached.any { id ->
            state.getEntity(id)?.get<CardComponent>()?.typeLine?.let { it.isAura || !(it.isEquipment || it.isFortification) } == true
        }
    }

    /**
     * "For as long as <source> remains tapped": the source is on the battlefield and tapped, and —
     * when [untapCountAtActivation] is known — has not untapped since the ability that created the
     * effect was activated. A source that untaps and is tapped again before that ability resolves
     * has already ended the duration, so the effect does nothing (CR 611.2b; Entrancing Lyre ruling).
     */
    fun sourceTapped(state: GameState, sourceId: EntityId?, untapCountAtActivation: Int? = null): Boolean {
        if (sourceId == null || !state.getBattlefield().contains(sourceId)) return false
        val source = state.getEntity(sourceId) ?: return false
        return source.has<TappedComponent>() &&
            (untapCountAtActivation == null || untapCount(source) == untapCountAtActivation)
    }

    /** [sourceTapped] for a floating effect, honouring the untap clock it was stamped with. */
    fun sourceTapped(state: GameState, floating: ActiveFloatingEffect): Boolean =
        sourceTapped(state, floating.sourceId, floating.sourceUntapCount)
}
