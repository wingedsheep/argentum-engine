package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.state.components.identity.hasHiddenText
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.identity.isCopyOfSpell
import com.wingedsheep.engine.replacement.OptionalReplacementQuestion
import com.wingedsheep.engine.replacement.OptionalReplacements
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.consumeShieldCounter
import com.wingedsheep.engine.core.tap
import com.wingedsheep.engine.core.ReflexiveAbilityTriggeredEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.predicates.matchesFilterTree
import com.wingedsheep.engine.handlers.predicates.isAura
import com.wingedsheep.engine.replacement.PendingReplacementRider
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup
import com.wingedsheep.sdk.scripting.RegenerateInsteadOfDestruction
import com.wingedsheep.sdk.scripting.ReplaceDestructionWith
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedEverComponent
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentHostLeftComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.DamageDealtToCreaturesThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.DamagedBySourcesThisTurnComponent
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.engine.state.components.battlefield.HasBecomeTappedComponent
import com.wingedsheep.engine.state.components.battlefield.HasDealtDamageComponent
import com.wingedsheep.engine.state.components.battlefield.WasDealtDamageThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.ExileOnLeaveBattlefieldComponent
import com.wingedsheep.engine.state.components.battlefield.SagaComponent
import com.wingedsheep.engine.state.components.battlefield.numberChoice
import com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent
import com.wingedsheep.engine.state.components.battlefield.CastFromHandComponent
import com.wingedsheep.engine.state.components.battlefield.WarpedComponent
import com.wingedsheep.engine.state.components.battlefield.EvokedComponent
import com.wingedsheep.engine.state.components.battlefield.CastRecordComponent
import com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.battlefield.MayCastFromLinkedExileUsedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.TimestampComponent
import com.wingedsheep.engine.state.components.combat.AttackerOrderComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.combat.DamageAssignmentComponent
import com.wingedsheep.engine.state.components.combat.DamageAssignmentOrderComponent
import com.wingedsheep.engine.state.components.combat.FirstStrikeStepAssignerComponent
import com.wingedsheep.engine.state.components.combat.RequiresManualDamageAssignmentComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.MorphDataComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.mechanics.MadnessGrants
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.isSourceKeyed
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.state.components.player.AdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.InAdditionalCombatPhaseComponent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.RedirectZoneChangeWith
import com.wingedsheep.sdk.scripting.ZoneChangeCause
import com.wingedsheep.sdk.scripting.ReplacementRiderTiming
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.evaluateWith

/**
 * Result of a zone change redirect check.
 *
 * @param destinationZone The (possibly redirected) destination zone
 * @param additionalEffect An optional effect to execute when the redirect applies
 *        (e.g., TakeExtraTurnEffect from Ugin's Nexus)
 * @param effectControllerId The controller of the replacement effect source
 * @param effectSourceId The permanent that hosts the replacement effect. Passed to
 *        [ZoneMovementUtils.applyReplacementAdditionalEffect] as the rider's source — a "when you
 *        do" rider's reflexive trigger is sourced from it. May already be off the battlefield by
 *        then — the replacement applied while it was still there (CR 704.3).
 * @param linkSourceId When non-null (and [destinationZone] is [Zone.EXILE]), the redirected
 *        card should be linked to this source permanent's `LinkedExileComponent` after the move
 *        — set by a [RedirectZoneChange] with `linkToSource = true` (Valgavoth, Terror Eater).
 *        Each mover applies the link via [ZoneMovementUtils.linkExiledToSource].
 * @param libraryPlacement Where a redirect into [Zone.LIBRARY] puts the card, or null for the
 *        mover's own placement: [LibraryPlacement.Shuffled] for Darksteel Colossus / Progenitus,
 *        [LibraryPlacement.Bottom] for Nissa's Chosen. Read through [libraryPlacementFor].
 * @param reveal When true, the card is revealed as it is redirected (informational — the shuffle
 *        destination is otherwise hidden). Darksteel Colossus / Progenitus.
 * @param riderTiming Whether [additionalEffect] runs inline as part of the replacement or as a
 *        "when you do" reflexive trigger ([ReplacementRiderTiming]).
 */
data class ZoneChangeRedirectResult(
    val destinationZone: Zone,
    val additionalEffect: com.wingedsheep.sdk.scripting.effects.Effect? = null,
    val effectControllerId: EntityId? = null,
    val effectSourceId: EntityId? = null,
    val linkSourceId: EntityId? = null,
    val libraryPlacement: LibraryPlacement? = null,
    val reveal: Boolean = false,
    val riderTiming: ReplacementRiderTiming = ReplacementRiderTiming.WITH_REPLACEMENT,
    /**
     * An optional replacement ("you may … instead") that applies but has no answer yet: this
     * result reads it as declined, and the mover records the question
     * ([com.wingedsheep.engine.replacement.OptionalReplacements.note]) so the action is asked and
     * replayed.
     */
    val unaskedOptional: com.wingedsheep.engine.replacement.OptionalReplacementQuestion? = null,
    /** This redirect is an optional replacement its chooser accepted. */
    val acceptedOptional: Boolean = false,
    /** Counters the card enters the battlefield with because of this redirect (Dodecapod). */
    val counters: Map<com.wingedsheep.sdk.core.CounterType, Int> = emptyMap()
) {
    /** The redirect's library placement when it sends the card to [zone]'s library, else null. */
    fun libraryPlacementFor(zone: Zone): LibraryPlacement? =
        libraryPlacement?.takeIf { zone == Zone.LIBRARY && destinationZone == Zone.LIBRARY }

    companion object {
        /** The engine placement a [RedirectZoneChange.placement] names (null = the mover's own). */
        fun libraryPlacementOf(placement: com.wingedsheep.sdk.scripting.effects.ZonePlacement): LibraryPlacement? =
            when (placement) {
                com.wingedsheep.sdk.scripting.effects.ZonePlacement.Bottom -> LibraryPlacement.Bottom
                com.wingedsheep.sdk.scripting.effects.ZonePlacement.Shuffled -> LibraryPlacement.Shuffled
                com.wingedsheep.sdk.scripting.effects.ZonePlacement.Default -> null
                // Rejected by RedirectZoneChange's init; listed so a new value can't silently mean "top".
                com.wingedsheep.sdk.scripting.effects.ZonePlacement.Top,
                com.wingedsheep.sdk.scripting.effects.ZonePlacement.Tapped,
                com.wingedsheep.sdk.scripting.effects.ZonePlacement.TappedAndAttacking ->
                    error("RedirectZoneChange cannot place a card $placement")
            }
    }
}

/**
 * Utility functions for zone transitions: moving permanents between zones,
 * destroying permanents, and cleaning up battlefield state.
 *
 * Handles combat reference cleanup, attachment cleanup, floating effect removal,
 * component stripping, zone change redirection, and regeneration.
 */
object ZoneMovementUtils {

    /**
     * Destinations that the commander zone-change replacement can intercept (CR 903.9).
     * Battlefield, stack, and command itself are intentionally excluded — commanders enter
     * the battlefield like any other permanent, can sit on the stack while resolving, and
     * "moving to the command zone" while already there is a no-op.
     */
    private val COMMANDER_DIVERT_DESTINATIONS = setOf(
        Zone.GRAVEYARD,
        Zone.EXILE,
        Zone.HAND,
        Zone.LIBRARY,
    )

    /**
     * Apply Saga entry setup to an entity entering the battlefield (CR 714.3a / 714.3b): adds the
     * [SagaComponent] with the entry chapters marked as triggered and the entry lore counter(s).
     *
     * Idempotent per battlefield stint — a Saga that already carries a [SagaComponent] (stripped
     * whenever it leaves the battlefield) is left alone. That lets every token-placement path defer
     * this to the as-enters choice resumer when it pauses for a choice (a read-ahead Saga's lore
     * count is that choice) while entries that placed the counters before pausing aren't doubled.
     *
     * [replacementSourceState] is the board before the entry, when others enter at the same time: only
     * what was there changes how many counters it enters with, or forbids them (CR 614.4, 614.12).
     *
     * @return Pair of (updated state, list of events to emit) — empty events if not a Saga
     */
    fun applySagaEntryIfNeeded(
        state: GameState,
        entityId: EntityId,
        predicateEvaluator: PredicateEvaluator,
        counterTotals: MutableMap<CounterType, Int>? = null,
        replacementSourceState: GameState? = null,
    ): Pair<GameState, List<EngineGameEvent>> {
        val container = state.getEntity(entityId) ?: return state to emptyList()
        val cardComponent = container.get<CardComponent>() ?: return state to emptyList()
        if (!cardComponent.typeLine.isSaga) return state to emptyList()
        if (counterTotals != null && container.has<FaceDownComponent>()) return state to emptyList()
        if (container.has<SagaComponent>()) return state to emptyList()

        val current = container.get<CountersComponent>() ?: CountersComponent()
        val loreCount = sagaEntryLoreCount(container)
        if (counterTotals != null) {
            // The collected entry counters are placed (and modified) later, as one placement per
            // kind; the chapters marked here follow the unmodified count.
            val sagaComponent = SagaComponent(triggeredChapters = (1..loreCount).toSet())
            counterTotals[CounterType.LORE] = (counterTotals[CounterType.LORE] ?: 0) + loreCount
            return state.updateEntity(entityId) { it.with(sagaComponent) } to emptyList()
        }
        // Counters it's given as it enters (CR 122.6): the placement replacements apply — the
        // totals branch above gets them when the collected entry counters are placed.
        // CR 122.6a — the entering Saga's controller puts its entry counters on it.
        val placerId = state.projectedState.getController(entityId)
        val placed = ReplacementEffectUtils.applyCounterPlacementModifiers(
            EntersWithReplacements.prospectiveEntryView(state, entityId, replacementSourceState), entityId, CounterType.LORE, loreCount,
            placerId = placerId, predicateEvaluator = predicateEvaluator,
            replacementSourceState = replacementSourceState, byEffect = true
        )
        // The chapters the entry reaches follow what was actually put on it.
        val sagaComponent = SagaComponent(triggeredChapters = (1..placed).toSet())
        if (placed <= 0) return state.updateEntity(entityId) { it.with(sagaComponent) } to emptyList()
        val newState = state.updateEntity(entityId) { c ->
            c.with(sagaComponent)
                .with(current.withAdded(CounterType.LORE, placed))
        }.let { DamageUtils.markCounterOnControlledPermanent(it, entityId, CounterType.LORE, entering = true) }
        return newState to listOf(CountersAddedEvent(entityId, CounterType.LORE, placed, cardComponent.name, placedBy = placerId))
    }

    /**
     * How many lore counters a Saga enters with: one (CR 714.3a), or — for a Saga with read ahead —
     * the number chosen as it entered (CR 714.3b), recorded by its `EntersWithChoice(NUMBER)` in the
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.CHOSEN_NUMBER] slot before this runs — on every entry
     * route: a cast, an effect's put-onto-the-battlefield (asked before entry), or a token or copy
     * (asked on arrival, with the counters placed by the choice resumer). A read-ahead Saga whose
     * choice couldn't be recorded falls back to one.
     *
     * Read ahead may be printed or granted ("Sagas you control have read ahead" — the choice is then
     * synthesized by [com.wingedsheep.engine.mechanics.ReadAheadSynthesis]); either way it is the only
     * NUMBER choice a Saga makes, so a recorded number is what this reads, not the keyword — a
     * granted keyword isn't on the entering object's [CardComponent].
     */
    fun sagaEntryLoreCount(container: ComponentContainer): Int {
        return container.numberChoice(com.wingedsheep.sdk.scripting.ChoiceSlot.CHOSEN_NUMBER)
            ?.coerceAtLeast(1) ?: 1
    }

    /**
     * Apply the *intrinsic* enters-with-counters ability of an entity entering the battlefield —
     * a planeswalker's loyalty (CR 306.5b) or a battle's defense (CR 310.4b). Both are worded the
     * same way ("this permanent enters with a number of X counters on it equal to its printed X
     * number") and both are replacement effects (CR 614.1c), so they apply to *every* way the
     * permanent enters, not just a resolving spell. Without this, a planeswalker or battle put onto
     * the battlefield from any non-stack zone (returned by an O-Ring style "until this leaves"
     * exile, reanimated, tutored straight into play) would enter with 0 counters and be put into
     * its owner's graveyard by state-based actions (CR 704.5i / 704.5v/w) the moment it arrived.
     *
     * Called from both battlefield-entry pipelines, exactly like [applySagaEntryIfNeeded]:
     * [ZoneTransitionService.moveToZone] for every zone-change entry, and the ad-hoc
     * [BattlefieldEntry.place] token-minting paths for a token copy (printed loyalty and printed
     * defense are copiable values per CR 707.2, so the token has one to place). The cast pipeline
     * reaches the same counters through [EntersWithReplacements.placeEntryCounters] while the
     * permanent is still on the stack (see
     * [com.wingedsheep.engine.mechanics.stack.StackResolver]), so no entry gets them twice.
     *
     * A copy exception's "its starting loyalty is N" ([CardComponent.startingLoyaltyOverride]) wins
     * over the printed loyalty. Otherwise the number is read from the *current* [CardComponent]'s definition, so a double-faced card
     * returning transformed onto its planeswalker back face gets the back face's printed loyalty
     * (its `cardDefinitionId` has already been flipped by then).
     *
     * Face-down entries are skipped: a face-down permanent is a nameless 2/2 creature with no
     * printed loyalty or defense (CR 708.2a). The check lives here rather than at the call sites so
     * every caller inherits it.
     *
     * Routed through [EntersWithReplacements.placeEntryCounters] so counter-placement modifiers
     * (Doubling Season, Vorinclex, Pir) and the "a counter was placed this turn" tracker behave
     * exactly as they do for a printed "enters with counters".
     *
     * [replacementSourceState]: see [applySagaEntryIfNeeded].
     *
     * @return Pair of (updated state, events to emit) — empty events if the permanent has no
     *   intrinsic entry counters
     */
    fun applyIntrinsicEntryCountersIfNeeded(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        counterTotals: MutableMap<CounterType, Int>? = null,
        replacementSourceState: GameState? = null,
    ): Pair<GameState, List<EngineGameEvent>> {
        val container = state.getEntity(entityId) ?: return state to emptyList()
        if (container.has<FaceDownComponent>()) return state to emptyList()
        val cardComponent = container.get<CardComponent>() ?: return state to emptyList()
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
        val (counterType, amount) = when {
            cardComponent.isPlaneswalker ->
                CounterType.LOYALTY to (cardComponent.startingLoyaltyOverride ?: cardDef?.startingLoyalty)
            cardComponent.isBattle ->
                com.wingedsheep.engine.mechanics.battle.Battles.DEFENSE_COUNTER to cardDef?.startingDefense
            else -> return state to emptyList()
        }
        if (amount == null) return state to emptyList()
        if (counterTotals != null) {
            counterTotals[counterType] = (counterTotals[counterType] ?: 0) + amount
            return state to emptyList()
        }

        return EntersWithReplacements.placeEntryCounters(
            state, entityId, counterType, amount, controllerId, cardComponent.name,
            predicateEvaluator = predicateEvaluator, replacementSourceState = replacementSourceState
        )
    }

    /**
     * Remove an entity from every battlefield permanent's [LinkedExileComponent].
     * Called when a card leaves the exile zone (cast, returned, blinked, etc.) so the
     * granter (e.g. Maralen, Fae Ascendant) no longer treats the now-departed card as
     * eligible for its linked-exile permission. Granters whose own LTB triggers consume
     * the link directly are unaffected — they leave the battlefield first, taking the
     * component with them.
     */
    fun unlinkFromAllLinkedExiles(state: GameState, leavingEntityId: EntityId): GameState {
        var newState = state
        for (entityId in state.abilitySources()) {
            val container = newState.getEntity(entityId) ?: continue
            val linked = container.get<LinkedExileComponent>() ?: continue
            if (leavingEntityId !in linked.exiledIds) continue
            val remaining = linked.exiledIds.filter { it != leavingEntityId }
            newState = newState.updateEntity(entityId) { c ->
                c.with(LinkedExileComponent(remaining))
            }
        }
        return newState
    }

    /**
     * Append [exiledId] to [sourceId]'s [LinkedExileComponent]. Called by zone movers after a
     * [RedirectZoneChange] with `linkToSource = true` sends a card to exile (Valgavoth, Terror
     * Eater), so the source can later reference — and grant casting/playing of — the cards it
     * exiled. No-op if the source has left the battlefield, or the card is already linked.
     */
    fun linkExiledToSource(state: GameState, exiledId: EntityId, sourceId: EntityId): GameState {
        val container = state.getEntity(sourceId) ?: return state
        val existing = container.get<LinkedExileComponent>()?.exiledIds ?: emptyList()
        if (exiledId in existing) return state
        return state.updateEntity(sourceId) { c ->
            c.with(LinkedExileComponent(existing + exiledId))
        }
    }

    /**
     * Clean up combat references to a leaving entity on other creatures.
     * When a blocker leaves the battlefield, remove it from each attacker's
     * BlockedComponent.blockerIds and DamageAssignmentOrderComponent.orderedBlockers.
     * When an attacker leaves the battlefield, remove it from each blocker's
     * BlockingComponent.blockedAttackerIds and AttackerOrderComponent.orderedAttackers.
     */
    fun cleanupCombatReferences(state: GameState, leavingEntityId: EntityId): GameState {
        val container = state.getEntity(leavingEntityId) ?: return state
        var newState = state

        // If leaving entity is a blocker, clean up attackers' references to it
        val blockingComponent = container.get<BlockingComponent>()
        if (blockingComponent != null) {
            for (attackerId in blockingComponent.blockedAttackerIds) {
                newState = newState.updateEntity(attackerId) { attackerContainer ->
                    var updated = attackerContainer
                    val blocked = updated.get<BlockedComponent>()
                    if (blocked != null) {
                        updated = updated.with(BlockedComponent(blocked.blockerIds.filter { it != leavingEntityId }))
                    }
                    val order = updated.get<DamageAssignmentOrderComponent>()
                    if (order != null) {
                        updated = updated.with(DamageAssignmentOrderComponent(order.orderedBlockers.filter { it != leavingEntityId }))
                    }
                    updated
                }
            }
        }

        // If leaving entity is an attacker, clean up blockers' references to it
        val attackingComponent = container.get<AttackingComponent>()
        if (attackingComponent != null) {
            for ((entityId, components) in newState.entities) {
                val blocking = components.get<BlockingComponent>() ?: continue
                if (leavingEntityId in blocking.blockedAttackerIds) {
                    newState = newState.updateEntity(entityId) { blockerContainer ->
                        var updated = blockerContainer
                        val updatedBlocking = updated.get<BlockingComponent>()
                        if (updatedBlocking != null) {
                            // The blocker stays a blocking creature even once every attacker it
                            // blocked is gone: only the blocker's *own* removal from combat ends
                            // that (CR 509.1g). It just assigns no combat damage (CR 510.1d).
                            updated = updated.with(BlockingComponent(updatedBlocking.blockedAttackerIds - leavingEntityId))
                        }
                        val attackerOrder = updated.get<AttackerOrderComponent>()
                        if (attackerOrder != null) {
                            updated = updated.with(AttackerOrderComponent(attackerOrder.orderedAttackers.filter { it != leavingEntityId }))
                        }
                        updated
                    }
                }
            }
        }

        return newState
    }

    /**
     * Remove floating effects targeting an entity that is leaving the battlefield.
     * Per MTG Rule 400.7, a card that changes zones becomes a new object with no
     * memory of its previous existence — all floating effects targeting it should be removed.
     *
     * For effects that target multiple entities, the leaving entity is removed from
     * affectedEntities but the effect is kept alive for the remaining targets.
     * Effects that exclusively target the leaving entity are removed entirely.
     *
     * An effect or a granted ability that lasts while [entityId] itself stays on the battlefield, or
     * under someone's control, ends here too, so the same card returning at once can't revive it
     * (CR 611.2b). A control effect only loses its source, so that `EndedDurationExpiryCheck` ends it
     * and reports the change of controller.
     */
    fun removeFloatingEffectsTargeting(before: GameState, entityId: EntityId): GameState {
        val state = withoutGrantsKeyedTo(before, entityId)
        val updatedEffects = state.floatingEffects.mapNotNull { kept ->
            val sourceLeft = kept.sourceId == entityId && kept.duration.isSourceKeyed()
            if (sourceLeft && kept.effect.layer != Layer.CONTROL) return@mapNotNull null
            val original = if (sourceLeft) kept.copy(sourceId = null) else kept
            val floatingEffect = unpinIdentityTests(original, entityId)
            val modification = floatingEffect.effect.modification
            // The named attacker is a permanent reference too: a returned card is a new object.
            val namedAttacker = when (modification) {
                is SerializableModification.MustBlockSpecificAttacker -> modification.attackerId
                is SerializableModification.CantBlockSpecificAttacker -> modification.attackerId
                else -> null
            }
            if (namedAttacker == entityId) return@mapNotNull null
            // A group's pinned "other than that creature" names that object only: returned, it is a
            // new object the group covers again (Mark for Death's target blinked back can't block).
            val group = floatingEffect.effect.dynamicGroupFilter
            if (group != null && entityId in group.excludedEntities) {
                return@mapNotNull floatingEffect.copy(
                    effect = floatingEffect.effect.copy(
                        dynamicGroupFilter = group.copy(excludedEntities = group.excludedEntities - entityId)
                    )
                )
            }
            if (entityId !in floatingEffect.effect.affectedEntities) {
                floatingEffect
            } else {
                val remaining = floatingEffect.effect.affectedEntities - entityId
                // Damage from an ability on the stack still comes from the departed source.
                // Drop the badge, keeping the shield keyed to the old object until it expires.
                if (remaining.isEmpty() && modification !is SerializableModification.PreventAllDamageDealtBy) {
                    null // Remove entirely — this effect only targeted the leaving entity
                } else {
                    floatingEffect.copy(
                        effect = floatingEffect.effect.copy(affectedEntities = remaining)
                    )
                }
            }
        }
        return if (updatedEffects.size == state.floatingEffects.size &&
            updatedEffects.zip(state.floatingEffects).all { (a, b) -> a === b }) {
            state // No changes
        } else {
            state.copy(floatingEffects = updatedEffects)
        }
    }

    private fun withoutGrantsKeyedTo(state: GameState, sourceId: EntityId): GameState {
        fun ends(source: EntityId?, duration: Duration) = source == sourceId && duration.isSourceKeyed()
        if (state.grantedStaticAbilities.none { ends(it.sourceId, it.duration) } &&
            state.grantedTriggeredAbilities.none { ends(it.sourceId, it.duration) } &&
            state.grantedActivatedAbilities.none { ends(it.sourceId, it.duration) }
        ) return state
        return state.copy(
            grantedStaticAbilities = state.grantedStaticAbilities.filterNot { ends(it.sourceId, it.duration) },
            grantedTriggeredAbilities = state.grantedTriggeredAbilities.filterNot { ends(it.sourceId, it.duration) },
            grantedActivatedAbilities = state.grantedActivatedAbilities.filterNot { ends(it.sourceId, it.duration) },
        )
    }

    /** A chosen attacker that leaves and returns is a different object even before combat begins. */
    fun unpinCombatRestrictions(state: GameState, entityId: EntityId): GameState {
        val player = state.activePlayerId ?: return state
        val holder = state.getEntity(player) ?: return state
        val current = holder.get<InAdditionalCombatPhaseComponent>()?.attackerRestriction
        val pending = holder.get<AdditionalPhasesComponent>()
        if (current == null && pending == null) return state
        return state.updateEntity(player) { c ->
            var updated = c
            if (current != null) updated = updated.with(InAdditionalCombatPhaseComponent(
                ResolutionFilterBaker.unpin(current, entityId)))
            if (pending != null) updated = updated.with(pending.copy(phases = pending.phases.map { phase ->
                phase.copy(attackerRestriction = phase.attackerRestriction?.let { ResolutionFilterBaker.unpin(it, entityId) })
            }))
            updated
        }
    }

    /**
     * A player-held targeting lock pinned to the leaving object at resolution — Vines of
     * Vastwood's "spells and abilities your opponents control can't target that creature this
     * turn" — or permission (Autumn Willow's "can be the target … as though it didn't have shroud")
     * names that object only (CR 400.7): returned, it is a new object the grant never saw.
     * A grant whose filter can now match nothing is dropped, so it stops showing on its holder.
     */
    fun unpinPlayerTargetLocks(state: GameState, entityId: EntityId): GameState {
        if (state.grantedStaticAbilities.none {
                it.ability is CardsInZonesCantBeTargeted || it.ability is SuppressTargetingKeywordForGroup
            }) return state
        var changed = false
        val updated = state.grantedStaticAbilities.mapNotNull { grant ->
            if (grant.entityId !in state.turnOrder) return@mapNotNull grant
            val held = grant.ability
            val old = when (held) {
                is CardsInZonesCantBeTargeted -> held.filter
                is SuppressTargetingKeywordForGroup -> held.filter.baseFilter
                else -> return@mapNotNull grant
            }
            val filter = ResolutionFilterBaker.unpin(old, entityId)
            if (filter == old) return@mapNotNull grant
            changed = true
            if (filter.statePredicates.any { it == StatePredicate.Or(emptyList()) }) null
            else grant.copy(ability = when (held) {
                is CardsInZonesCantBeTargeted -> held.copy(filter = filter)
                is SuppressTargetingKeywordForGroup -> held.copy(filter = held.filter.copy(baseFilter = filter))
                else -> held
            })
        }
        return if (changed) state.copy(grantedStaticAbilities = updated) else state
    }

    /**
     * A lasting filter's identity test pinned to the leaving object at resolution
     * ([ResolutionFilterBaker.unpin]) — Terrifying Presence's "creatures other than target
     * creature" shield, an `otherThan(target)` group restriction — names that object only.
     */
    private fun unpinIdentityTests(effect: ActiveFloatingEffect, entityId: EntityId): ActiveFloatingEffect {
        fun unpin(filter: GameObjectFilter) = ResolutionFilterBaker.unpin(filter, entityId)
        val group = effect.effect.dynamicGroupFilter
        val newGroup = group?.let { g -> unpin(g.baseFilter).let { if (it == g.baseFilter) g else g.copy(baseFilter = it) } }
        val modification = when (val m = effect.effect.modification) {
            is SerializableModification.PreventCombatDamageFromGroup -> m.copy(filter = unpin(m.filter))
            is SerializableModification.PreventAllDamageFromGroup -> m.copy(filter = unpin(m.filter))
            is SerializableModification.PreventNextDamageFromMatching -> m.copy(filter = unpin(m.filter))
            is SerializableModification.PreventAllDamageTo -> m.copy(sourceFilter = m.sourceFilter?.let(::unpin))
            is SerializableModification.PreventAllDamageToGroup -> m.copy(sourceFilter = m.sourceFilter?.let(::unpin))
            else -> m
        }
        if (newGroup === group && modification == effect.effect.modification) return effect
        return effect.copy(effect = effect.effect.copy(dynamicGroupFilter = newGroup, modification = modification))
    }

    /**
     * Clean up the reverse attachment link (AttachmentsComponent) on the permanent
     * that this entity was attached to. Called when an aura or equipment leaves the battlefield.
     */
    fun cleanupReverseAttachmentLink(state: GameState, entityId: EntityId): GameState {
        val attachedTo = state.getEntity(entityId)?.get<AttachedToComponent>() ?: return state
        // A token host has already ceased to exist (CR 704.5d); updating it would mint an empty entity.
        if (state.getEntity(attachedTo.targetId) == null) return state
        return state.updateEntity(attachedTo.targetId) { container ->
            val attachments = container.get<AttachmentsComponent>()
            if (attachments != null) {
                val updatedIds = attachments.attachedIds.filter { it != entityId }
                if (updatedIds.isEmpty()) {
                    container.without<AttachmentsComponent>()
                } else {
                    container.with(AttachmentsComponent(updatedIds))
                }
            } else {
                container
            }
        }
    }

    /**
     * Break an attachment: clear the attachment's [AttachedToComponent], drop it from the host's
     * [AttachmentsComponent], and report the [PermanentUnattachedEvent] that drives "becomes
     * unattached" triggers (CR 701.3d).
     *
     * The single chokepoint for *staying-on-the-battlefield* unattaches — the explicit unattach
     * effect, the CR 704.5m/n state-based unattach, and re-equipping onto a different host all go
     * through it, so none of them can silently skip the event. (The attachment leaving the
     * battlefield is the fourth path; it lives in [ZoneTransitionService], which must emit the
     * event *before* [stripBattlefieldComponents] erases the link.)
     *
     * A no-op returning no events when the attachment isn't attached to anything, so callers can
     * invoke it unconditionally — an already-detached attachment emitted its event when it actually
     * came off, and must not emit a second one.
     */
    fun unattachEmittingEvent(
        state: GameState,
        attachmentId: EntityId,
    ): Pair<GameState, List<EngineGameEvent>> {
        val container = state.getEntity(attachmentId) ?: return state to emptyList()
        val formerHostId = container.get<AttachedToComponent>()?.targetId
            ?: return state to emptyList()

        val formerHost = attachedHostObject(state, attachmentId)
        var newState = cleanupReverseAttachmentLink(state, attachmentId)
        newState = newState.updateEntity(attachmentId) { c -> c.without<AttachedToComponent>() }
        newState = com.wingedsheep.engine.mechanics.BestowCasts.end(newState, attachmentId)

        return newState to listOf(
            com.wingedsheep.engine.core.PermanentUnattachedEvent(
                attachmentId = attachmentId,
                attachmentName = container.get<CardComponent>()?.name ?: "",
                attachedToId = formerHostId,
                formerHost = formerHost,
                // Read before the detach so a control-changing effect on the attachment is honored;
                // falls back to the owner for an attachment already off the battlefield.
                controllerId = state.controllerOf(attachmentId)
                    ?: container.get<CardComponent>()?.ownerId
                    ?: formerHostId,
            )
        )
    }

    /**
     * The object [attachmentId] is attached to. A host that has left may already be back under the
     * same id as a new object (CR 400.7), so the one recorded as it left wins over the live read.
     */
    fun attachedHostObject(state: GameState, attachmentId: EntityId): com.wingedsheep.engine.state.ObjectRef? {
        val attachment = state.getEntity(attachmentId) ?: return null
        val hostId = attachment.get<AttachedToComponent>()?.targetId ?: return null
        val departed = attachment.get<AttachmentHostLeftComponent>()?.takeIf { it.lastKnownHostId == hostId }
        return departed?.hostSnapshot?.objectRef ?: state.objectRef(hostId)
    }

    /**
     * Mark every Aura/Equipment attached to a permanent that is leaving the battlefield so the
     * unattached-permanents state-based action ([UnattachedAurasCheck]) detaches/graveyards it
     * afterwards (CR 400.7 new object; 704.5n unattaches Equipment, 704.5m graveyards Auras).
     *
     * The host's EntityId is reused across a blink (exile → battlefield round-trip via
     * [ZoneTransitionService.moveToZone]), so the SBA's "host no longer on the battlefield" check is
     * defeated when a same-id object returns. This records the leave directly on each attachment
     * instead of relying on the host's id being absent. The attachment's [AttachedToComponent] is
     * deliberately left intact so the live `aurasByTarget` index still surfaces ATTACHED-binding
     * "when equipped creature dies/leaves" triggers (e.g. Forebears Blade) during detection.
     */
    fun markAttachmentsHostLeft(
        state: GameState,
        leavingHostId: EntityId,
        hostSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    ): GameState {
        val attachedIds = state.getEntity(leavingHostId)
            ?.get<AttachmentsComponent>()?.attachedIds ?: return state
        var newState = state
        for (attachmentId in attachedIds) {
            val attachment = newState.getEntity(attachmentId) ?: continue
            // Only mark things still pointing at this host; an attachment already re-pointed or
            // detached by an earlier step in the same batch must not be dragged off.
            if (attachment.get<AttachedToComponent>()?.targetId != leavingHostId) continue
            newState = newState.updateEntity(attachmentId) { c ->
                c.with(AttachmentHostLeftComponent(leavingHostId, hostSnapshot))
            }
            // Bestow ends as the host leaves, before the next instruction can inspect creature
            // characteristics. Keep the attachment link for leave-trigger detection until the SBA.
            if (!attachment.has<com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent>()) {
                newState = com.wingedsheep.engine.mechanics.BestowCasts.end(newState, attachmentId)
            }
        }
        return newState
    }

    /**
     * Strip all battlefield-specific components from an entity leaving the battlefield.
     * Per MTG Rule 400.7, when an object changes zones it becomes a new object with no
     * memory of its previous existence. This removes all transient battlefield state:
     * tapped, damage, counters, summoning sickness, combat state, attachments, etc.
     */
    fun stripBattlefieldComponents(container: ComponentContainer): ComponentContainer {
        // "As this enters, it becomes …" choices were baked into the card's copiable values; the
        // card that leaves is its printed self again (CR 400.7). Runs after the copy revert: when
        // both snapshots exist, this one is the older.
        val unbaked = com.wingedsheep.engine.state.components.identity.EntryCharacteristicsBaking.unbake(container)
        // A prototyped permanent is its normal-sized card again off the battlefield (CR 718.4).
        return com.wingedsheep.engine.mechanics.PrototypeCasts.restore(unbaked)
            // Identity
            .without<ControllerComponent>()
            .without<TextReplacementComponent>()
            .without<FaceDownComponent>()
            .without<com.wingedsheep.engine.state.components.identity.FaceDownModeComponent>()
            .without<MorphDataComponent>()
            .without<com.wingedsheep.engine.state.components.identity.TurnsFaceUpInsteadComponent>()
            .without<RevealedToComponent>()
            // Copy effects on permanents end when the object leaves the battlefield
            // (CR 400.7 / 707.2). ZoneTransitionService restores the printed
            // CardComponent before this strip runs.
            .without<com.wingedsheep.engine.state.components.identity.CopyOfComponent>()
            .without<com.wingedsheep.engine.state.components.identity.CopyHistoryComponent>()
            // …and so do the markers that would have reverted a temporary copy later: the card is
            // already its printed self, and a new object must not inherit a stale revert.
            .without<com.wingedsheep.engine.state.components.identity.RevertCopyAtEndOfTurnComponent>()
            .without<com.wingedsheep.engine.state.components.identity.RevertCopyAtNextEndStepComponent>()
            .without<com.wingedsheep.engine.state.components.identity.RevertCopyWhenTurnedFaceDownComponent>()
            .without<com.wingedsheep.engine.state.components.identity.RevertCopyAtYourNextTurnComponent>()
            .without<com.wingedsheep.engine.state.components.identity.CopyWhileAttachedComponent>()
            // The Ring-bearer designation is tied to the permanent; a permanent that leaves the
            // battlefield stops being the Ring-bearer (CR 701.54e), and the object that returns is
            // a new object (CR 400.7) that must not inherit the designation (e.g. a blinked
            // Ring-bearer via Meneldor, Swift Savior).
            .without<com.wingedsheep.engine.state.components.identity.RingBearerComponent>()
            // Battlefield
            .without<TappedComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.PendingTransformAttachComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.PendingTransformCopyComponent>()
            .without<SummoningSicknessComponent>()
            .without<CastFromHandComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.CastFromGraveyardComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.CastFromLibraryComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.EnteredFromZoneComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.CastFromExileComponent>()
            .without<WarpedComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.DashedComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.BlitzedComponent>()
            .without<EvokedComponent>()
            // Cast-time choices (DynamicAmount.CastX / CastChoice, chosen color/type/mode, kicked)
            // are forgotten when the object changes zones (CR 400.7). The cast X is captured as
            // last-known info on the leave ZoneChangeEvent so dies/leaves triggers can still read it.
            .without<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.NotedOpponentComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.CastForImpendingComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.SuspendedComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.ParadigmComponent>()
            // Note: CastRecordComponent is NOT stripped here — it needs to persist
            // for intervening-if checks on mana-spent-gated triggers that may still
            // be on the stack when the permanent leaves the battlefield (e.g., evoke).
            .without<DamageComponent>()
            .without<DamageDealtToCreaturesThisTurnComponent>()
            .without<WasDealtDamageThisTurnComponent>()
            .without<HasDealtDamageComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.DamageDealtThisTurnComponent>()
            // Per-turn activation and resolution tallies and "was activated this turn" belong to this
            // object; one that leaves and returns is a new object with fresh tallies (CR 400.7).
            .without<com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.AbilityResolutionCountThisTurnComponent>()
            // "Each time it has attacked this turn" counts this object's attacks only (CR 400.7).
            .without<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()
            // "Attacks during its controller's next combat phase" binds this object only (CR 400.7).
            .without<com.wingedsheep.engine.state.components.combat.MustAttackNextCombatComponent>()
            .without<com.wingedsheep.engine.state.components.combat.MustAttackNextTurnComponent>()
            // So do "attacks this turn if able" marks, directed (encore) or not.
            .without<com.wingedsheep.engine.state.components.combat.MustAttackThisTurnComponent>()
            .without<com.wingedsheep.engine.state.components.combat.MustAttackDefendersThisTurnComponent>()
            // Exert (CR 701.43a) is a fact about the old object; a new one is unexerted.
            .without<com.wingedsheep.engine.state.components.battlefield.ExertedComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.ExertedThisTurnComponent>()
            // The number chosen as it entered (Nameless Race) belongs to *this* object; one
            // that leaves and returns chooses afresh as it enters (CR 400.7).
            .without<com.wingedsheep.engine.state.components.battlefield.EnteredWithValueComponent>()
            // So does how many it devoured as it entered (CR 702.82b).
            .without<com.wingedsheep.engine.state.components.battlefield.DevouredComponent>()
            // Likewise the accumulating "dealt damage to these players/planeswalkers this
            // game" memory (The Fallen): what comes back is a new object (CR 400.7).
            // ZoneTransitionService re-attaches it off the battlefield as last-known info.
            .without<com.wingedsheep.engine.state.components.battlefield.DealtDamageToThisGameComponent>()
            // A permanent that leaves and returns is a new object (CR 400.7) that has never become
            // tapped, so its "first time tapped this turn" window starts over.
            .without<HasBecomeTappedComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.EntryTapStateComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.UntapCountComponent>()
            .without<CountersComponent>()
            // A battle's protector is a designation on the battlefield object (CR 310.9); the
            // object that leaves takes it with it, and one that comes back is a new object
            // (CR 400.7) whose protector is chosen afresh by the CR 704.5x state-based action.
            .without<com.wingedsheep.engine.state.components.battlefield.ProtectorComponent>()
            // "Activate only once" memory (CR 702.177 Exhaust, and any `ActivationRestriction.Once`
            // ability) is tracked per object. A permanent that leaves and re-enters the battlefield
            // is a new object with no memory (CR 400.7 / 403.4), so the once-ever record must reset —
            // otherwise a blinked/bounced-and-recast exhaust permanent could never use its ability
            // again. Mirrors the documented intent of the sibling "ever" trackers.
            .without<AbilityActivatedEverComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.ChosenModesEverComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.ChosenModesThisTurnComponent>()
            .without<AttachedToComponent>()
            .without<AttachmentsComponent>()
            // A creature that leaves the battlefield becomes unpaired (CR 702.95e), and the object
            // that comes back is a new one (CR 400.7) that must not inherit a stale partner id.
            // This strips the *leaving* half; SoulbondPairingCheck unpairs the half left behind.
            .without<com.wingedsheep.engine.state.components.battlefield.PairedComponent>()
            // A blink returns a new object (CR 400.7); it must not carry a stale "host left" marker
            // from a prior attachment, and an Equipment that itself re-enters starts unmarked.
            .without<AttachmentHostLeftComponent>()
            // An enchant ability the Aura gained on the battlefield (Animate Dead) belongs to that
            // object; the card that leaves has its printed enchant ability again (CR 400.7).
            .without<com.wingedsheep.engine.state.components.battlefield.GainedEnchantRestrictionComponent>()
            .without<EnteredThisTurnComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.EnteredOnTurnComponent>()
            .without<ExileOnLeaveBattlefieldComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.EnteredViaAbilityComponent>()
            .without<SagaComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.SolvedComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.RenownedComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.MonstrousComponent>()
            // The prepared designation belongs to the permanent (CR 722.3a); the object that comes
            // back is a new one (CR 400.7) and must be free to become prepared again.
            .without<com.wingedsheep.engine.state.components.battlefield.PreparedComponent>()
            .without<ReplacementEffectSourceComponent>()
            .without<TimestampComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()
            // Rule 400.7: zone changes create a new object with no memory of prior existence.
            // Strip linked exile tracking so the new instance starts with no exiled cards.
            .without<LinkedExileComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.NotedExileComponent>()
            .without<com.wingedsheep.engine.state.components.battlefield.NotedManaComponent>()
            .without<MayCastFromLinkedExileUsedThisTurnComponent>()
            // Craft materials linked to the prior battlefield existence (CR 702.167c) — the
            // re-entering object is a new object, so it has no recorded materials. The
            // craft-return executor explicitly re-attaches this component on its own entry path.
            .without<CraftedFromExiledComponent>()
            // Combat
            .without<AttackingComponent>()
            .without<com.wingedsheep.engine.state.components.combat.BeingAttackedComponent>()
            .without<BlockingComponent>()
            .without<BlockedComponent>()
            // The block record of this combat belongs to the old object (CR 400.7): a creature
            // flickered mid-combat was never blocked by anything.
            .without<com.wingedsheep.engine.state.components.combat.CombatPartnersThisCombatComponent>()
            .without<DamageAssignmentComponent>()
            .without<DamageAssignmentOrderComponent>()
            .without<AttackerOrderComponent>()
            .without<FirstStrikeStepAssignerComponent>()
            .without<RequiresManualDamageAssignmentComponent>()
    }

    /**
     * Destroy a permanent (move to graveyard).
     *
     * @param state The current game state
     * @param entityId The entity to destroy
     * @param canRegenerate If false, regeneration shields are not checked (e.g. Wrath of God)
     * @return The execution result with updated state and events
     */
    fun destroyPermanent(
        zones: ZoneTransitionService,
        state: GameState,
        entityId: EntityId,
        canRegenerate: Boolean = true,
        /** Frozen look-back grants when this destruction is one of a simultaneous batch. */
        lookBackGrants: com.wingedsheep.engine.event.LookBackGrants? = null,
        /**
         * The player who controlled the spell or ability doing the destroying — recorded with the
         * destruction for "destroyed this turn by a spell or ability an opponent controlled" (see
         * [ZoneEntryOptions.destroyedBy]). Null when no spell or ability is behind it.
         */
        destroyedBy: EntityId? = null,
        /**
         * The state that decides whether it is indestructible and which other permanents replace its
         * destruction — for one of a simultaneous batch of destructions, the state before the batch
         * began: a lord destroyed with it still protects it.
         */
        lookupState: GameState = state
    ): EffectResult {
        val container = state.getEntity(entityId)
            ?: return EffectResult.error(state, "Entity not found: $entityId")

        container.get<CardComponent>()
            ?: return EffectResult.error(state, "Not a card: $entityId")

        // A phased-out permanent is treated as though it doesn't exist (CR 702.26b).
        if (container.has<com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent>()) {
            return EffectResult.success(state)
        }

        // Check for indestructible - indestructible permanents can't be destroyed
        if (lookupState.projectedState.hasKeyword(entityId, Keyword.INDESTRUCTIBLE)) {
            return EffectResult.success(state)
        }

        // CR 122.1c: "If this permanent would be destroyed as the result of an effect, instead
        // remove a shield counter from it." This is that destruction-by-effect chokepoint; the
        // lethal-damage state-based action deliberately does not consult shield counters (see
        // [consumeShieldCounter]).
        //
        // Checked before regeneration because CR 616.1 lets the permanent's controller order the
        // applicable replacement effects, and the shield counter is strictly the better one to spend
        // first: it costs no tap, doesn't remove the permanent from combat, doesn't clear marked
        // damage, survives "can't be regenerated", and leaves any regeneration shield banked for
        // later. It is *not* regeneration (per the official rulings) — hence its own branch rather
        // than a synthesized regeneration shield.
        consumeShieldCounter(state, entityId)?.let { (shieldedState, event) ->
            return EffectResult.success(shieldedState, listOf(event))
        }

        // Check for regeneration shields
        if (canRegenerate) {
            applyRegeneration(state, entityId, zones.predicateEvaluator, lookupState)?.let { return it }
        }

        // Check for remove-damage destruction shields (Pyramids). Independent of
        // `canRegenerate` — Pyramids' replacement isn't a regeneration ability and isn't
        // shut off by "can't be regenerated this turn" effects.
        val (damageShieldState, wasShielded) = applyRemoveDamageShields(state, entityId)
        if (wasShielded) {
            return applyRemoveDamageReplacement(damageShieldState, entityId)
        }

        // Umbra armor (CR 702.89a) — like Pyramids, not regeneration, so `canRegenerate` doesn't
        // gate it. The Aura it spends is destroyed by this same destruction, hence the flag passes on.
        findUmbraArmorAura(state, entityId, lookupState)?.let { auraId ->
            return applyUmbraArmor(zones, state, entityId, auraId, canRegenerate, lookupState)
        }

        // A printed "if <it> would be destroyed, instead …" (Crackling Emergence).
        findDestructionReplacement(lookupState, entityId, zones.predicateEvaluator)?.let { found ->
            return EffectResult.success(applyDestructionReplacement(state, entityId, found))
        }

        val result = zones.moveToZone(
            state, entityId, Zone.GRAVEYARD,
            ZoneEntryOptions(
                lookBackGrants = lookBackGrants, destroyedBy = destroyedBy,
                entryCounterReplacementState = lookupState.takeIf { it !== state }
            )
        )
        return EffectResult.success(result.state, result.events)
    }

    /**
     * True when [entityId] carries a live ExileOnDeath mark ("if it would die, exile it instead").
     * A granted-ability mark (Can't Stay Away) is live only while the creature still has that
     * ability in layer 6 — a later lose-all-abilities effect strips it; a "this turn" rider always is.
     */
    fun hasExileOnDeathMark(state: GameState, entityId: EntityId): Boolean =
        state.floatingEffects.any { effect ->
            val mod = effect.effect.modification
            mod is com.wingedsheep.engine.mechanics.layers.SerializableModification.ExileOnDeath &&
                entityId in effect.effect.affectedEntities &&
                (!mod.grantedAbility || state.projectedState.hasExileOnDeathAbility(entityId))
        }

    /**
     * Move a card from any zone to another zone.
     * Finds the card's current zone and moves it to the destination.
     *
     * @param state The current game state
     * @param entityId The entity to move
     * @param targetZone The destination zone type
     * @return The execution result with updated state and events
     */
    fun moveCardToZone(
        zones: ZoneTransitionService,
        state: GameState,
        entityId: EntityId,
        targetZone: Zone,
        options: ZoneEntryOptions = ZoneEntryOptions(),
    ): EffectResult {
        val container = state.getEntity(entityId)
            ?: return EffectResult.error(state, "Entity not found")

        container.get<CardComponent>()
            ?: return EffectResult.error(state, "Not a card")

        val result = zones.moveToZone(state, entityId, targetZone, options)
        return EffectResult.success(result.state, result.events)
    }

    /**
     * Check if a zone change to graveyard should be redirected to another zone
     * by a RedirectZoneChange replacement effect on the battlefield.
     *
     * For example, Anafenza, the Foremost exiles opponent's nontoken creature cards
     * instead of letting them go to the graveyard.
     *
     * @param state The current game state
     * @param entityId The entity about to change zones
     * @param fromZone The zone the entity is coming from (null if unknown)
     * @param toZone The intended destination zone
     * @return The redirect result with destination zone and any additional effects
     */
    /**
     * Whether the move currently in flight matches a replacement's [ZoneChangeCause] qualifier.
     *
     * [ZoneChangeCause.Any] is always satisfied. `DiscardedByOpponentEffect` reads the transient
     * [GameState.pendingDiscardCauseControllers] marker stamped by the discard sites and requires
     * both that a spell/ability caused this discard at all and that its controller is an opponent of
     * the discarding player (the card's owner — you only ever discard from your own hand). That
     * rules out the cleanup-step hand-size discard, your own costs, and your own Faithless Looting;
     * a discard paying an opponent's "unless" demand (ward, Perplex) carries that opponent.
     * `NotCycled` reads [GameState.pendingCyclingDiscardIds]: only the cycling-cost discard fails it.
     */
    private fun causeSatisfied(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        requiredCause: ZoneChangeCause
    ): Boolean = ZoneTransitionService.discardCauseMatches(
        state,
        requiredCause,
        causeControllerId = state.pendingDiscardCauseControllers[entityId],
        discardingPlayerId = container.get<CardComponent>()?.ownerId,
        asCyclingCost = entityId in state.pendingCyclingDiscardIds,
    )

    /**
     * The madness cost that applies (CR 702.35a) when *this particular move* is the discard the
     * madness replacement replaces, or null otherwise. A hand → graveyard move is a discard by
     * definition (CR 701.8a), so the from/to pair is the whole test.
     *
     * The cost may be printed on the card or granted by a battlefield permanent (Falkenrath
     * Gorger); [MadnessGrants] is the single place that decides which, so both readers here get
     * granted madness for free.
     *
     * Single home for the predicate: [checkZoneChangeRedirect] uses it to divert the move to exile,
     * and `ZoneTransitionService.moveToZone` uses the same call to recognise the diverted move
     * afterwards and stamp the exiled card. Two readers, one rule.
     */
    fun madnessDiscardExile(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        fromZone: Zone?,
        toZone: Zone,
        predicateEvaluator: PredicateEvaluator
    ): ManaCost? =
        if (fromZone == Zone.HAND && toZone == Zone.GRAVEYARD) {
            MadnessGrants.effectiveMadnessCost(state, entityId, container, predicateEvaluator = predicateEvaluator)
        } else {
            null
        }

    /**
     * Whether a replacement sends [entityId] somewhere else instead of onto the battlefield
     * (Containment Priest's "if a nontoken creature would enter and it wasn't cast, exile it
     * instead"). Movers ask before an entry prompt — an Aura host, an "as this enters" choice, an
     * enters-only-if-paid offer — that a card which never enters would have no use for.
     */
    fun entryRedirected(
        state: GameState,
        entityId: EntityId,
        fromZone: Zone?,
        controllerId: EntityId?,
        entryCopy: com.wingedsheep.engine.handlers.effects.copy.EntryCopyChoice?,
        cardRegistry: com.wingedsheep.engine.registry.CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        entersWith: com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics? = null
    ): Boolean = fromZone != Zone.BATTLEFIELD &&
        checkZoneChangeRedirect(
            state, entityId, fromZone, Zone.BATTLEFIELD, predicateEvaluator = predicateEvaluator,
            entryCopy = entryCopy, entryController = controllerId,
            entersAsCreature = {
                EntryCharacteristics.wouldBeCreature(
                    state, entityId, controllerId, entryCopy, faceDown = false, cardRegistry, predicateEvaluator,
                    entersWith
                )
            }
        ).destinationZone != Zone.BATTLEFIELD

    /**
     * Resolve the destination of a zone change after replacement effects.
     *
     * @param battlefieldSourceState The state whose battlefield is scanned for permanents that
     *        host a zone-change replacement ([ReplacementEffectSourceComponent]). Defaults to
     *        [state] and should stay that way for every event that happens on its own. It differs
     *        only for state-based actions: CR 704.3 performs all applicable SBAs *simultaneously
     *        as a single event*, so a shield permanent that is itself being destroyed in that same
     *        batch still shields the others (CR 614.1 — replacement effects apply as the event
     *        happens, and it hasn't happened yet). SBA callers therefore pass the state as it
     *        stood when the check pass began; without it, whichever creature the battlefield
     *        happened to iterate first would silently decide the outcome. The moving object's own
     *        replacements (finality counter, madness, commander, self-redirect) are still read off
     *        [state] — those travel with the card, not with a battlefield source.
     * @param entersAsCreature For a battlefield entry: whether the card would be a creature as it
     *        would exist on the battlefield ([EntryCharacteristics.wouldBeCreature], CR 614.12) —
     *        a manifested noncreature card is, a Heliod short of devotion isn't. Asked at most once,
     *        and only by a replacement that filters on creature-ness; null reads the printed type line.
     * @param frozenOwnGrants For a permanent leaving the battlefield as part of a simultaneous
     *        event moved one object at a time: the replacement effects other permanents granted it
     *        just before the event ([com.wingedsheep.engine.event.LookBackGrants.ownGrantedReplacements]).
     *        They are its abilities for this event even if their granter has already moved. Null
     *        reads them off [battlefieldSourceState].
     */
    fun checkZoneChangeRedirect(
        state: GameState,
        entityId: EntityId,
        fromZone: Zone?,
        toZone: Zone,
        battlefieldSourceState: GameState = state,
        predicateEvaluator: PredicateEvaluator,
        entersAsCreature: (() -> Boolean)? = null,
        frozenOwnGrants: List<com.wingedsheep.sdk.scripting.ReplacementEffect>? = null,
        entryCopy: com.wingedsheep.engine.handlers.effects.copy.EntryCopyChoice? = null,
        entryController: EntityId? = null,
        faceDownEntry: Boolean = false,
    ): ZoneChangeRedirectResult = com.wingedsheep.engine.replacement.CommanderReplacement.apply(
        state, entityId, fromZone,
        otherZoneChangeRedirect(
            state, entityId, fromZone, toZone, battlefieldSourceState, predicateEvaluator, entersAsCreature, frozenOwnGrants,
            entryCopy, entryController, faceDownEntry
        )
    )

    /** [checkZoneChangeRedirect] before the commander's own replacement (CR 903.9b), which comes last. */
    private fun otherZoneChangeRedirect(
        state: GameState,
        entityId: EntityId,
        fromZone: Zone?,
        toZone: Zone,
        battlefieldSourceState: GameState,
        predicateEvaluator: PredicateEvaluator,
        entersAsCreature: (() -> Boolean)?,
        frozenOwnGrants: List<com.wingedsheep.sdk.scripting.ReplacementEffect>?,
        entryCopy: com.wingedsheep.engine.handlers.effects.copy.EntryCopyChoice?,
        entryController: EntityId?,
        faceDownEntry: Boolean,
    ): ZoneChangeRedirectResult {
        val container = state.getEntity(entityId) ?: return ZoneChangeRedirectResult(toZone)
        val enteringIsCreature = entersAsCreature?.takeIf { toZone == Zone.BATTLEFIELD }?.let { lazy(it) }

        // A spell cast with flashback, aftermath or jump-start is exiled instead of going anywhere
        // else as it leaves the stack (CR 702.34a / 702.127a / 702.133a). Not on a permanent spell
        // resolving onto the battlefield: that resolution asks only the entry replacements below
        // (StackExitRider covers the exits that aren't a resolution).
        if (fromZone == Zone.STACK && toZone != Zone.BATTLEFIELD) {
            com.wingedsheep.engine.mechanics.stack.StackExitRider.overrideZone(container)
                ?.takeIf { it != toZone }
                ?.let { return ZoneChangeRedirectResult(it) }
        }

        // Card-intrinsic "would be put into [zone] from anywhere → redirect instead" self-replacement
        // (Darksteel Colossus, Progenitus). It says "from anywhere", so it functions from every
        // zone (CR 113.6b), and it is read off
        // the moving card itself rather than by scanning the battlefield. It stops applying only while
        // the source is on the battlefield and has lost all abilities.
        val registry = predicateEvaluator.cardRegistry
        // The copy's own entry replacements apply after the copiable values are chosen.
        val copied = if (toZone == Zone.BATTLEFIELD) {
            entryCopy?.copiedCard ?: container.get<CardComponent>()?.takeIf { container.has<TokenComponent>() }
        } else null
        val redirects = if (copied != null) {
            registry?.getCard(copied.cardDefinitionId)?.script?.replacementEffects
                ?.filterIsInstance<RedirectZoneChange>()?.filter { it.selfOnly }
        } else container.get<com.wingedsheep.engine.state.components.identity.SelfZoneRedirectComponent>()?.redirects
        // Entering, it reads as it will on the battlefield (CR 614.12).
        val selfText = if (redirects.isNullOrEmpty()) null
            else if (toZone == Zone.BATTLEFIELD) TextChanges.forSpell(state, entityId) else TextChanges.of(state, entityId)
        if (redirects != null &&
            !(fromZone == Zone.BATTLEFIELD && battlefieldSourceState.projectedState.hasLostAllAbilities(entityId))
        ) {
            for (printed in redirects) {
                val effect = selfText?.let(printed::applyTextReplacement) as RedirectZoneChange? ?: printed
                // A printed "you may … instead" is asked about below, with the other optionals.
                if (effect.optional) continue
                val event = effect.appliesTo
                if (event !is com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent) continue
                if (event.to != null && event.to != toZone) continue
                if (event.from != null && event.from != fromZone) continue
                if (!causeSatisfied(state, entityId, container, effect.requiredCause)) continue
                if (effect.restrictions.isNotEmpty()) {
                    val spell = container.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()
                    if (faceDownEntry || spell?.castFaceDown == true) continue
                    val controller = entryController ?: spell?.casterId ?: container.get<ControllerComponent>()?.playerId
                        ?: container.get<CardComponent>()?.ownerId ?: continue
                    if (registry != null && EntryCharacteristics.wouldLoseAllAbilities(
                            state, entityId, controller, registry, predicateEvaluator, entryCopy
                        )
                    ) continue
                    val ctx = com.wingedsheep.engine.handlers.EffectContext(sourceId = entityId, controllerId = controller)
                    if (!effect.restrictions.all { predicateEvaluator.conditions.evaluate(state, it, ctx) }) continue
                }
                return ZoneChangeRedirectResult(
                    effect.newDestination,
                    libraryPlacement = ZoneChangeRedirectResult.libraryPlacementOf(effect.placement),
                    reveal = effect.reveal,
                    counters = effect.counters
                )
            }
        }

        // Madness (CR 702.35a) — "if a player would discard this card, that player discards it, but
        // exiles it instead of putting it into their graveyard." Card-intrinsic like the
        // self-redirect above (it functions from hand), and unqualified by cause: it applies to an
        // opponent's Mind Rot, a cycling cost, and the cleanup-step hand-size discard alike.
        if (madnessDiscardExile(state, entityId, container, fromZone, toZone, predicateEvaluator = predicateEvaluator) != null) {
            return ZoneChangeRedirectResult(Zone.EXILE)
        }

        // An intrinsic replacement can be copied or lost. A one-shot unearth rider below cannot.
        if (fromZone == Zone.BATTLEFIELD && toZone != Zone.EXILE) {
            val intrinsic = if (container.hasHiddenText) {
                container.get<com.wingedsheep.engine.state.components.identity.FaceDownModeComponent>()
                    ?.characteristics?.faceDownExileOnLeave
            } else container.get<CardComponent>()?.exileOnLeave
            if (intrinsic == true && !battlefieldSourceState.projectedState.hasLostAllAbilities(entityId)) {
                return ZoneChangeRedirectResult(Zone.EXILE)
            }
        }

        // Check if the entity itself has ExileOnLeaveBattlefieldComponent
        // (e.g., creature returned by Kheru Lich Lord, Whip of Erebos)
        if (fromZone == Zone.BATTLEFIELD && toZone != Zone.EXILE &&
            container.has<ExileOnLeaveBattlefieldComponent>()
        ) {
            return ZoneChangeRedirectResult(Zone.EXILE)
        }

        // Commander zone-change shortcut (CR 903.9). When `alwaysDivertToCommand` is enabled
        // on a Commander-enabled format, a card with CommanderComponent that would move to
        // graveyard / exile / hand / library from any other zone is silently diverted to the
        // command zone. Token copies of a commander aren't the commander itself (CR 903.10a)
        // and never carry CommanderComponent, so the TokenComponent guard is implicit.
        //
        // The default path asks the owner: before the move for a hand or library
        // (CommanderReplacement, CR 903.9b), after it for a graveyard or exile
        // (CommanderZoneChoiceCheck, CR 903.9a).
        if (container.has<CommanderComponent>() &&
            toZone in COMMANDER_DIVERT_DESTINATIONS &&
            fromZone != Zone.COMMAND
        ) {
            val format = state.format
            if (format.usesCommanders && format.alwaysDivertToCommand) {
                return ZoneChangeRedirectResult(Zone.COMMAND)
            }
        }

        // "You may … instead" (Pulmonic Sliver) — weighed before the mandatory replacements below,
        // because the affected object's controller chooses which replacement applies first: a yes
        // replaces the event, a no leaves it to the others.
        var unasked: com.wingedsheep.engine.replacement.OptionalReplacementQuestion? = null
        if (fromZone == Zone.BATTLEFIELD) {
            for (candidate in optionalRedirects(entityId, battlefieldSourceState, frozenOwnGrants)) {
                val (effect, chooserId, sourceId) = candidate
                val event = effect.appliesTo as? com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent ?: continue
                if (event.to != null && event.to != toZone) continue
                if (event.from != null && event.from != fromZone) continue
                if (!matchesZoneChangeFilter(state, entityId, container, event.filter, chooserId.value, predicateEvaluator, battlefieldSourceState, sourceId, enteringIsCreature)) continue
                if (!causeSatisfied(state, entityId, container, effect.requiredCause)) continue
                val ref = state.objectRef(entityId) ?: continue
                val instead = insteadPhrase(effect)
                when (state.replacementChoices.answerFor(ref, instead)) {
                    true -> return acceptedOptional(state, entityId, effect)
                    false -> {}
                    null -> if (unasked == null) unasked = com.wingedsheep.engine.replacement.OptionalReplacementQuestion(
                        ref, chooserId.value, sourceId, toZone, instead
                    )
                }
            }
        }
        val mandatory = mandatoryRedirect(state, entityId, container, fromZone, toZone, battlefieldSourceState, predicateEvaluator, enteringIsCreature, frozenOwnGrants)
        // "No" sends the permanent wherever the other replacements would: the question names it.
        return if (unasked == null) mandatory
        else mandatory.copy(unaskedOptional = unasked.copy(declinedDestination = mandatory.destinationZone))
    }

    /** [checkZoneChangeRedirect]'s mandatory replacements, from the finality counter on. */
    private fun mandatoryRedirect(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        fromZone: Zone?,
        toZone: Zone,
        battlefieldSourceState: GameState,
        predicateEvaluator: PredicateEvaluator,
        enteringIsCreature: Lazy<Boolean>?,
        frozenOwnGrants: List<com.wingedsheep.sdk.scripting.ReplacementEffect>?
    ): ZoneChangeRedirectResult {
        // CR 616.1: a dying permanent's controller chooses among the replacements that apply, so a
        // death collects them all. Any other move takes the first.
        val dying = fromZone == Zone.BATTLEFIELD && toZone == Zone.GRAVEYARD
        val deathRedirects = mutableListOf<ZoneChangeRedirectResult>()

        // Check for finality counter — if a permanent with a finality counter
        // would die (go from battlefield to graveyard), exile it instead.
        if (dying) {
            val counters = container.get<CountersComponent>()
            if (counters != null && counters.getCount(CounterType.FINALITY) > 0) {
                deathRedirects += ZoneChangeRedirectResult(Zone.EXILE)
            }
            // An ExileOnDeath mark ("if it would die [this turn], exile it instead") covers every
            // way of dying, sacrifice included. Leaving the battlefield prunes the mark along with the
            // object's other floating effects, so there is nothing to consume here.
            if (hasExileOnDeathMark(state, entityId)) {
                deathRedirects += ZoneChangeRedirectResult(Zone.EXILE)
            }
        }

        for (permanentId in battlefieldSourceState.abilitySources()) {
            val permContainer = battlefieldSourceState.getEntity(permanentId) ?: continue
            // The moving permanent's own granted abilities as they stood before a simultaneous
            // event, when its mover froze them (the granter may have left in that same event).
            val replacementEffects = if (permanentId == entityId && fromZone == Zone.BATTLEFIELD && frozenOwnGrants != null) {
                printedReplacements(battlefieldSourceState, permanentId) + frozenOwnGrants
            } else battlefieldSourceState.activeReplacementSource(permanentId)?.replacementEffects ?: continue
            // "You" is the source's controller as it is now — a stolen Kalitas shields its new
            // controller's opponents' creatures (layer 2), not its owner's.
            val sourceControllerId = battlefieldSourceState.projectedState.getController(permanentId)
                ?: permContainer.get<ControllerComponent>()?.playerId ?: continue

            for (effect in replacementEffects) {
                when (effect) {
                    is RedirectZoneChange -> {
                        // An optional one was weighed before any mandatory replacement.
                        if (effect.optional) continue
                        // A printed selfOnly redirect is the moving card's own ability and is handled
                        // above via SelfZoneRedirectComponent (in every zone). One a permanent holds
                        // here is a granted one (GrantReplacementEffect — "All Slivers have 'If this
                        // permanent would …'"): it redirects only its holder leaving the battlefield,
                        // never another card passing through.
                        if (effect.selfOnly && (permanentId != entityId || fromZone != Zone.BATTLEFIELD)) continue

                        val event = effect.appliesTo
                        if (event !is com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent) continue

                        // Check destination zone matches
                        if (event.to != null && event.to != toZone) continue

                        // Check source zone matches (if specified)
                        if (event.from != null && event.from != fromZone) continue

                        // Check filter against the entity being moved
                        if (!matchesZoneChangeFilter(state, entityId, container, event.filter, sourceControllerId, predicateEvaluator, battlefieldSourceState, permanentId, enteringIsCreature)) continue

                        // Honour any cause qualifier (e.g. "only when discarded by an opponent's
                        // spell or ability") the same way the self-replacement path above does.
                        if (!causeSatisfied(state, entityId, container, effect.requiredCause)) continue

                        // Match found — redirect to new destination. When the replacement links
                        // its exiled cards to the source (Valgavoth), carry the source id so the
                        // mover can attach the card to its LinkedExileComponent after the move.
                        val linkSource = if (effect.linkToSource && effect.newDestination == Zone.EXILE) permanentId else null
                        val redirect = ZoneChangeRedirectResult(
                            effect.newDestination,
                            linkSourceId = linkSource,
                            libraryPlacement = ZoneChangeRedirectResult.libraryPlacementOf(effect.placement),
                            reveal = effect.reveal
                        )
                        if (!dying) return redirect
                        deathRedirects += redirect
                    }
                    is RedirectZoneChangeWith -> {
                        // selfOnly: only applies when the entity being moved IS this permanent
                        if (effect.selfOnly && permanentId != entityId) continue

                        val event = effect.appliesTo
                        if (event !is com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent) continue

                        if (event.to != null && event.to != toZone) continue
                        if (event.from != null && event.from != fromZone) continue
                        if (!effect.selfOnly && !matchesZoneChangeFilter(state, entityId, container, event.filter, sourceControllerId, predicateEvaluator, battlefieldSourceState, permanentId, enteringIsCreature)) continue

                        // Match found — redirect AND return additional effect. When the replacement
                        // links its exiled cards to the source (The Darkness Crystal), carry the
                        // source id so the mover attaches the card to its LinkedExileComponent.
                        val linkSource = if (effect.linkToSource && effect.newDestination == Zone.EXILE) permanentId else null
                        val redirect = ZoneChangeRedirectResult(
                            effect.newDestination,
                            effect.additionalEffect,
                            sourceControllerId,
                            effectSourceId = permanentId,
                            linkSourceId = linkSource,
                            riderTiming = effect.riderTiming
                        )
                        if (!dying) return redirect
                        deathRedirects += redirect
                    }
                    else -> continue
                }
            }
        }

        // Granted (durational) replacement effects — e.g. Forgotten Cellar's "if a card would be
        // put into your graveyard from anywhere this turn, exile it instead". Recorded in
        // GameState.grantedReplacementEffects with the granting controller, and read here
        // alongside permanents' printed replacement effects. A `selfOnly` grant is an ability the
        // holder gained ("it gains 'If this creature would leave the battlefield, exile it
        // instead …'" — Elemental Expressionist), so it redirects only the holder itself.
        for (grant in battlefieldSourceState.grantedReplacementEffects) {
            val effect = grant.replacement
            if (effect is RedirectZoneChangeWith) {
                if (effect.selfOnly && grant.entityId != entityId) continue
                val event = effect.appliesTo as? com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent ?: continue
                if (event.to != null && event.to != toZone) continue
                if (event.from != null && event.from != fromZone) continue
                if (!effect.selfOnly && !matchesZoneChangeFilter(
                        state, entityId, container, event.filter, grant.controllerId,
                        predicateEvaluator, battlefieldSourceState, grant.entityId, enteringIsCreature,
                    )) continue
                val redirect = ZoneChangeRedirectResult(
                    effect.newDestination, effect.additionalEffect, grant.controllerId,
                    effectSourceId = grant.entityId,
                    linkSourceId = grant.entityId.takeIf { effect.linkToSource && effect.newDestination == Zone.EXILE },
                    riderTiming = effect.riderTiming,
                )
                if (!dying) return redirect
                deathRedirects += redirect
                continue
            }
            if (effect !is RedirectZoneChange || effect.optional) continue
            if (effect.selfOnly && grant.entityId != entityId) continue

            val event = effect.appliesTo
            if (event !is com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent) continue

            if (event.to != null && event.to != toZone) continue
            if (event.from != null && event.from != fromZone) continue
            if (!matchesZoneChangeFilter(state, entityId, container, event.filter, grant.controllerId, predicateEvaluator, battlefieldSourceState, enteringIsCreature = enteringIsCreature)) continue
            if (!causeSatisfied(state, entityId, container, effect.requiredCause)) continue

            val redirect = ZoneChangeRedirectResult(
                effect.newDestination,
                libraryPlacement = ZoneChangeRedirectResult.libraryPlacementOf(effect.placement)
            )
            if (!dying) return redirect
            deathRedirects += redirect
        }

        val hand = deathRedirects.firstOrNull { it.destinationZone == Zone.HAND }
        val exile = deathRedirects.firstOrNull { it.destinationZone == Zone.EXILE }
        if (hand == null || exile == null) return deathRedirects.firstOrNull() ?: ZoneChangeRedirectResult(toZone)

        // Whichever is applied first, the other no longer sees a death. An effect that watches the new
        // destination, or any way off the battlefield, still applies to the modified event (CR 616.1f).
        fun afterwards(redirect: ZoneChangeRedirectResult): ZoneChangeRedirectResult = mandatoryRedirect(
            state, entityId, container, fromZone, redirect.destinationZone,
            battlefieldSourceState, predicateEvaluator, null, frozenOwnGrants
        ).takeIf { it.destinationZone != redirect.destinationZone } ?: redirect
        val returned = afterwards(hand)
        if (returned.destinationZone == Zone.EXILE) return exile
        val ref = state.objectRef(entityId) ?: return exile
        val chooser = battlefieldSourceState.projectedState.getController(entityId) ?: return exile
        val instead = "return it to its owner's hand"
        val toHand = state.replacementChoices.answerFor(ref, instead)
            ?: return exile.copy(unaskedOptional = OptionalReplacementQuestion(
                ref, chooser, null, Zone.GRAVEYARD, instead, declinedDestination = Zone.EXILE
            ))
        return if (toHand) returned else afterwards(exile)
    }

    /**
     * The optional zone-change replacements that could apply to [entityId] leaving the battlefield,
     * each with the player who chooses ("you": the controller of the permanent that has it, read
     * only once one is found) and the permanent that has it (null for a resolved grant). An optional
     * redirect is always `selfOnly`, so only [entityId]'s own abilities and the resolved grants on
     * it can ask. Its own granted abilities are read from [frozenOwnGrants] when the mover froze
     * them before a simultaneous event: a Sliver dying in the same wipe as the Pulmonic Sliver that
     * grants it still has the ability.
     */
    private fun optionalRedirects(
        entityId: EntityId,
        battlefieldSourceState: GameState,
        frozenOwnGrants: List<com.wingedsheep.sdk.scripting.ReplacementEffect>?
    ): List<Triple<RedirectZoneChange, Lazy<EntityId>, EntityId?>> {
        var found: MutableList<Triple<RedirectZoneChange, Lazy<EntityId>, EntityId?>>? = null
        if (entityId in battlefieldSourceState.getBattlefield()) {
            val effects = if (frozenOwnGrants != null) {
                printedReplacements(battlefieldSourceState, entityId) + frozenOwnGrants
            } else battlefieldSourceState.activeReplacementSource(entityId)?.replacementEffects.orEmpty()
            for (effect in effects) {
                if (effect !is RedirectZoneChange || !effect.optional) continue
                val chooser = lazy {
                    battlefieldSourceState.projectedState.getController(entityId)
                        ?: battlefieldSourceState.getEntity(entityId)?.get<ControllerComponent>()?.playerId
                        ?: entityId
                }
                (found ?: mutableListOf<Triple<RedirectZoneChange, Lazy<EntityId>, EntityId?>>().also { found = it }) +=
                    Triple(effect, chooser, entityId)
            }
        }
        for (grant in battlefieldSourceState.grantedReplacementEffects) {
            val effect = grant.replacement as? RedirectZoneChange ?: continue
            if (!effect.optional || grant.entityId != entityId) continue
            (found ?: mutableListOf<Triple<RedirectZoneChange, Lazy<EntityId>, EntityId?>>().also { found = it }) +=
                Triple(effect, lazyOf(grant.controllerId), null)
        }
        return found ?: emptyList()
    }

    /** [permanentId]'s printed replacement effects as its text now reads, while it has its abilities. */
    private fun printedReplacements(state: GameState, permanentId: EntityId): List<com.wingedsheep.sdk.scripting.ReplacementEffect> {
        val printed = state.getEntity(permanentId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent>()
            ?: return emptyList()
        if (state.projectedState.hasLostAllAbilities(permanentId) || state.projectedState.isFaceDown(permanentId)) return emptyList()
        return printed.replacementEffects.withTextChangesOf(state, permanentId)
    }

    /** What an optional redirect does "instead", as the question words it; also its answer's key. */
    private fun insteadPhrase(effect: RedirectZoneChange): String =
        when {
            effect.newDestination == Zone.LIBRARY && effect.placement == com.wingedsheep.sdk.scripting.effects.ZonePlacement.Bottom ->
                "put it on the bottom of its owner's library"
            effect.newDestination == Zone.LIBRARY && effect.placement == com.wingedsheep.sdk.scripting.effects.ZonePlacement.Shuffled ->
                "shuffle it into its owner's library"
            effect.newDestination == Zone.LIBRARY -> "put it on top of its owner's library"
            effect.newDestination == Zone.HAND -> "put it into its owner's hand"
            else -> "put it into ${effect.newDestination.displayName}"
        }

    private fun acceptedOptional(
        state: GameState,
        entityId: EntityId,
        effect: RedirectZoneChange,
    ): ZoneChangeRedirectResult {
        val placement = ZoneChangeRedirectResult.libraryPlacementOf(effect.placement)
            ?: if (effect.newDestination == Zone.LIBRARY)
                com.wingedsheep.engine.replacement.OptionalReplacements.libraryPlacement(state, entityId)
            else null
        return ZoneChangeRedirectResult(
            effect.newDestination,
            libraryPlacement = placement,
            reveal = effect.reveal,
            acceptedOptional = true
        )
    }

    /**
     * Check if an entity matches a GameObjectFilter for zone change replacement effects.
     *
     * A permanent leaving the battlefield is matched with its projected type and controller as it
     * stands there — a creature an opponent gained control of is "a creature an opponent controls",
     * an animated land is a creature. Anything else (a card entering, a spell, a card in another
     * zone) has no projection and is read off its base components.
     *
     * @param sourceState The state the replacement's source permanent is read from — the
     *   [checkZoneChangeRedirect] `battlefieldSourceState`, so a source leaving in the same SBA
     *   batch still answers source-relative predicates as it stood when the batch began.
     * @param sourceId The permanent hosting the replacement; null for granted (sourceless)
     *   replacements, where source-relative predicates never match.
     * @param enteringIsCreature For a battlefield entry, whether the card would be a creature on
     *   the battlefield (see [checkZoneChangeRedirect]); null reads the printed type line.
     */
    private fun matchesZoneChangeFilter(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        filter: GameObjectFilter,
        sourceControllerId: EntityId,
        predicateEvaluator: PredicateEvaluator,
        sourceState: GameState = state,
        sourceId: EntityId? = null,
        enteringIsCreature: Lazy<Boolean>? = null
    ): Boolean = filter == GameObjectFilter.Any || filter.matchesFilterTree { node ->
        matchesZoneChangeNode(
            state, entityId, container, node, sourceControllerId, predicateEvaluator, sourceState, sourceId, enteringIsCreature
        )
    }

    /** One node of [matchesZoneChangeFilter]'s filter tree; its `anyOf` branches are the caller's. */
    private fun matchesZoneChangeNode(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        filter: GameObjectFilter,
        sourceControllerId: EntityId,
        predicateEvaluator: PredicateEvaluator,
        sourceState: GameState,
        sourceId: EntityId?,
        enteringIsCreature: Lazy<Boolean>?
    ): Boolean {
        val cardComponent = container.get<CardComponent>() ?: return false
        val onBattlefield = when (entityId) {
            in sourceState.getBattlefield() -> sourceState.projectedState
            in state.getBattlefield() -> state.projectedState
            else -> null
        }
        fun hasType(type: String, printed: Boolean) = onBattlefield?.hasType(entityId, type) ?: printed
        val isCreature by lazy { enteringIsCreature?.value ?: hasType("CREATURE", cardComponent.typeLine.isCreature) }
        val controllerId by lazy {
            onBattlefield?.getController(entityId) ?: container.get<ControllerComponent>()?.playerId
        }

        // "…and it wasn't cast" (Containment Priest). A spell carries its cast origin
        // (`SpellOnStackComponent.castFromZone`) and a permanent the markers stamped as it resolved;
        // a card put onto the battlefield from any other zone — or a copy put onto the stack (CR
        // 707.10) — wasn't cast. Zone changes strip the markers (CR 400.7), so a card in a graveyard
        // or library reads as not cast too.
        for (predicate in filter.statePredicates) {
            val wasCast = when (predicate) {
                is StatePredicate.WasCast -> predicate
                is StatePredicate.Not -> predicate.predicate as? StatePredicate.WasCast
                else -> null
            } ?: continue
            val castFrom = container
                .get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()?.castFromZone
                ?: com.wingedsheep.engine.state.components.stack.castFromZoneOf(container)
            val cast = if (wasCast.fromZone == null) {
                castFrom != null ||
                    container.has<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()
            } else castFrom == wasCast.fromZone
            if (cast == (predicate is StatePredicate.Not)) return false
        }

        // "If another creature would die" (Void Maw): the replacement's own source, or anything but it.
        if (StatePredicate.IsSource in filter.statePredicates && entityId != sourceId) return false
        if (StatePredicate.Not(StatePredicate.IsSource) in filter.statePredicates && entityId == sourceId) return false

        // Check the projected attachments before this batch leaves. An Aura leaving with its
        // host still counts, while one that phased out only retains the attachment link.
        if (StatePredicate.IsEnchanted in filter.statePredicates) {
            val attachments = sourceState.getEntity(entityId)?.get<AttachmentsComponent>() ?: return false
            if (attachments.attachedIds.none { isAura(sourceState, sourceState.projectedState, it) }) return false
        }

        // "A creature dealt damage by this creature this turn" (Frostwielder, Kumano) — read off the
        // source's per-turn damaged-creature record. The record is dropped when the source leaves
        // the battlefield, which is the rulings' "must be on the battlefield" requirement.
        if (StatePredicate.WasDealtDamageBySourceThisTurn in filter.statePredicates) {
            val damaged = sourceId?.let {
                sourceState.getEntity(it)?.get<DamageDealtToCreaturesThisTurnComponent>()?.creatureIds
            }
            if (damaged == null || entityId !in damaged) return false
        }

        // "A creature dealt damage this turn by a source you controlled" (Etching of Kumano) — read
        // off the dying creature's own record of its damage sources, each frozen at damage time, so
        // the source needn't still be around.
        for (predicate in filter.statePredicates.filterIsInstance<StatePredicate.WasDealtDamageThisTurnBy>()) {
            val record = container.get<DamagedBySourcesThisTurnComponent>()
            if (record == null || !record.matchesAny(predicate.sourceFilter, sourceControllerId, sourceState, sourceId)) return false
        }

        // Check card predicates. The few this site knows more about than the shared evaluator — an
        // entrant's types, what is a card at all, a cycling ability it lost — are answered here; the
        // evaluator answers every other one, so no predicate is ever silently dropped.
        val judgedIn = if (entityId in sourceState.getBattlefield()) sourceState else state
        val context = PredicateContext(controllerId = sourceControllerId, sourceId = sourceId)
        fun matchesCard(predicate: CardPredicate): Boolean = when (predicate) {
            CardPredicate.IsCreature -> isCreature
            // A copy of a spell isn't a card either (CR 108.2), and only a card is "nontoken" here.
            CardPredicate.IsNontoken -> !container.has<TokenComponent>() && !container.isCopyOfSpell()
            CardPredicate.IsToken -> container.has<TokenComponent>()
            CardPredicate.IsLand -> hasType("LAND", cardComponent.typeLine.isLand)
            CardPredicate.IsArtifact -> hasType("ARTIFACT", cardComponent.typeLine.isArtifact)
            CardPredicate.IsEnchantment -> hasType("ENCHANTMENT", cardComponent.typeLine.isEnchantment)
            CardPredicate.IsNonland -> !hasType("LAND", cardComponent.typeLine.isLand)
            CardPredicate.IsNoncreature -> !isCreature
            CardPredicate.IsNonenchantment -> !hasType("ENCHANTMENT", cardComponent.typeLine.isEnchantment)
            CardPredicate.IsNonartifact -> !hasType("ARTIFACT", cardComponent.typeLine.isArtifact)
            CardPredicate.IsPermanent -> cardComponent.typeLine.isPermanent
            CardPredicate.IsDoubleFaced -> cardComponent.isDoubleFaced
            // "A card that has a cycling ability" (Abandoned Sarcophagus) — printed cycling or
            // typecycling, unless the permanent has no abilities on the battlefield — it lost
            // them, or it is face down (ruling: a permanent that lost cycling goes to the
            // graveyard).
            CardPredicate.HasCycling -> cardComponent.hasCycling &&
                onBattlefield?.hasLostAllAbilities(entityId) != true &&
                onBattlefield?.isFaceDown(entityId) != true
            is CardPredicate.Or -> predicate.predicates.any(::matchesCard)
            is CardPredicate.And -> predicate.predicates.all(::matchesCard)
            is CardPredicate.Not -> !matchesCard(predicate.predicate)
            else -> predicateEvaluator.matchesCardPredicate(judgedIn, judgedIn.projectedState, entityId, predicate, context)
        }
        if (!filter.cardPredicates.all(::matchesCard)) return false

        // Check controller/owner predicate
        val controllerPredicate = filter.controllerPredicate ?: return true
        return controllerPredicate.evaluateWith { leaf ->
            when (leaf) {
                ControllerPredicate.OwnedByOpponent -> {
                    val ownerId = cardComponent.ownerId
                    ownerId != null && sourceState.areOpponents(ownerId, sourceControllerId)
                }
                ControllerPredicate.OwnedByYou -> {
                    cardComponent.ownerId == sourceControllerId
                }
                ControllerPredicate.ControlledByYou -> controllerId == sourceControllerId
                ControllerPredicate.ControlledByOpponent -> controllerId?.let { sourceState.areOpponents(it, sourceControllerId) } == true
                // "a card would be put into enchanted player's graveyard" (Wheel of Sun and Moon) —
                // owned by a player the replacement's host names. Fails closed when the reference
                // can't be resolved here (an unattached Aura, a sourceless grant).
                is ControllerPredicate.OwnedByReferencedPlayer -> {
                    val referenced = referencedPlayerOfHost(sourceState, sourceId, sourceControllerId, leaf.target)
                    referenced != null && cardComponent.ownerId == referenced
                }
                else -> null // leaf kinds this site can't evaluate don't constrain
            }
        }
    }

    /**
     * The player a zone-change replacement's [target] names, read off its host [sourceId]: "you"
     * is the host's controller, "enchanted player" the player the host Aura is attached to. Any
     * other reference has no meaning at a zone change and answers null.
     */
    private fun referencedPlayerOfHost(
        sourceState: GameState,
        sourceId: EntityId?,
        sourceControllerId: EntityId,
        target: com.wingedsheep.sdk.scripting.targets.EffectTarget,
    ): EntityId? = when ((target as? com.wingedsheep.sdk.scripting.targets.EffectTarget.PlayerRef)?.player) {
        com.wingedsheep.sdk.scripting.references.Player.You,
        com.wingedsheep.sdk.scripting.references.Player.ControllerOfSource -> sourceControllerId
        com.wingedsheep.sdk.scripting.references.Player.EnchantedPlayer ->
            TargetResolutionUtils.enchantedPlayer(sourceId, sourceState)
        else -> null
    }

    /**
     * Execute the rider a [RedirectZoneChangeWith] carries.
     *
     * [ReplacementRiderTiming.WITH_REPLACEMENT] riders run inline, as part of the replacement, from
     * a small whitelist: TakeExtraTurnEffect (Ugin's Nexus), AddCountersEffect on the redirected card
     * (Darigaaz Reincarnated's `Self`, Dauthi Voidwalker's `TriggeringEntity`), a fixed
     * GainLifeEffect (The Darkness Crystal), the card-scoped hand restrictions
     * CantPlayCardsFromHandEffect / RevealCardInHandEffect on the redirected card
     * (Firestorm Phoenix), and a CompositeEffect of those. Any other rider — "and you create a 2/2
     * black Zombie creature token" (Kalitas, Traitor of Ghet) — is queued as a
     * [PendingReplacementRider], which runs it with a full effect context before anything else
     * happens ([queueReplacementRider]).
     * [ReplacementRiderTiming.WHEN_YOU_DO] riders ("…exile it instead. When you do, create a 2/2
     * green Wolf creature token") run nothing here: they emit a [ReflexiveAbilityTriggeredEvent]
     * the settle boundary puts on the stack (CR 603.12).
     *
     * Returns the updated state plus any events the rider emitted. Callers must fold the events
     * into their own event stream — that is how life-gain triggers see the rider and how the
     * reflexive trigger reaches the trigger detector.
     *
     * @param controllerId Controller of the replacement's source; the rider's "you".
     * @param entityId The card that was redirected, for riders that act on it (Darigaaz's egg
     *   counters); a reflexive rider sees it as its triggering entity.
     * @param sourceId The permanent hosting the replacement; the reflexive trigger's source. It may
     *   already have left the battlefield (CR 704.3) — nothing here requires it to still be there.
     */
    fun applyReplacementAdditionalEffect(
        zones: ZoneTransitionService,
        state: GameState,
        effect: com.wingedsheep.sdk.scripting.effects.Effect,
        controllerId: EntityId?,
        entityId: EntityId? = null,
        sourceId: EntityId? = null,
        riderTiming: ReplacementRiderTiming = ReplacementRiderTiming.WITH_REPLACEMENT
    ): Pair<GameState, List<EngineGameEvent>> {
        if (riderTiming == ReplacementRiderTiming.WHEN_YOU_DO) {
            // "When you do, …" is a reflexive triggered ability (CR 603.12), not part of the
            // replacement: emit the event the settle boundary turns into a PendingTrigger, so the
            // rider goes on the stack and can be responded to. Any effect may ride this way.
            val cid = controllerId ?: return state to emptyList()
            val sid = sourceId ?: return state to emptyList()
            return state to listOf(
                ReflexiveAbilityTriggeredEvent(
                    sourceId = sid,
                    sourceName = state.getEntity(sid)?.get<CardComponent>()?.name ?: "",
                    controllerId = cid,
                    reflexiveEffect = effect,
                    carriedTriggerContext = com.wingedsheep.engine.event.TriggerContext(triggeringEntityId = entityId)
                )
            )
        }
        if (effect is com.wingedsheep.sdk.scripting.effects.CompositeEffect) {
            // A rider of several parts ("… return it to its owner's hand instead. … that player
            // plays with that card revealed in their hand and can't play it") runs each part in
            // order, still as one replacement.
            // Once a part has been queued, the parts after it are queued behind it, so the rider
            // still happens in printed order.
            var current = state
            val events = mutableListOf<EngineGameEvent>()
            for (part in effect.effects) {
                if (current.pendingReplacementRiders.size > state.pendingReplacementRiders.size) {
                    current = queueReplacementRider(current, part, controllerId, entityId, sourceId)
                    continue
                }
                val (next, partEvents) = applyReplacementAdditionalEffect(
                    zones, current, part, controllerId, entityId, sourceId, riderTiming
                )
                current = next
                events += partEvents
            }
            return current to events
        }
        // Card-scoped hand restrictions on the redirected card (Firestorm Phoenix): it is now a new
        // object in its owner's hand, and the restriction is pinned to that object.
        if (entityId != null && effect is com.wingedsheep.sdk.scripting.effects.CantPlayCardsFromHandEffect &&
            effect.target == com.wingedsheep.sdk.scripting.targets.EffectTarget.Self
        ) {
            return com.wingedsheep.engine.mechanics.HandObjectRestrictions.apply(
                state, entityId,
                com.wingedsheep.engine.state.components.identity.HandObjectRestrictionKind.CANT_BE_PLAYED,
                effect.duration, controllerId
            ) ?: (state to emptyList())
        }
        if (entityId != null && effect is com.wingedsheep.sdk.scripting.effects.RevealCardInHandEffect &&
            effect.target == com.wingedsheep.sdk.scripting.targets.EffectTarget.Self
        ) {
            return com.wingedsheep.engine.mechanics.HandObjectRestrictions.apply(
                state, entityId,
                com.wingedsheep.engine.state.components.identity.HandObjectRestrictionKind.REVEALED,
                effect.duration, controllerId, zones.cardRegistry
            ) ?: (state to emptyList())
        }
        if (effect is com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect) {
            val cid = controllerId ?: return state to emptyList()
            return com.wingedsheep.engine.handlers.effects.player.TakeExtraTurnExecutor.insertExtraTurn(state, cid) to emptyList()
        }
        if (effect is com.wingedsheep.sdk.scripting.effects.AddCountersEffect && entityId != null) {
            // "Exile it with a void counter on it" (Dauthi Voidwalker) names the redirected card as
            // the triggering entity; a self-replacement's "exile it with three egg counters"
            // (Darigaaz) names Self, which is that same card. Anything else isn't the moved card.
            val counteredId = when (effect.target) {
                com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity -> entityId
                com.wingedsheep.sdk.scripting.targets.EffectTarget.Self ->
                    entityId.takeIf { sourceId == null || sourceId == entityId }
                else -> null
            } ?: return queueReplacementRider(state, effect, controllerId, entityId, sourceId) to emptyList()
            val counterType = effect.counterType
            val current = state.getEntity(counteredId)?.get<CountersComponent>() ?: CountersComponent()
            val newState = state.updateEntity(counteredId) { container ->
                container.with(current.withAdded(counterType, effect.count))
            }
            return newState to emptyList()
        }
        if (effect is com.wingedsheep.sdk.scripting.effects.GainLifeEffect) {
            // The rider's controller (the replacement's source controller) gains the life. Only a
            // fixed amount is meaningful here — there is no full effect context at replacement time.
            val cid = controllerId ?: return state to emptyList()
            val amount = (effect.amount as? com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed)?.amount
                ?: return queueReplacementRider(state, effect, controllerId, entityId, sourceId) to emptyList()
            val (newState, event) = DamageUtils.gainLife(state, cid, amount, causeControllerId = cid, predicateEvaluator = zones.predicateEvaluator)
            return newState to listOfNotNull(event)
        }
        return queueReplacementRider(state, effect, controllerId, entityId, sourceId) to emptyList()
    }

    /**
     * Any other WITH_REPLACEMENT rider ("exile that card instead and you create a 2/2 black Zombie
     * creature token" — Kalitas, Traitor of Ghet) needs a full effect executor, which a zone move
     * doesn't have. It is queued as a [PendingReplacementRider] — still part of the replacement, so
     * it uses no stack and runs before anything else happens: at the end of the moving
     * instruction, inside the same state-based-action pass, or at the settle boundary. The rider's
     * source is the replacement's host, "you" its controller, and the redirected card is its
     * triggering entity ("that card").
     */
    private fun queueReplacementRider(
        state: GameState,
        effect: com.wingedsheep.sdk.scripting.effects.Effect,
        controllerId: EntityId?,
        entityId: EntityId?,
        sourceId: EntityId?
    ): GameState {
        val cid = controllerId ?: return state
        val hostId = sourceId ?: entityId ?: return state
        return state.copy(
            pendingReplacementRiders = state.pendingReplacementRiders + PendingReplacementRider(
                effect = effect,
                hostId = hostId,
                controllerId = cid,
                subjectId = entityId ?: hostId
            )
        )
    }

    /**
     * Whether [entityId] regenerates instead of being destroyed, and the state afterwards: a static
     * "if it would be destroyed, regenerate it" (CR 701.19b) applies without being spent. The
     * controller can choose a shield with an additional effect instead (CR 616.1). Without static
     * regeneration, one shield is consumed. "Can't be regenerated" stops both.
     * Returns null if destruction proceeds. Otherwise the caller must propagate the result's
     * tap event and any trigger bound to the shield that actually regenerated the permanent.
     *
     * @param lookupState the state whose battlefield decides which static regenerations apply — for
     *        one of a simultaneous batch of destructions, the state before the batch began.
     */
    fun applyRegeneration(
        state: GameState,
        entityId: EntityId,
        predicateEvaluator: PredicateEvaluator,
        lookupState: GameState = state
    ): EffectResult? {
        return applyRegenerationShields(
            state, entityId, staticRegeneration = hasStaticRegeneration(lookupState, entityId, predicateEvaluator)
        )
    }

    private fun isRegenerationPrevented(state: GameState, entityId: EntityId): Boolean =
        state.floatingEffects.any { effect ->
            effect.effect.modification is SerializableModification.CantBeRegenerated &&
                entityId in effect.effect.affectedEntities
        }

    /** Whether a battlefield [RegenerateInsteadOfDestruction] covers [entityId]. */
    private fun hasStaticRegeneration(
        lookupState: GameState,
        entityId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        val projected = lookupState.projectedState
        return com.wingedsheep.engine.replacement.ActiveReplacements.all(lookupState).any { active ->
            // A host that lost its abilities (or is face down) no longer lists its printed ones in
            // ActiveReplacements; a projected grant it holds still applies.
            val replacement = active.effect as? RegenerateInsteadOfDestruction ?: return@any false
            val context = PredicateContext(controllerId = active.controllerId, sourceId = active.sourceId)
            predicateEvaluator.matches(lookupState, projected, entityId, replacement.appliesTo.filter, context)
        }
    }

    /**
     * Check for regeneration shields on an entity and consume one if found.
     *
     * Regeneration shields are floating effects with RegenerationShield modification.
     * If a CantBeRegenerated floating effect targets the entity, regeneration is blocked.
     *
     * @param state The current game state
     * @param entityId The entity being destroyed
     * @return Regeneration result including events, or null if no shield applied.
     */
    fun applyRegenerationShields(
        state: GameState, entityId: EntityId, staticRegeneration: Boolean = false
    ): EffectResult? {
        if (isRegenerationPrevented(state, entityId)) return null

        val shields = state.floatingEffects.filter {
            it.effect.modification is SerializableModification.RegenerationShield &&
                entityId in it.effect.affectedEntities
        }
        if (shields.isEmpty()) return if (staticRegeneration) applyRegenerationReplacement(state, entityId) else null

        val (chosenState, shield) = chooseRegenerationShield(state, entityId, shields, staticRegeneration)
        if (shield == null) return applyRegenerationReplacement(chosenState, entityId)
        val result = applyRegenerationReplacement(
            chosenState.copy(floatingEffects = chosenState.floatingEffects - shield), entityId
        )
        val regeneration = shield.effect.modification as SerializableModification.RegenerationShield
        val followUp = regeneration.whenRegenerated ?: return result
        if (regeneration.riderTiming == ReplacementRiderTiming.WITH_REPLACEMENT) {
            return result.copy(state = queueReplacementRider(
                result.state, followUp, shield.controllerId, entityId, shield.sourceId
            ))
        }
        // The shield carries its own delayed trigger. As for other replacement riders, route it
        // through the trigger queue so opponents receive priority before the follow-up resolves.
        val source = shield.sourceId ?: entityId
        val triggering = state.objectRef(entityId)
        val trigger = ReflexiveAbilityTriggeredEvent(
            sourceId = source,
            sourceName = shield.sourceName ?: state.getEntity(entityId)?.get<CardComponent>()?.name.orEmpty(),
            controllerId = shield.controllerId,
            reflexiveEffect = followUp,
            carriedObjectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(
                captured = true, source = state.objectRef(source), triggering = triggering
            ),
            carriedTriggerContext = com.wingedsheep.engine.event.TriggerContext(
                triggeringEntityId = entityId, triggeringObject = triggering,
                triggeringPlayerId = regeneration.chosenPlayer,
            )
        )
        return result.copy(events = result.events + trigger)
    }

    /**
     * Ordinary shields are interchangeable. If consuming a particular shield also draws a card,
     * transfers control, etc., its order matters. Ask the permanent's controller at destruction,
     * using the same action replay as other replacements so lethal damage works too.
     */
    private fun chooseRegenerationShield(
        state: GameState, entityId: EntityId, shields: List<ActiveFloatingEffect>, staticRegeneration: Boolean
    ): Pair<GameState, ActiveFloatingEffect?> {
        if (!staticRegeneration && shields.size == 1) return state to shields.first()
        // A static regeneration effect (null) is never spent. Prefer it over an ordinary
        // shield, but let the controller choose a shield with a rider instead (CR 616.1).
        val options = buildList<ActiveFloatingEffect?> {
            if (staticRegeneration) add(null)
            addAll(shields)
        }.distinctBy {
            val shield = it?.effect?.modification as? SerializableModification.RegenerationShield
            if (it == null || shield?.whenRegenerated == null) null else shield to it.controllerId
        }
        if (options.size == 1) return state to options.first()
        val ref = state.objectRef(entityId) ?: return state to options.first()
        val controller = state.projectedState.getController(entityId) ?: return state to options.first()
        fun label(shield: ActiveFloatingEffect?): String {
            if (shield == null) return "its static ability"
            val owner = state.getEntity(shield.controllerId)?.get<PlayerComponent>()?.name
            val chosen = (shield.effect.modification as SerializableModification.RegenerationShield).chosenPlayer
                ?.let { state.getEntity(it)?.get<PlayerComponent>()?.name }
            return listOfNotNull(owner, shield.sourceName ?: "regeneration shield", chosen).joinToString(" — ")
        }
        for (index in 0 until options.lastIndex) {
            val candidate = options[index]
            val instead = "regenerate it using ${label(candidate)}"
            when (state.replacementChoices.answerFor(ref, instead)) {
                true -> return state to candidate
                false -> continue
                null -> {
                    val question = OptionalReplacementQuestion(
                        objectRef = ref, chooserId = controller, sourceId = candidate?.sourceId ?: entityId,
                        originalDestination = Zone.GRAVEYARD, instead = instead,
                        event = state.nextObjectGeneration,
                        alternative = if (index + 1 == options.lastIndex) {
                            "Regenerate it using ${label(options.last())}"
                        } else "Use a different regeneration shield"
                    )
                    return OptionalReplacements.ask(state, question) to options.last()
                }
            }
        }
        return state to options.last()
    }

    /**
     * Apply regeneration replacement effect: tap the creature, remove all damage,
     * and remove it from combat. The creature stays on the battlefield.
     *
     * The tap runs through [com.wingedsheep.engine.core.tap], so callers must fold the returned
     * events into their own result or "becomes tapped" triggers silently go missing.
     *
     * @param state The current game state (shield already consumed)
     * @param entityId The entity being regenerated
     * @return ExecutionResult with the regenerated creature still on the battlefield, carrying the
     *   [com.wingedsheep.engine.core.TappedEvent] when the creature was untapped
     */
    private fun applyRegenerationReplacement(state: GameState, entityId: EntityId): EffectResult {
        val entity = state.getEntity(entityId)
            ?: return EffectResult.success(state)

        val isAttacking = entity.has<AttackingComponent>()
        val isBlocking = entity.has<BlockingComponent>()

        // "Remove all damage marked on it" (CR 701.19a) is the CR 701.69a heal action — one shared
        // primitive so every damage-removal site behaves identically.
        val healed = DamageUtils.healMarkedDamage(state, entityId)
        val healedState = state.objectRef(entityId)?.let {
            healed.copy(regenerationsThisTurn = state.regenerationsThisTurn + it)
        } ?: healed

        // CR 701.19a: "…instead remove all damage marked on it and its controller taps it. If it's
        // an attacking or blocking creature, remove it from combat." The tap is a real tap
        // transition, so it goes through the `tap()` atom rather than being open-coded: that emits
        // the [TappedEvent] "becomes tapped" triggers read (Captain America, Living Legend;
        // Deeproot Pilgrimage) and writes the `HasBecomeTappedComponent` turn stamp, so a later tap
        // that turn is correctly *not* the creature's first. `tap()` attributes the tap to the
        // permanent's controller by default, which is what "its controller taps it" asks for.
        //
        // Regenerating an *already tapped* creature is not a transition — CR 701.26a, only untapped
        // permanents can be tapped — so `tap()` no-ops and emits nothing. The rest of the
        // replacement (damage removal, combat removal) still applies, which is why the tap is taken
        // separately from the component strip below rather than folded into it.
        val (tappedState, tappedEvent) = tap(healedState, entityId)

        // Strip combat components from the regenerated creature
        var newState = tappedState.updateEntity(entityId) { c ->
            c.without<AttackingComponent>()
                .without<BlockingComponent>()
                .without<BlockedComponent>()
                .without<DamageAssignmentComponent>()
                .without<DamageAssignmentOrderComponent>()
                .without<AttackerOrderComponent>()
        }

        // Clean up cross-references in other creatures' combat components
        // (same logic as RemoveFromCombatExecutor)

        // If the regenerated creature was an attacker, remove it from blockers' BlockingComponent
        if (isAttacking) {
            for ((otherId, components) in newState.entities) {
                val blockingComponent = components.get<BlockingComponent>() ?: continue
                if (entityId in blockingComponent.blockedAttackerIds) {
                    // The blocker stays a blocking creature, blocking nothing (CR 509.1g).
                    val updatedIds = blockingComponent.blockedAttackerIds - entityId
                    newState = newState.updateEntity(otherId) { c -> c.with(BlockingComponent(updatedIds)) }
                }
            }
        }

        // If the regenerated creature was a blocker, remove it from attackers' BlockedComponent.
        // Keep BlockedComponent even if empty — a blocked creature stays blocked per MTG rules
        // (it just deals no combat damage without trample).
        if (isBlocking) {
            val blockedAttackerIds = entity.get<BlockingComponent>()?.blockedAttackerIds ?: emptyList()
            for (attackerId in blockedAttackerIds) {
                val attackerEntity = newState.getEntity(attackerId) ?: continue
                val blockedComponent = attackerEntity.get<BlockedComponent>() ?: continue
                val updatedBlockerIds = blockedComponent.blockerIds - entityId
                newState = newState.updateEntity(attackerId) { c ->
                    c.with(BlockedComponent(updatedBlockerIds))
                }
            }
        }

        return EffectResult.success(newState, tappedEvent)
    }

    /**
     * Check for remove-damage destruction shields (Pyramids) on an entity and consume
     * one if found. Stored as floating effects with the `RemoveDamageShield`
     * modification.
     *
     * @return Pair of (updated state with consumed shield, whether a shield fired)
     */
    fun applyRemoveDamageShields(state: GameState, entityId: EntityId): Pair<GameState, Boolean> {
        val shieldIndex = state.floatingEffects.indexOfFirst { effect ->
            effect.effect.modification is SerializableModification.RemoveDamageShield &&
                entityId in effect.effect.affectedEntities
        }
        if (shieldIndex == -1) return state to false

        val updatedEffects = state.floatingEffects.toMutableList()
        updatedEffects.removeAt(shieldIndex)
        return state.copy(floatingEffects = updatedEffects) to true
    }

    /**
     * Apply the remove-damage destruction replacement: strip the entity's
     * `DamageComponent`. Unlike regeneration, the permanent is NOT tapped and is
     * NOT removed from combat — Pyramids' oracle text replaces destruction only
     * with "remove all damage marked on it".
     */
    fun applyRemoveDamageReplacement(state: GameState, entityId: EntityId): EffectResult {
        return EffectResult.success(DamageUtils.healMarkedDamage(state, entityId))
    }

    /**
     * The Aura whose umbra armor (CR 702.89a) replaces the destruction of [entityId], or null.
     *
     * "If enchanted permanent would be destroyed, instead remove all damage marked on it and destroy
     * this Aura." The keyword lives on the *Aura* and is read through projection, so a conditional
     * self-grant (Dog Umbra) is honoured. Only one Aura is spent per destruction (per the rulings the
     * permanent's controller picks which); the oldest by timestamp is used.
     *
     * @param lookupState the state whose battlefield decides which Auras shield the permanent. For a
     *        destruction that is one of a simultaneous batch (a board wipe, one SBA pass) this is the
     *        state before the batch began: a wipe that destroys both the Aura and its creature still
     *        saves the creature (the Aura is "destroyed in two ways at once"), so an Aura the batch
     *        already moved still counts, and is preferred — spending it costs nothing more.
     */
    fun findUmbraArmorAura(state: GameState, entityId: EntityId, lookupState: GameState = state): EntityId? {
        val projected = lookupState.projectedState
        val candidates = lookupState.getBattlefield().filter { auraId ->
            lookupState.getEntity(auraId)?.get<AttachedToComponent>()?.targetId == entityId &&
                projected.hasSubtype(auraId, "Aura") &&
                projected.hasKeyword(auraId, Keyword.UMBRA_ARMOR)
        }
        if (candidates.isEmpty()) return null
        val battlefield = state.getBattlefield().toSet()
        return candidates.minWith(
            compareBy<EntityId>({ it in battlefield }, {
                lookupState.getEntity(it)?.get<TimestampComponent>()?.timestamp ?: Long.MAX_VALUE
            })
        )
    }

    /** A [ReplaceDestructionWith] that applies: the permanent printing it, its controller, what happens instead. */
    data class DestructionReplacement(
        val hostId: EntityId,
        val controllerId: EntityId,
        val effect: com.wingedsheep.sdk.scripting.effects.Effect
    )

    /**
     * The battlefield [ReplaceDestructionWith] that replaces the destruction of [entityId], or null —
     * "If enchanted land would be destroyed, instead sacrifice this Aura and …" (Crackling Emergence).
     * The filter is read relative to the replacement's host, so `attachedToBySource()` is "enchanted".
     *
     * @param lookupState as for [findUmbraArmorAura]: for one of a simultaneous batch of destructions,
     *        the state before the batch began, so an Aura destroyed by the same wipe still applies.
     */
    fun findDestructionReplacement(
        lookupState: GameState,
        entityId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): DestructionReplacement? {
        val projected = lookupState.projectedState
        for (active in com.wingedsheep.engine.replacement.ActiveReplacements.all(lookupState)) {
            // A host that lost its abilities (or is face down) no longer lists its printed ones in
            // ActiveReplacements; a projected grant it holds still applies.
            val replacement = active.effect as? ReplaceDestructionWith ?: continue
            val context = PredicateContext(controllerId = active.controllerId, sourceId = active.sourceId)
            if (predicateEvaluator.matches(lookupState, projected, entityId, replacement.appliesTo.filter, context)) {
                return DestructionReplacement(active.sourceId, active.controllerId, replacement.replacementEffect)
            }
        }
        return null
    }

    /**
     * Apply a [ReplaceDestructionWith]: [entityId] is not destroyed, and the printed "instead …" is
     * queued as a [PendingReplacementRider] — part of the same replacement, so it runs before
     * anything else happens: at the end of the destroying instruction, or inside the same
     * state-based-action pass ([com.wingedsheep.engine.mechanics.StateBasedActionChecker]).
     */
    fun applyDestructionReplacement(state: GameState, entityId: EntityId, found: DestructionReplacement): GameState =
        state.copy(
            pendingReplacementRiders = state.pendingReplacementRiders + PendingReplacementRider(
                effect = found.effect,
                hostId = found.hostId,
                controllerId = found.controllerId,
                subjectId = entityId
            )
        )

    /**
     * Apply umbra armor's replacement (CR 702.89a): remove all damage marked on [entityId] and destroy
     * [auraId] instead. Not regeneration — the permanent is neither tapped nor removed from combat.
     * The Aura's own destruction is an ordinary one (indestructible, shields and redirects all apply);
     * if it already left the battlefield in the same simultaneous batch, only the heal remains.
     *
     * @param lookupState as for [destroyPermanent], for the Aura's own destruction.
     */
    fun applyUmbraArmor(
        zones: ZoneTransitionService,
        state: GameState,
        entityId: EntityId,
        auraId: EntityId,
        canRegenerate: Boolean = true,
        lookupState: GameState = state
    ): EffectResult {
        val healed = DamageUtils.healMarkedDamage(state, entityId)
        if (auraId !in healed.getBattlefield()) return EffectResult.success(healed)
        // The Aura is destroyed by its own umbra armor ability, so its controller is the destroyer.
        return destroyPermanent(
            zones, healed, auraId, canRegenerate,
            destroyedBy = lookupState.projectedState.getController(auraId),
            lookupState = lookupState
        )
    }

}
