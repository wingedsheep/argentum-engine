package com.wingedsheep.engine.mechanics.sba

import com.wingedsheep.engine.core.CreatureDestroyedEvent
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.event.LookBackGrants
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.captureDeparture
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * Consolidates zone movement logic for state-based actions.
 *
 * All SBAs that move permanents off the battlefield call this helper instead of
 * doing inline zone movement. This ensures the full cleanup pipeline runs:
 *
 * 1. Capture last-known information (counters, P/T, type line)
 * 2. Check ExileOnDeath floating effect replacement
 * 3. checkZoneChangeRedirect() for replacement effects
 * 4. cleanupReverseAttachmentLink()
 * 5. Remove from zone / add to zone
 * 6. cleanupCombatReferences()
 * 7. stripBattlefieldComponents()
 * 8. removeFloatingEffectsTargeting() (Rule 400.7 — the previously missing step)
 * 9. Apply additional replacement effects
 * 10. Emit events
 */
object SbaZoneMovementHelper {

    /**
     * Move a creature to graveyard via SBA (zero toughness, lethal damage).
     * Emits both CreatureDestroyedEvent and ZoneChangeEvent.
     * Respects ExileOnDeath and zone change redirects.
     *
     * @param passStartState The state as it stood when the SBA check pass began, before any
     *        creature in this batch was moved. CR 704.3 performs all applicable state-based
     *        actions simultaneously as a single event, so a permanent hosting a "would die →
     *        exile it instead" replacement (Head of the Hunt, The Darkness Crystal, Valgavoth)
     *        still shields the creatures dying alongside it — it is on the battlefield right up
     *        until the event happens (CR 614.1). Callers move creatures one at a time through a
     *        progressively mutated state, so the replacement lookup must read this snapshot
     *        instead; otherwise battlefield iteration order decides whether the shield applies.
     *        Defaults to [state] for callers outside a batch.
     */
    fun putCreatureInGraveyard(
        zones: ZoneTransitionService,
        state: GameState,
        entityId: EntityId,
        cardComponent: CardComponent,
        reason: String,
        passStartState: GameState = state
    ): ExecutionResult {
        val container = state.getEntity(entityId) ?: return ExecutionResult.success(state)
        val controllerId = container.get<ControllerComponent>()?.playerId
            ?: cardComponent.ownerId
            ?: return ExecutionResult.success(state)

        // Check for ExileOnDeath replacement effect
        val exileOnDeathIndex = ZoneMovementUtils.exileOnDeathMarkIndex(state, entityId)
        val exileInstead = exileOnDeathIndex != -1

        // Check for RedirectZoneChange replacement effects. Battlefield-sourced shields are read
        // off the pass-start snapshot so a shield dying in the same SBA batch still applies.
        val redirectResult = ZoneMovementUtils.checkZoneChangeRedirect(
            state, entityId, Zone.BATTLEFIELD, Zone.GRAVEYARD,
            battlefieldSourceState = passStartState,
            predicateEvaluator = zones.predicateEvaluator
        )
        val destinationZone = if (exileInstead) Zone.EXILE else redirectResult.destinationZone

        var newState = state

        // Consume the ExileOnDeath floating effect if used
        if (exileInstead) {
            val updatedEffects = state.floatingEffects.toMutableList()
            updatedEffects.removeAt(exileOnDeathIndex)
            newState = newState.copy(floatingEffects = updatedEffects)
        }

        // Delegate zone movement to ZoneTransitionService for full cleanup. A redirect into the
        // library shuffles the card in (Darksteel Colossus, Progenitus) or puts it on the bottom
        // (Nissa's Chosen) — the redirect check ran above, so carry its placement through the
        // skipped move.
        val deathLibraryPlacement = redirectResult.libraryPlacementFor(destinationZone)
            ?: com.wingedsheep.engine.handlers.effects.LibraryPlacement.Top
        val transitionResult = zones.moveToZone(
            newState, entityId, destinationZone,
            com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(
                skipZoneChangeRedirect = true,
                libraryPlacement = deathLibraryPlacement,
                // The whole SBA pass is one simultaneous event (CR 704.3), so its dies triggers
                // look back to the pass start, not to the partly-moved state (CR 603.10a).
                lookBackGrants = passStartLookBack(zones, state, passStartState, entityId)
            )
        )
        // The redirect was checked here, not by the move: record an optional replacement's
        // unasked question or accepted arrival for the action processor (OptionalReplacements).
        newState = com.wingedsheep.engine.replacement.OptionalReplacements.note(
            transitionResult.state, entityId, redirectResult.takeUnless { exileInstead },
            event = passStartState.nextObjectGeneration
        )

        val events = mutableListOf<GameEvent>(
            CreatureDestroyedEvent(entityId, cardComponent.name, reason, controllerId)
        )
        events.addAll(transitionResult.events)

        // Link the exiled card to a RedirectZoneChange(linkToSource) source (Valgavoth) — the
        // move above ran with skipZoneChangeRedirect=true, so the link is applied here.
        //
        // Only while the source is still on the battlefield *after* this move. Since the
        // replacement is now looked up in the pass-start snapshot, the source may itself have died
        // in this same SBA batch — the shield still applies (CR 704.3), but a permanent that left
        // has had its LinkedExileComponent stripped, and writing one back would leave a stale exile
        // list on a card in the graveyard that nothing cleans up (removeFromLinkedExiles only walks
        // the battlefield). Returning to the battlefield makes it a new object with no memory of
        // what the old one exiled (CR 400.7), so the link must not survive the source's death.
        if (!exileInstead && destinationZone == Zone.EXILE && redirectResult.linkSourceId != null &&
            redirectResult.linkSourceId in newState.getBattlefield()
        ) {
            newState = ZoneMovementUtils.linkExiledToSource(newState, entityId, redirectResult.linkSourceId)
        }

        // Apply additional replacement effect (e.g., Ugin's Nexus extra turn, Darigaaz egg
        // counters, The Darkness Crystal's "you gain 2 life").
        if (redirectResult.additionalEffect != null) {
            val (updatedState, extraEvents) = ZoneMovementUtils.applyReplacementAdditionalEffect(
                zones,
                newState, redirectResult.additionalEffect, redirectResult.effectControllerId, entityId,
                sourceId = redirectResult.effectSourceId,
                riderTiming = redirectResult.riderTiming
            )
            newState = updatedState
            events.addAll(extraEvents)
        }

        return ExecutionResult.success(newState, events)
    }

    /**
     * Move a permanent to graveyard via SBA (planeswalker loyalty, saga sacrifice,
     * unattached aura, legend rule). Emits ZoneChangeEvent only (no CreatureDestroyedEvent).
     * Respects zone change redirects and an ExileOnDeath mark — "dies" covers any permanent, so a
     * planeswalker hit by Fanged Flames that falls to 0 loyalty is exiled instead.
     *
     * @param passStartState As for [putCreatureInGraveyard]: what the permanent is remembered as, so
     *        a creature that left earlier in the same pass still counts for it.
     * @param lookBack That memory itself, for a caller that froze it while the pass-start state was
     *        still at hand: the legend rule waits for a choice in the middle of a pass.
     */
    fun putPermanentInGraveyard(
        zones: ZoneTransitionService,
        state: GameState,
        entityId: EntityId,
        cardComponent: CardComponent,
        passStartState: GameState,
        lastKnownAttachedTo: EntityId? = null,
        lookBack: LookBackGrants? = null
    ): ExecutionResult {
        val exiledState = ZoneMovementUtils.consumeExileOnDeath(state, entityId)
        val newState = exiledState ?: state
        val destinationZone = if (exiledState != null) Zone.EXILE else Zone.GRAVEYARD

        // Delegate zone movement to ZoneTransitionService for full cleanup
        val transitionResult = zones.moveToZone(
            newState, entityId, destinationZone,
            com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(
                lastKnownAttachedTo = lastKnownAttachedTo,
                lookBackGrants = lookBack ?: passStartLookBack(zones, state, passStartState, entityId)
            )
        )

        return ExecutionResult.success(transitionResult.state, transitionResult.events)
    }

    /** What [entityId], about to leave [state], was as the pass that takes it began (CR 603.10a, 704.3). */
    private fun passStartLookBack(
        zones: ZoneTransitionService,
        state: GameState,
        passStartState: GameState,
        entityId: EntityId
    ): LookBackGrants = LookBackGrants.of(
        passStartState, entityId, zones.cardRegistry, zones.predicateEvaluator.conditions
    ).copy(permanent = if (passStartState === state) null else captureDeparture(
        passStartState, entityId, zones.cardRegistry, zones.predicateEvaluator
    ))
}
