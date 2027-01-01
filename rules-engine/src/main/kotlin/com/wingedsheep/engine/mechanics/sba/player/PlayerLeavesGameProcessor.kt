package com.wingedsheep.engine.mechanics.sba.player

import com.wingedsheep.engine.core.EndResolutionControlContinuation
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.FinishResolvingAbilityContinuation
import com.wingedsheep.engine.core.FinishResolvingSpellContinuation
import com.wingedsheep.engine.core.GameEndReason
import com.wingedsheep.engine.core.PlayerLeftGameEvent
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.permanent.control.GainControlExecutor
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.dungeon.DungeonService
import com.wingedsheep.engine.mechanics.initiative.InitiativeService
import com.wingedsheep.engine.mechanics.monarch.MonarchService
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.isResolving
import com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.mechanics.combat.CombatRemovalHelper
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.PlayerLeftGameComponent
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.state.components.player.PlayerTurnHijackedComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CombatDeclaration

/**
 * Applies the "leaving the game" processing for a player who has lost (CR 800.4a–c).
 *
 * Unlike a two-player game — where one player losing simply ends the game — a multiplayer
 * pod must continue for the remaining players, with everything the leaver brought to the
 * table removed. This object performs that removal in one shot:
 *
 * - **CR 800.4a** — every object the leaver *owns* leaves the game, in every zone and on
 *   the stack. Any effect giving the leaver control of an object or a player ends (so a creature
 *   they stole reverts to its owner, and a player whose turn they controlled is free again).
 * - **CR 603.6c** — each phased-in permanent leaving that way has left the battlefield, for the
 *   survivors' triggers. It didn't die and wasn't exiled.
 * - **CR 800.4a (stack)** — the leaver's stack objects not represented by cards (their
 *   triggered/activated abilities) cease to exist.
 * - **CR 800.4a (what is left)** — an object they still control, such as a creature reanimated
 *   from somebody else's graveyard, is exiled. One that somebody else has borrowed follows when
 *   that ends ([DepartedControllerCheck], CR 800.4c).
 * - **CR 800.4a (priority)** — if the leaver held priority, it passes to the next player
 *   still in the game (the redirect lives in [GameState.withPriority]). While blockers are being
 *   declared it goes to the next defending player who owes blocks, else to the active player.
 *
 * The leaver's *player entity* itself is kept (marked [PlayerLostComponent] +
 * [PlayerLeftGameComponent]) so it remains in [GameState.turnOrder] for history and the
 * game-end SBA. The turn-order iteration helpers already skip players who have left.
 *
 * - **CR 725.4 (the monarch)** — a monarch who leaves hands the title to the active player (or
 *   the next player in turn order) at the same time; see [MonarchService.onPlayerLeft].
 * - **CR 726.4 (the initiative)** — likewise for the initiative, except the successor *takes* it
 *   and so ventures into Undercity; see [InitiativeService.onPlayerLeft].
 * - **CR 800.4f–h (a choice the leaver was mid-way through making)** — a pending decision
 *   addressed to the leaver is abandoned: the decision is cleared, the continuation frames
 *   waiting on it are dropped, and priority goes to the active player (CR 117.3b, redirected
 *   if they too have left). Almost every such decision belongs to the leaver's own spell or
 *   ability, which has just left the game with them, so the resolution simply ends; a "may
 *   pay" prompt is answered by not paying (800.4f). A choice made as another player's permanent
 *   enters goes to a substitute chooser, and the permanent enters (800.4g). The one divergence is
 *   a choice another player's spell or ability asked the leaver to make: that should get a
 *   substitute chooser too, but its resolution ends early. Ending early still performs the
 *   resolution's final part (CR 608.2n): a surviving player's object leaves the stack and reports
 *   resolving exactly once instead of being left there to resolve again.
 *   Without this the table deadlocks — only the leaver could ever answer, and every other
 *   seat's pass is refused while a decision is pending.
 */
object PlayerLeavesGameProcessor {

    /**
     * @param finishAbandonedResolution runs the frames left on the continuation stack after a
     *   leaver's decision is abandoned, so the resolution still performs its final part (see
     *   [abandonLeaversDecision]) — [com.wingedsheep.engine.core.EngineServices.finishAbandonedResolution].
     *   Required, with no no-op default: dropping those frames instead would leave a surviving
     *   player's object on the stack to resolve again.
     * @param passOnEntryChoice moves an as-enters question past the leaver, or answers null when none
     *   is pending — [com.wingedsheep.engine.handlers.continuations.DepartedEntryChooser.moveOn].
     */
    fun process(
        zones: ZoneTransitionService,
        state: GameState,
        leaver: EntityId,
        reason: GameEndReason,
        finishAbandonedResolution: (GameState) -> ExecutionResult,
        passOnEntryChoice: (GameState, EntityId) -> ExecutionResult? = { _, _ -> null },
    ): ExecutionResult {
        // 0. CR 603.6c — the leaver's permanents leave the battlefield, seen as they were before
        //    anything below changes them.
        val (recorded, departures) = zones.leaveWithOwner(state, state.getBattlefield().filter {
            state.getEntity(it)?.get<CardComponent>()?.ownerId == leaver
        })
        var s = recorded

        // 1. End any effect granting the leaver control of an object (CR 800.4a). Removing
        //    the floating effect lets the object revert to its owner on the next projection.
        s = s.copy(
            floatingEffects = s.floatingEffects.filterNot { fe ->
                val m = fe.effect.modification
                m is SerializableModification.ChangeController && m.newControllerId == leaver
            }
        )
        //    An effect waiting for the leaver's next turn (Gideon Jura's +2) will never apply.
        s = s.copy(floatingEffects = s.floatingEffects.filterNot { it.duringTurnOf == leaver })
        //    A spell they had taken over goes back to its caster, and a player whose turn or combat
        //    they controlled, now or later, controls it again (CR 800.4a–b).
        for (id in s.stack) {
            val spell = s.getEntity(id)?.get<SpellOnStackComponent>() ?: continue
            if (spell.casterId == leaver && spell.castBy != leaver && spell.castBy in s.activePlayers) {
                s = GainControlExecutor.setSpellController(s, id, spell, spell.castBy)
            }
        }
        for (player in s.turnOrder) {
            if (s.getEntity(player)?.get<PlayerTurnHijackedComponent>()?.controllerId == leaver) {
                s = s.updateEntity(player) { it.without<PlayerTurnHijackedComponent>() }
            }
        }

        // 2. Collect every object the leaver owns (all zones), plus the leaver's stack
        //    abilities that aren't represented by a card — all of which leave the game. The
        //    exception is the ante (CR 800.4n): what the leaver anted stays for the winner.
        val leaverAnte = s.getZone(leaver, Zone.ANTE).toSet()
        val ownedObjects = s.entities.keys.filter { id ->
            id != leaver && id !in leaverAnte && s.getEntity(id)?.get<CardComponent>()?.ownerId == leaver
        }
        val leaverStackAbilities = s.stack.filter { id ->
            val c = s.getEntity(id) ?: return@filter false
            c.get<CardComponent>() == null && (
                c.get<TriggeredAbilityOnStackComponent>()?.controllerId == leaver ||
                    c.get<ActivatedAbilityOnStackComponent>()?.controllerId == leaver
                )
        }
        val toRemove = (ownedObjects + leaverStackAbilities).toSet()

        // 3. The leaver's attackers and blockers are removed from combat, which goes on without
        //    them. What they blocked stays blocked (CR 509.1h).
        s = toRemove.fold(s) { current, id -> CombatRemovalHelper.removeFromCombat(current, id) }

        // 3b. CR 800.4e — combat damage that would be assigned to a player who has left isn't.
        //     Creatures attacking the leaver (or a planeswalker / battle of theirs, which has just
        //     left too) are removed from combat: nothing is left for them to hit, and leaving
        //     them "attacking" a seat that is gone would still fire lifelink and
        //     "deals combat damage to a player" triggers off a dead life total in the damage step.
        s = removeAttackersAimedAt(s, leaver, toRemove)

        // 4. Remove the objects from the game entirely.
        for (id in toRemove) {
            s = s.removeEntity(id)
        }

        // 5. End the continuous effects that depended on a departed object. Only those: the
        //    effect of a spell or ability the leaver already *resolved* persists (CR 611.2c) — a
        //    Giant Growth on someone else's creature outlives its caster's concession — so nothing
        //    is dropped for having the leaver as its controller. What ends is an effect whose
        //    duration is tied to its source staying on the battlefield (611.2b/611.3) when that
        //    source just left, or one that lasts while the leaver controls the affected object,
        //    which they no longer do. The leaver's "until your next turn" effects are neither —
        //    CR 800.4m has them last until that turn would have begun (TurnManager.endTurn).
        s = s.copy(
            floatingEffects = s.floatingEffects.filterNot { fe ->
                val sourceLeft = fe.sourceId != null && fe.sourceId in toRemove
                when (fe.duration) {
                    is Duration.WhileSourceOnBattlefield,
                    is Duration.WhileYouControlSource,
                    is Duration.WhileSourceTapped,
                    is Duration.WhileSourceTappedAndAffectedPowerAtMostSource,
                    is Duration.WhileYouControlSourceAndSourceTapped,
                    Duration.WhileSourceAttachedToAffected,
                    Duration.WhileAffectedAttachedToSource -> sourceLeft
                    Duration.WhileControlledByController -> fe.controllerId == leaver
                    else -> false
                }
            }
        )

        // 5b. CR 800.4a — whatever they still control is exiled: permanents that entered under their
        //     control, and spells they cast from among other players' cards.
        val exiledPermanents = DepartedControllerCheck.exileControlledBy(zones, s, setOf(leaver))
        s = exiledPermanents.state
        //     A spell counts while it resolves too, when it has left the stack's list.
        val exiledSpells = zones.moveToZoneBatch(
            s,
            s.entities.keys.filter {
                s.getEntity(it)?.get<SpellOnStackComponent>()?.casterId == leaver &&
                    s.logicalZone(it)?.zoneType == Zone.STACK
            },
            Zone.EXILE
        )
        s = exiledSpells.state

        // 6. A decision only the leaver could answer can never be answered now — abandon it
        //    (CR 800.4f–h; see the class KDoc for what that means for the paused resolution).
        //    Finishing that resolution can itself fail or stop for a question. A rejection is an
        //    engine error: return it as is, and the caller discards this whole leave. A question
        //    doesn't stop the leave: CR 800.4a happens all at once, so steps 7–11 still run on the
        //    paused state (none of them touches the continuation stack), and the result is paused
        //    on that question at the end.
        //    A replaced loss of the leaver's own goes with it: they have left, so nobody can choose.
        s = s.copy(pendingReplacementRiders = s.pendingReplacementRiders.filterNot {
            it.replacesGameLoss && it.subjectId == leaver
        })
        val abandoned = passOnEntryChoice(s, leaver)?.withPriorityIfDone()
            ?: abandonLeaversDecision(s, leaver, finishAbandonedResolution)
        if (abandoned.outcome is com.wingedsheep.engine.core.Outcome.Rejected) return abandoned
        s = abandoned.state

        // 7. If the leaver (or any departed player) holds priority, hand it to the next
        //    player still in the game. withPriority performs the redirect (CR 800.4a).
        val priorityHolder = s.priorityPlayerId
        if (priorityHolder != null &&
            s.getEntity(priorityHolder)?.has<PlayerLostComponent>() == true
        ) {
            s = s.withPriority(priorityHolder)
        }
        //    While defenders still owe blocks the baton marks who declares next, not a priority
        //    window: whether the leaver owed them or left while another defender did (abandoning
        //    a trigger's choice, say), the round moves on to the next defender who owes blocks, or
        //    to the active player (CR 802.4, 509.2).
        if (listOfNotNull(leaver, state.priorityPlayerId).any {
                CombatDeclarationControl.owedDeclaration(state, it) == CombatDeclaration.BLOCKERS
            }
        ) {
            s = CombatDefenders.handOnAfterBlockDeclaration(s)
        }

        // 8. Mark the leave processing done so the SBA loop never re-applies it.
        s = s.updateEntity(leaver) { it.with(PlayerLeftGameComponent) }

        // 9. CR 725.4 — a monarch who leaves hands the title on at the same time.
        val (afterMonarch, monarchEvents) = MonarchService.onPlayerLeft(s, leaver)
        s = afterMonarch

        // 10. CR 726.4 — so does the player who has the initiative; the successor *takes* it, so
        // they venture into Undercity. The leaver's dungeon card leaves the game with them
        // (CR 800.4a) without counting as completed.
        val (afterInitiative, initiativeEvents) = InitiativeService.onPlayerLeft(s, leaver)
        s = DungeonService.onPlayerLeft(afterInitiative, leaver)

        // Player control ends when its controller leaves, or when an abandoned resolution loses
        // its bottom frame. Retain only grants for living seats and still-existing stack visits.
        val expiredControl = s.resolutionControls.filter {
            it.controllerId == leaver || it.playerId == leaver ||
                (!s.isCurrentObject(it.resolvingObject) && !s.isResolving(it.resolvingObject)) ||
                (state.isResolving(it.resolvingObject) && !s.isResolving(it.resolvingObject))
        }
        s = s.copy(resolutionControls = s.resolutionControls - expiredControl.toSet())
        val controlEvents = expiredControl.map {
            com.wingedsheep.engine.core.ResolutionControlEvent(it, com.wingedsheep.engine.core.ResolutionControlEvent.Stage.ENDED)
        }

        val (afterPhasing, phaseEvents) = zones.phaseInHeldBy(s, toRemove)
        s = afterPhasing

        // 11. Leaving the game ends zone-return durations without producing a return trigger.
        val returns = com.wingedsheep.engine.handlers.effects.ZoneReturnService.returnDepartedSources(zones, s)
        val events = listOf(PlayerLeftGameEvent(leaver, reason, toRemove.size)) + departures +
            exiledPermanents.events + exiledSpells.events + abandoned.events +
            monarchEvents + initiativeEvents + controlEvents + phaseEvents + returns.events
        return if (abandoned.outcome is com.wingedsheep.engine.core.Outcome.Paused) {
            ExecutionResult.propagatePause(returns.state, events)
        } else ExecutionResult.success(returns.state, events)
    }

    /**
     * Abandon a pending decision addressed to [leaver]. The decision is cleared and the resolution
     * waiting on it ends early: every frame that needs the answer is dropped (the frames beneath
     * the one waiting on this decision belong to the same paused resolution, and none of them can
     * be resumed without it), but the resolution's
     * final part still happens. A stack object is removed from the stack as the final part of
     * its resolution (CR 608.2n), so the frames that perform it are kept, in order, and run
     * through [finishAbandonedResolution]:
     *
     * - [FinishResolvingSpellContinuation] / [FinishResolvingAbilityContinuation], for an object
     *   that is still the captured one on the stack — a surviving player's spell or ability, which
     *   leaves the stack and reports resolving exactly once. One that already left (with the
     *   leaver, or moved by its own effect) didn't resolve and is dropped.
     * - [EndResolutionControlContinuation], which ends the resolution's player-control window.
     * - [com.wingedsheep.engine.core.LeylinePhaseContinuation], when the leaver was choosing from
     *   their opening hand: the others still have to, and then the first turn begins.
     *
     * Triggers that were waiting to be put on the stack after the abandoned decision
     * ([GameState.triggersBeingPlaced] — the rest of a wave whose trigger was choosing targets)
     * don't need the answer either: they stay where they are, so the settle boundary places the
     * surviving players' ones in order and drops the leaver's.
     *
     * Dropping them instead would leave a surviving player's resolving object on the stack with
     * nothing to finish it, so it would resolve a second time. Only abilities and nonpermanent
     * spells have a finish frame. A permanent spell paused on an "as this enters" choice has none;
     * `passOnEntryChoice` deals with it before this is asked.
     *
     * Once those frames are done, priority returns to the active player as it would after a
     * completed resolution (CR 117.3b). If finishing them stops on a question or is rejected, the
     * result says so and priority is left alone. A decision addressed to anyone else is left
     * alone: the game is still waiting on a player who is still here.
     */
    private fun abandonLeaversDecision(
        state: GameState,
        leaver: EntityId,
        finishAbandonedResolution: (GameState) -> ExecutionResult,
    ): ExecutionResult {
        val pending = state.pendingDecision ?: return ExecutionResult.success(state)
        if (pending.playerId != leaver) return ExecutionResult.success(state)
        fun onStack(ref: com.wingedsheep.engine.state.ObjectRef) =
            state.isCurrentObject(ref) && state.logicalZone(ref.entityId)?.zoneType == Zone.STACK
        val finalPart = state.continuationStack.filter {
            when (it) {
                // Nothing was resolving: the game hasn't begun. Ask the next player about their
                // opening hand, or start the first turn if the leaver was the last.
                is com.wingedsheep.engine.core.LeylinePhaseContinuation -> true
                is FinishResolvingSpellContinuation -> onStack(it.spellObject)
                is FinishResolvingAbilityContinuation -> onStack(it.abilityObject)
                is EndResolutionControlContinuation -> true
                // The leaver was choosing for someone else's free cast: that card still goes where
                // an uncast card goes, without its grant.
                is com.wingedsheep.engine.core.FinishFreeCastContinuation -> it.cast.casterId != leaver
                else -> false
            }
        }
        val cleared = state.copy(continuationStack = finalPart)
        val finished = if (finalPart.isEmpty()) ExecutionResult.success(cleared)
            else finishAbandonedResolution(cleared)
        return finished.withPriorityIfDone()
    }

    private fun ExecutionResult.withPriorityIfDone(): ExecutionResult =
        if (outcome !is com.wingedsheep.engine.core.Outcome.Done || state.pendingDecision != null) this
        else copy(state = state.withPriority(state.activePlayerId))

    /**
     * Remove from combat every remaining attacker whose declared defender is [leaver] or one of
     * the [removed] objects (their planeswalkers and battles). Their own attackers are already
     * gone, so this only ever touches other players' creatures.
     */
    private fun removeAttackersAimedAt(state: GameState, leaver: EntityId, removed: Set<EntityId>): GameState {
        var s = state
        for (id in s.getBattlefield()) {
            val defender = s.getEntity(id)?.get<AttackingComponent>()?.defenderId ?: continue
            if (defender == leaver || defender in removed) {
                s = CombatRemovalHelper.removeFromCombat(s, id)
            }
        }
        return s
    }
}
