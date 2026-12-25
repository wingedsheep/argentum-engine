package com.wingedsheep.engine.mechanics.sba.permanent

import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.event.GrantedActivatedAbility
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.sba.SbaOrder
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.PhaseInLock
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration

/**
 * CR 611.2b — a continuous effect with a "for as long as …" duration ends the moment its
 * condition stops being true and does NOT restart if the condition later becomes true again
 * ("It doesn't start and immediately stop again, and it doesn't last forever").
 *
 * [com.wingedsheep.engine.mechanics.layers.StateProjector] already enforces these conditions
 * per projection frame, which gives the correct *instantaneous* view: the effect simply stops
 * applying while the condition is false. That half is reversible on its own — if the condition
 * flips back to true the gate re-applies the effect. This state-based check supplies the missing
 * half: once the condition has failed, the floating effect is physically removed from
 * [GameState.floatingEffects] (latched off), so no later projection can resurrect it.
 *
 * Concretely this fixes Old Man of the Sea: when the stolen creature is pumped past Old Man's
 * power its control reverts, and a temporary pump that later wears off must NOT re-steal it.
 *
 * Conditions handled — mirrors the gates in [com.wingedsheep.engine.mechanics.layers.StateProjector]:
 * - [Duration.WhileSourceTapped] / [Duration.WhileSourceTappedAndAffectedPowerAtMostSource]:
 *   ends when the source leaves the battlefield or untaps. The power variant additionally drops
 *   any affected creature whose projected power exceeds the source's projected power.
 * - [Duration.WhileSourceOnBattlefield]: ends when the source leaves the battlefield.
 * - [Duration.WhileSourceAttachedToAffected]: keeps only affected objects the source Aura/Equipment
 *   is still attached to — it leaving, detaching, or moving to another host all end it.
 * - [Duration.WhileAffectedTapped]: drops any affected object that is no longer tapped.
 * - [Duration.WhileAffectedEnchanted]: drops any affected object that no longer has an Aura attached.
 * - [Duration.WhileAffectedHasCounter]: drops any affected object that no longer carries the counter.
 * - [Duration.WhileControlledByController]: drops any affected object the effect's controller no
 *   longer controls — a permanent, or a spell still on the stack (the one gate that watches those).
 * - [Duration.WhileYouControlSource]: ends when the source leaves the battlefield OR its
 *   projected controller is no longer the effect's controller. Drops the entire effect (not
 *   per-affected) — the source-controller half is binary, the source either is or isn't yours.
 *
 * The gates that depend only on the source or the affected object — plus, for activated-ability
 * grants, which record their controller, [Duration.WhileYouControlSource] — are additionally
 * enforced for duration-keyed grants in `grantedActivatedAbilities` / `grantedStaticAbilities`, which have no
 * floating-effect representation and so would otherwise never expire — Kitesail Larcenist's
 * granted Treasure mana ability is the source-keyed case, Ultima's counter-keyed "{T}: Add {C}"
 * and Braided Net's activation lock the affected-keyed ones.
 *
 * The same applies to [GameState.mayPlayPermissions]: a cast-from-exile permission granted "for as
 * long as you control this [permanent]" (Taster of Wares, `MayPlayExpiry.WhileYouControlSource`)
 * has no floating-effect representation either, so it is latched off here when its source leaves
 * the battlefield or changes controller — the [Duration.WhileYouControlSource] gate above, applied
 * to a permission instead of an effect.
 *
 * Affected entities no longer on the battlefield are left untouched: the effect as a whole is
 * reaped by the untap-step cleanup / zone-change handling, and we must not emit spurious
 * control-change events for permanents that merely left.
 *
 * Ordered ([SbaOrder.DURATION_EXPIRY]) before [ControlChangedRemovesFromCombatCheck] and the
 * lethal-damage / zero-toughness checks so that, within the same SBA pass, combat removal sees
 * the reverted controller and the death checks see any toughness boost that has now ended.
 */
class EndedDurationExpiryCheck : StateBasedActionCheck {
    override val name = "611.2b Ended-Duration Effect Expiry"
    override val order = SbaOrder.DURATION_EXPIRY

    override fun check(state: GameState): ExecutionResult {
        // A conditional grant (Ultima's counter-keyed "{T}: Add {C}" and Kitesail Larcenist's
        // source-keyed Treasure mana ability in grantedActivatedAbilities; Braided Net's
        // tapped-keyed activation lock in grantedStaticAbilities) must be pruned the moment its
        // condition fails — otherwise a de-blighted land keeps the mana ability / an untapped
        // permanent stays locked / a Treasured permanent keeps saccing for mana after its
        // Larcenist died. This latch is one-way by nature: the grant is never re-added.
        // A cast-from-exile permission granted "for as long as you control this [permanent]"
        // (Taster of Wares) has no floating-effect representation either, so it needs the same
        // one-way latch: revoke it the moment its source leaves the battlefield or changes hands.
        // A phased-out permanent that "can't phase in for as long as you control" its source
        // (The Phasing of Zhalfir) carries the same window as a lock on its PhasedOutComponent.
        // An untap or departure stops future firings. An ability already on the stack resolves normally.
        val withActiveTriggers = if (state.delayedTriggers.none { it.sourceWindowEnded(state) }) state
            else state.copy(delayedTriggers = state.delayedTriggers.filterNot { it.sourceWindowEnded(state) })
        val prunedState = pruneEndedPhaseInLocks(pruneEndedMayPlayPermissions(pruneEndedGrants(withActiveTriggers)))

        if (prunedState.floatingEffects.isEmpty()) {
            return if (prunedState === state) ExecutionResult.success(state)
            else ExecutionResult.success(prunedState)
        }

        val events = mutableListOf<GameEvent>()
        var current = prunedState

        // Internal fixpoint: pruning one effect can change the projected power/controller that
        // gates another, so re-evaluate until the floating-effect set stops shrinking. Each pass
        // only removes entities/effects, so this converges in at most one pass per effect.
        while (true) {
            val projected = current.projectedState
            val pruned = ArrayList<ActiveFloatingEffect>(current.floatingEffects.size)
            var changed = false

            for (floating in current.floatingEffects) {
                val active = activeAffectedEntities(current, projected, floating)
                if (active.size == floating.effect.affectedEntities.size) {
                    pruned.add(floating)
                    continue
                }
                changed = true
                emitControlReversions(current, floating, floating.effect.affectedEntities - active, events)
                if (active.isNotEmpty()) {
                    pruned.add(floating.copy(effect = floating.effect.copy(affectedEntities = active)))
                }
            }

            if (!changed) break
            current = current.copy(floatingEffects = pruned)
        }

        return if (current === state) ExecutionResult.success(state)
        else ExecutionResult.success(current, events)
    }

    /**
     * Drop any grant whose "for as long as …" condition no longer holds. Two families:
     *
     *  - **Affected-object-keyed** (or whose entity has left the battlefield — a returning
     *    permanent is a new object): [Duration.WhileAffectedHasCounter], the entity no longer
     *    carries the required counter (Ultima's granted "{T}: Add {C}");
     *    [Duration.WhileAffectedTapped], the entity is no longer tapped (Braided Net's granted
     *    activation lock).
     *  - **Source-keyed** ([sourceGateHolds]): the granting permanent left the battlefield,
     *    untapped, or stopped being attached. Kitesail Larcenist's "for as long as this creature
     *    remains on the battlefield" Treasure mana ability lives here — the floating type/ability
     *    effects revert through the per-effect loop in [check], but the granted ability has no
     *    floating-effect representation, so without this it would outlive Kitesail.
     *
     * Covers [GameState.grantedActivatedAbilities], [GameState.grantedStaticAbilities] and
     * [GameState.grantedTriggeredAbilities] — the three grant stores a "for as long as …" duration
     * can reach today. The triggered store joined when Makeshift Mannequin arrived: "for as long as
     * that creature has a mannequin counter on it, it has 'When this creature becomes the target of
     * a spell or ability, sacrifice it'" is a [Duration.WhileAffectedHasCounter] grant into it, and
     * without this pass removing the counter left the drawback behind — the trigger lookup in
     * `TriggerAbilityResolver` reads the store directly and has no duration gate of its own.
     *
     * [GameState.grantedStateTriggeredAbilities], [GameState.grantedReplacementEffects] and
     * [GameState.globalGrantedTriggeredAbilities] are still
     * deliberately *not* pruned here: no card grants into them with a conditional duration, so they
     * only ever need the `EndOfTurn` / `UntilYourNextTurn` filters in `CleanupPhaseManager`. Their
     * executors do accept any [Duration] though, so the first card that grants a state trigger or
     * replacement effect "for as long as …" has to be added here (and carry a `sourceId` for a
     * source-keyed gate) or it will leak exactly the way the activated-ability grant did.
     *
     * The latch is one-way by nature: a pruned grant is never re-added. Returns the same
     * instance when nothing changed.
     */
    private fun pruneEndedGrants(state: GameState): GameState {
        var result = state
        // Activated grants also carry their "you" (Quicksmith Spy's "for as long as you control
        // Quicksmith Spy"), so the controller-keyed WhileYouControlSource gate applies to them.
        val activatedEnded = { grant: GrantedActivatedAbility ->
            grantConditionFails(state, grant.entityId, grant.sourceId, grant.duration) ||
                !GrantDurationGate.controllerGateHolds(state, grant.duration, grant.sourceId, grant.controllerId)
        }
        if (state.grantedActivatedAbilities.any(activatedEnded)) {
            result = result.copy(
                grantedActivatedAbilities = state.grantedActivatedAbilities.filterNot(activatedEnded)
            )
        }
        val staticEnded = { grant: com.wingedsheep.engine.event.GrantedStaticAbility ->
            grantConditionFails(state, grant.entityId, grant.sourceId, grant.duration) ||
                (grant.whileControlledBy != null && grant.entityId in state.getBattlefield() &&
                    state.projectedState.getController(grant.entityId) != grant.whileControlledBy)
        }
        if (state.grantedStaticAbilities.any(staticEnded)) {
            result = result.copy(grantedStaticAbilities = state.grantedStaticAbilities.filterNot(staticEnded))
        }
        if (state.grantedTriggeredAbilities.any { grantConditionFails(state, it.entityId, it.sourceId, it.duration) }) {
            result = result.copy(
                grantedTriggeredAbilities = state.grantedTriggeredAbilities.filterNot {
                    grantConditionFails(state, it.entityId, it.sourceId, it.duration)
                }
            )
        }
        return result
    }

    /**
     * Revoke every [com.wingedsheep.engine.state.permissions.MayPlayPermission] whose source-keyed
     * window has closed. Two windows share this pass because they share the zone half:
     * `endsWhenSourceUncontrolled` closes when the granting permanent leaves the battlefield **or**
     * its *projected* controller is no longer the grant's "you"; `endsWhenSourceLeavesBattlefield`
     * closes on the zone alone, whoever controls the source.
     *
     * "You" is `expiryControllerId ?: controllerId`, the same resolution the turn-keyed cleanup
     * window uses. For an ordinary grant those coincide; for an owner-scoped one the granting
     * executor pins `expiryControllerId` to the player whose ability granted the permission, so the
     * window still belongs to them rather than to each card's owner (who never controls the source).
     *
     * Reading the *projected* controller rather than [ControllerComponent] is what makes a
     * Threaten-style steal of the source close the window, matching
     * [Duration.WhileYouControlSource] — losing control is as much an end to "for as long as you
     * control this" as the permanent dying (CR 611.2b).
     *
     * Removal, not gating, is deliberate: the latch must be one-way, so a source that comes back
     * or a control change that reverts must not revive a permission. Returns the same instance
     * when nothing changed.
     */
    private fun pruneEndedMayPlayPermissions(state: GameState): GameState {
        if (state.mayPlayPermissions.none {
                it.endsWhenSourceUncontrolled || it.endsWhenSourceLeavesBattlefield
            }
        ) {
            return state
        }
        val projected = state.projectedState
        val battlefield = state.getBattlefield()
        val surviving = state.mayPlayPermissions.filterNot { permission ->
            val windowed = permission.endsWhenSourceUncontrolled ||
                permission.endsWhenSourceLeavesBattlefield
            if (!windowed) return@filterNot false
            val sourceId = permission.sourceId ?: return@filterNot true
            if (!battlefield.contains(sourceId)) return@filterNot true
            // Back on the battlefield, but as a new object (CR 400.7): the window is over.
            if (permission.sourceObject?.let(state::isCurrentObject) == false) return@filterNot true
            // Only the "for as long as **you** control it" window reads the controller. The
            // battlefield-only window (Shared Fate) must not, because its grantees are usually
            // other players — reading the controller there would revoke every opponent's grant
            // on the first state-based check after it was made.
            permission.endsWhenSourceUncontrolled &&
                projected.getController(sourceId) !=
                (permission.expiryControllerId ?: permission.controllerId)
        }
        return if (surviving.size == state.mayPlayPermissions.size) state
        else state.copy(mayPlayPermissions = surviving)
    }

    /**
     * Release every [PhaseInLock.WhileControlsSource] whose window has closed: its source left the battlefield (or is
     * itself phased out, so no one controls it) or its projected controller is no longer the
     * player who locked it. Release only clears the lock — the permanent stays phased out until its
     * controller's next untap step. One-way like the other latches: regaining control of the
     * source later does not re-lock it. Returns the same instance when nothing changed.
     */
    private fun pruneEndedPhaseInLocks(state: GameState): GameState {
        if (!state.anyEntityHas<PhasedOutComponent>()) return state
        val locked = state.allBattlefieldEntities().filter {
            state.getEntity(it)?.get<PhasedOutComponent>()?.phaseInLock is PhaseInLock.WhileControlsSource
        }
        if (locked.isEmpty()) return state
        val projected = state.projectedState
        val battlefield = state.getBattlefield()
        var current = state
        for (entityId in locked) {
            val phased = current.getEntity(entityId)?.get<PhasedOutComponent>() ?: continue
            val lock = phased.phaseInLock as? PhaseInLock.WhileControlsSource ?: continue
            val holds = battlefield.contains(lock.sourceId) &&
                projected.getController(lock.sourceId) == lock.controllerId
            if (!holds) {
                current = current.updateEntity(entityId) { it.with(phased.copy(phaseInLock = null)) }
            }
        }
        return current
    }

    /**
     * True when [duration] is a conditional "for as long as …" duration whose condition no longer
     * holds for the grant on [entityId] made by [sourceId]. False for every other duration
     * (unconditional grants are never pruned here).
     *
     * The projection-dependent gates ([Duration.WhileSourceTappedAndAffectedPowerAtMostSource]) and
     * the ones that need the *effect's* controller ([Duration.WhileControlledByController],
     * [Duration.WhileYouControlSource]) are not handled here: most grant records carry no
     * controller. The activated-ability store does, and [pruneEndedGrants] adds
     * [GrantDurationGate.controllerGateHolds] for it (Quicksmith Spy).
     */
    private fun grantConditionFails(
        state: GameState,
        entityId: EntityId,
        sourceId: EntityId?,
        duration: Duration
    ): Boolean = !GrantDurationGate.holds(state, entityId, sourceId, duration)

    /**
     * Whether a *source-keyed* "for as long as …" gate still holds. Shared with the per-read gate
     * the trigger lookup applies to `grantedTriggeredAbilities` — see [GrantDurationGate], which
     * owns the logic so the latch here and that gate can never disagree.
     */
    private fun sourceGateHolds(
        state: GameState,
        duration: Duration,
        sourceId: EntityId?,
        affectedId: EntityId
    ): Boolean = GrantDurationGate.sourceGateHolds(state, duration, sourceId, affectedId)

    /**
     * Emit a [ControlChangedEvent] for each dropped entity of a control effect, reverting from the
     * thief ([SerializableModification.ChangeController.newControllerId]) back to the permanent's
     * base controller. Only control effects produce a visible control change worth an event.
     */
    private fun emitControlReversions(
        state: GameState,
        floating: ActiveFloatingEffect,
        dropped: Set<EntityId>,
        events: MutableList<GameEvent>
    ) {
        val modification = floating.effect.modification
        if (modification !is SerializableModification.ChangeController) return
        for (id in dropped) {
            val container = state.getEntity(id) ?: continue
            val baseController = container.get<ControllerComponent>()?.playerId ?: continue
            if (baseController == modification.newControllerId) continue
            events.add(
                ControlChangedEvent(
                    permanentId = id,
                    permanentName = container.get<CardComponent>()?.name ?: "",
                    oldControllerId = modification.newControllerId,
                    newControllerId = baseController
                )
            )
        }
    }

    companion object {
        /**
         * The subset of [ActiveFloatingEffect.effect]'s affected entities for which the effect's
         * "for as long as" condition still holds. Returns the full set unchanged for non-conditional
         * durations. The returned set is always a subset of the input (the affected set only shrinks),
         * which is what makes the latch one-way.
         *
         * Also asked by an executor about the effect it is about to create: an empty result means the
         * duration had already ended before the effect would begin, so the effect does nothing
         * (CR 611.2b — Dragonlord Silumgar's steal when Silumgar left or changed hands first).
         */
        fun activeAffectedEntities(
            state: GameState,
            projected: ProjectedState,
            floating: ActiveFloatingEffect
        ): Set<EntityId> {
            val all = floating.effect.affectedEntities
            return when (floating.duration) {
                // Source-keyed gates — the condition is a pure function of the source permanent (and,
                // for the attachment gate, of which permanent it is attached to). Shared with the
                // granted-ability path via [sourceGateHolds]; filtering per affected entity is
                // equivalent to all-or-nothing for the two gates that ignore the affected object.
                // "for as long as <source> remains tapped" also reads the untap clock the effect was
                // stamped with, so an untap between activation and resolution ends it (CR 611.2b).
                is Duration.WhileSourceTapped ->
                    if (GrantDurationGate.sourceTapped(state, floating)) all else emptySet()

                is Duration.WhileSourceOnBattlefield,
                Duration.WhileSourceAttachedToAffected,
                Duration.WhileAffectedAttachedToSource ->
                    all.filterTo(LinkedHashSet()) {
                        GrantDurationGate.sourceGateHolds(state, floating.duration, floating.sourceId, it)
                    }

                is Duration.WhileSourceTappedAndAffectedPowerAtMostSource -> {
                    if (!GrantDurationGate.sourceTapped(state, floating)) {
                        emptySet()
                    } else {
                        val sourcePower = projected.getPower(floating.sourceId!!) ?: return all
                        all.filterTo(LinkedHashSet()) { id ->
                            !state.getBattlefield().contains(id) ||
                                (projected.getPower(id) ?: 0) <= sourcePower
                        }
                    }
                }

                // A spell counts too: suspend's haste ends when its caster loses control of "the spell
                // or the permanent it becomes" (CR 702.62a).
                Duration.WhileControlledByController ->
                    all.filterTo(LinkedHashSet()) { id ->
                        when {
                            state.getBattlefield().contains(id) -> projected.getController(id) == floating.controllerId
                            id in state.stack ->
                                state.getEntity(id)?.get<SpellOnStackComponent>()?.casterId == floating.controllerId
                            else -> true
                        }
                    }

                is Duration.WhileYouControlSource -> {
                    val sourceId = floating.sourceId
                    if (sourceId == null || !state.getBattlefield().contains(sourceId)) emptySet()
                    else if (projected.getController(sourceId) != floating.controllerId) emptySet()
                    else all
                }

                // Seasinger — the conjunction of the two gates above. Either half failing ends the
                // effect for good (CR 611.2b), which is what makes untapping Seasinger hand the
                // borrowed creature back permanently rather than for one turn.
                is Duration.WhileYouControlSourceAndSourceTapped -> {
                    val sourceId = floating.sourceId
                    if (sourceId == null || !state.getBattlefield().contains(sourceId)) emptySet()
                    else if (!GrantDurationGate.sourceTapped(state, floating)) emptySet()
                    else if (projected.getController(sourceId) != floating.controllerId) emptySet()
                    else all
                }

                is Duration.WhileAffectedHasCounter -> {
                    // "for as long as it has a [X] counter on it" (Ultima) — keep only affected
                    // entities that still carry the counter (CR 611.2b). Entities that merely left
                    // the battlefield are kept here and reaped by zone-change cleanup instead, matching
                    // the other per-affected gates.
                    val counterType = floating.duration.counterType
                    all.filterTo(LinkedHashSet()) { id ->
                        !state.getBattlefield().contains(id) ||
                            (state.getEntity(id)?.get<CountersComponent>()?.getCount(counterType) ?: 0) > 0
                    }
                }

                Duration.WhileAffectedTapped -> {
                    // "for as long as it remains tapped" (Braided Net) — keep only affected entities
                    // that are still tapped (CR 611.2b). One-way: once dropped here, a later re-tap
                    // does not resurrect the effect. Entities that merely left the battlefield are
                    // kept and reaped by zone-change cleanup, matching the other per-affected gates.
                    all.filterTo(LinkedHashSet()) { id ->
                        !state.getBattlefield().contains(id) ||
                            state.getEntity(id)?.has<TappedComponent>() == true
                    }
                }

                Duration.WhileAffectedEnchanted ->
                    // "for as long as that creature is enchanted" (Rootwater Matriarch) — keep only
                    // affected entities that still have an Aura attached (CR 611.2b). One-way, and
                    // entities that left the battlefield are reaped by zone-change cleanup.
                    all.filterTo(LinkedHashSet()) { id ->
                        !state.getBattlefield().contains(id) || GrantDurationGate.isEnchanted(state, id)
                    }

                else -> all
            }
        }
    }
}
