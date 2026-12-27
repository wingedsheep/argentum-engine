package com.wingedsheep.engine.mechanics.stack

import com.wingedsheep.engine.state.components.identity.entryReplacements
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.FaceDownTurnUp
import com.wingedsheep.engine.mechanics.daynight.DayNightService
import com.wingedsheep.engine.mechanics.EmergeCasts
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CastFromHandComponent
import com.wingedsheep.engine.state.permissions.matchesEntersTappedRiders
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.CrewSaddleContributorsComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.SagaComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.WarpedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.FaceDownModeComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.*
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.permissions.removeMayPlayPermissionsForCard
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.MoveTrackedBattlefieldObjectEffect
import com.wingedsheep.sdk.scripting.effects.WarpExileEffect
import com.wingedsheep.sdk.scripting.targets.*

/**
 * Puts a resolving permanent spell onto the battlefield (CR 608.3): turns the stack object into a
 * permanent carrying its cast-time record, applies its enters-with replacements, and registers the
 * delayed triggers its alternative cost promised.
 */
internal class PermanentEntry(
    private val cardRegistry: CardRegistry,
    private val staticAbilityHandler: StaticAbilityHandler,
    private val conditionEvaluator: ConditionEvaluator
) {
    /**
     * Complete the permanent entry to the battlefield (shared between normal resolution and clone continuation).
     *
     * The stack object becomes the permanent (CR 608.3), in stages: it takes on its permanent
     * components and cast-time record ([becomePermanent]), its own and global "enters tapped" /
     * "enters with" replacements apply (CR 614.1c), it takes on its entry designations (Class level,
     * DFC face, Saga lore), and only then is it placed on the battlefield — after which the entry
     * riders that need a real permanent (sneak, Room doors, warp / dash delayed triggers, prepared)
     * run. The [ZoneChangeEvent] leads the returned events.
     */
    internal fun enterPermanentOnBattlefield(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardComponent: CardComponent?,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?
    ): Pair<GameState, List<GameEvent>> {
        // A resolving permanent spell enters under its controller's control (CR 608.3a) unless it
        // says otherwise:
        // "enters under the control of an opponent of your choice" was answered as it resolved,
        // and the answer rides the stack object's as-enters choices; "if a creature would enter
        // under an opponent's control, it enters under your control instead" (Gather Specimens)
        // was settled as it started to resolve, before those choices were asked.
        val controllerId = com.wingedsheep.engine.handlers.effects.ChosenEntryController.of(
            cardDef,
            state.getEntity(spellId)?.get<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()?.chosen,
        ) ?: state.getEntity(spellId)?.get<EntryControllerComponent>()?.playerId
            ?: spellComponent.casterId
        // A cast-this-way entry rider frozen on this spell at cast time (The Tomb of Aclazotz,
        // Kaldring, the Rimestaff).
        // Captured before the `updateEntity` block below strips it; applied on entry further down.
        val castRider =
            state.getEntity(spellId)?.get<com.wingedsheep.engine.state.components.stack.CastThisWayEntryRiderComponent>()

        // For Auras: get the target before removing TargetsComponent. The target is usually a
        // permanent, but "enchant player" Auras (Grievous Wound) attach to a player — both are
        // entities, so AttachedToComponent holds either id (CR 303.4) — and an Aura whose enchant
        // ability names a card in a graveyard (Animate Dead) enters attached to that card
        // (CR 303.4a/608.3c); the enchant state-based action keeps it there while the card matches.
        val auraTargetId = if (cardComponent?.isAura == true) {
            state.getEntity(spellId)?.get<TargetsComponent>()?.targets?.firstOrNull()?.let { target ->
                when (target) {
                    is ChosenTarget.Permanent -> target.entityId
                    is ChosenTarget.Player -> target.playerId
                    is ChosenTarget.Card -> target.cardId
                    else -> null
                }
            }
        } else null

        // Update entity: remove spell components, add permanent components.
        // CR 707.10f: a copy of a permanent spell becomes a token as it resolves.
        // Distinguish from "enters as a copy" effects (Clone, Mockingbird) which set
        // originalCardComponent for the revert-on-leave rule; those produce real
        // permanents, not tokens.
        val copyOf = state.getEntity(spellId)
            ?.get<com.wingedsheep.engine.state.components.identity.CopyOfComponent>()
        val resolvingAsSpellCopy = copyOf != null && copyOf.originalCardComponent == null
        var newState = state.updateEntity(spellId) { c ->
            becomePermanent(state, c, spellId, spellComponent, cardDef, controllerId, resolvingAsSpellCopy, auraTargetId)
        }

        newState = countFaceDownEntry(newState, spellComponent, controllerId)
        newState = scheduleSpellCopyTokenSacrifice(newState, spellId, controllerId)
        newState = registerAuraOnHost(newState, spellId, auraTargetId)
        newState = applyOwnEntersTapped(newState, spellId, spellComponent, cardDef, controllerId)

        // Handle "enters with counters" replacement effects (before adding to battlefield)
        val counterEvents = mutableListOf<GameEvent>()

        // CR 603.2e — an Aura entering attached to its enchant target "becomes attached"; emit the
        // event so attachment triggers (Eriette, the Beguiler) fire.
        if (auraTargetId != null) {
            counterEvents.add(
                com.wingedsheep.engine.core.PermanentAttachedEvent(
                    attachmentId = spellId,
                    attachmentName = cardComponent?.name ?: "Aura",
                    attachedToId = auraTargetId,
                    controllerId = controllerId,
                )
            )
        }

        newState = applyEntryCounterReplacements(
            newState, spellId, spellComponent, cardComponent, cardDef, controllerId, castRider, counterEvents
        )
        // The spell-copy riders have done their job (keywords, sacrifice, starting loyalty); strip
        // them so they don't linger on the permanent.
        newState = newState.updateEntity(spellId) { c ->
            c.without<com.wingedsheep.engine.state.components.stack.SpellCopyTokenRidersComponent>()
        }
        newState = applyEntryDesignations(newState, spellId, spellComponent, cardDef)

        // Add to battlefield — clean up any may-play permission first (mirrors the same
        // cleanup done in resolveNonPermanentSpell before the card goes to the graveyard).
        newState.getEntity(spellId)?.get<com.wingedsheep.engine.mechanics.BestowedComponent>()?.let { bestowed ->
            newState = com.wingedsheep.engine.mechanics.BestowCasts.restoreBaseCharacteristics(newState, spellId)
                .updateEntity(spellId) { it.with(bestowed.copy(entered = true)) }
        }
        newState = newState.removeMayPlayPermissionsForCard(spellId)
        // The spell's controller is the player putting it onto the battlefield, even when it enters
        // under another player's control.
        newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
            .place(newState, controllerId, spellId, putBy = spellComponent.casterId, spellCopy = resolvingAsSpellCopy)

        val spellRef = state.objectRef(spellId)
        val permanentRef = newState.objectRef(spellId)
        if (spellRef != null && permanentRef != null) {
            newState = newState.copy(floatingEffects = newState.floatingEffects.map { floating ->
                val remainder = floating.effect.modification as? SerializableModification.PreventNextDamageLeavingAmount
                if (remainder?.permanentSpell == true && remainder.damageSourceId == spellId &&
                    spellRef in floating.referencedObjects) {
                    return@map floating.copy(
                        effect = floating.effect.copy(modification = remainder.copy(permanentSpell = false)),
                        referencedObjects = floating.referencedObjects.map { if (it == spellRef) permanentRef else it }
                    )
                }
                // A chosen permanent spell remains the chosen damage source as it resolves.
                // Follow just this transition, never a later exit and return of the same card.
                val change = floating.effect.modification
                if (change is SerializableModification.AmplifyDamage && change.nextInstanceOf == spellRef) {
                    return@map floating.copy(effect = floating.effect.copy(
                        modification = change.copy(nextInstanceOf = permanentRef)
                    ))
                }
                if (change is SerializableModification.PreventNextDamageFromSourceShield && change.chosenSourceRef == spellRef) {
                    return@map floating.copy(
                        effect = floating.effect.copy(modification = change.copy(chosenSourceRef = permanentRef)),
                        referencedObjects = floating.referencedObjects.map { if (it == spellRef) permanentRef else it }
                    )
                }
                val shieldedAgainst = when (change) {
                    is SerializableModification.PreventAllDamageDealtBy -> spellId.takeIf { it in floating.effect.affectedEntities }
                    is SerializableModification.PreventNextDamageInstanceFromSource -> change.damageSourceId
                    is SerializableModification.PreventAllDamageFromSource -> change.damageSourceId
                    is SerializableModification.PreventNextDamage -> change.onlyFromSource
                    else -> null
                }
                if (shieldedAgainst == spellId && spellRef in floating.referencedObjects) {
                    return@map floating.copy(
                        referencedObjects = floating.referencedObjects.map { if (it == spellRef) permanentRef else it }
                    )
                }
                val mod = change as? SerializableModification.RedirectNextDamage
                val chosen = mod?.chosenSource
                if (chosen?.permanentSpell == true && chosen.reference == spellRef) {
                    floating.copy(effect = floating.effect.copy(modification = mod.copy(
                        chosenSource = chosen.copy(reference = permanentRef, permanentSpell = false)
                    )))
                } else floating
            })
        }

        // The Saga's entry lore counters (CR 714.3a / 714.3b), placed in [applyEntryDesignations]:
        // emit the CountersAddedEvent chapter detection reads, from every entry path (including the
        // as-enters-choice resumers, which is where a read-ahead Saga enters).
        if (cardDef != null && !spellComponent.castFaceDown && cardDef.isSaga) {
            // A placement replacement can cut the entry lore counters to none — then nothing was
            // put on it and there's no event.
            val loreCount = newState.getEntity(spellId)?.get<CountersComponent>()
                ?.getCount(CounterType.LORE) ?: 0
            if (loreCount > 0) {
                newState = com.wingedsheep.engine.handlers.effects.DamageUtils
                    .markCounterOnControlledPermanent(newState, spellId, CounterType.LORE, entering = true)
                // CR 122.6a — the entering Saga's controller puts its entry counters on it.
                counterEvents.add(CountersAddedEvent(spellId, CounterType.LORE, loreCount, cardDef.name, placedBy = controllerId))
            }
        }

        newState = applyGlobalEntersTapped(newState, spellId, spellComponent, cardDef, controllerId, castRider)
        newState = enterSneakAttacking(newState, spellId, spellComponent, controllerId)
        addCastFaceDoorUnlockedEvents(newState, spellId, cardComponent, controllerId, counterEvents)
        newState = scheduleWarpExile(newState, spellId, spellComponent, cardComponent, controllerId)
        newState = scheduleDashReturn(newState, spellId, spellComponent, cardComponent, controllerId)
        if (spellComponent.wasBlitzed) {
            newState = scheduleCastSacrifice(newState, spellId, cardComponent, controllerId, Step.END)
        }
        if (!resolvingAsSpellCopy) spellComponent.flashSacrificeAtStep?.let { step ->
            newState = scheduleCastSacrifice(newState, spellId, cardComponent, spellComponent.casterId, step,
                sacrificedByItsController = true)
        }
        newState = enterPreparedIfKeyworded(newState, spellId, spellComponent, cardDef, controllerId)
        newState = grantEntryKeywords(newState, spellId, spellComponent, controllerId)
        // The rest of an as-enters creature choice ("…, you may exchange his text box and another
        // creature's"), read off the card it entered as: a replacement rider, run before trigger
        // detection. A face-down entry has no abilities (CR 708.2).
        if (!spellComponent.castFaceDown) {
            newState = com.wingedsheep.engine.handlers.effects.EntryRiderReplacements.queueOwnChoiceRiders(
                newState, spellId, controllerId,
                newState.getEntity(spellId)?.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) })
        }

        // Entry precedes the counters placed on that battlefield object.
        counterEvents.add(0, ZoneChangeEvent(
            spellId, nameVisibleToAll(newState, spellId, cardComponent?.name ?: "Unknown"),
            Zone.STACK, Zone.BATTLEFIELD, cardComponent?.ownerId ?: controllerId,
            putOntoBattlefieldBy = spellComponent.casterId.takeIf { it != (cardComponent?.ownerId ?: controllerId) },
            xValue = spellComponent.xValue,
            // An "enters as a copy" spell (Clone) enters under the copied name; say what it was.
            copyOfOriginalName = copyOf?.originalCardComponent?.name?.takeIf { it != cardComponent?.name },
            enteredBattlefieldTimestamp = newState.getEntity(spellId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()?.timestamp,
            oldObject = state.objectRef(spellId), newObject = newState.objectRef(spellId),
        ))
        return newState to counterEvents
    }

    /**
     * The keywords frozen onto the spell (Hall of the Bandit Lord's mana rider "it gains haste",
     * Tyvar Kell's emblem "it gains haste until end of turn") become grants on the permanent, each
     * for its own duration; leaving the battlefield ends them (CR 400.7).
     */
    private fun grantEntryKeywords(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        controllerId: EntityId,
    ): GameState = spellComponent.entryKeywordGrants.fold(state) { acc, grant ->
        acc.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.GrantKeyword(grant.keyword),
            affectedEntities = setOf(spellId),
            duration = grant.duration,
            context = EffectContext(sourceId = grant.sourceId ?: spellId, controllerId = controllerId)
        )
    }

    // -------------------------------------------------------------------------
    // Becoming a permanent: the components the stack object trades its spell components for
    // -------------------------------------------------------------------------

    /**
     * Update the resolving stack object [c] into a permanent: remove the spell components, add the
     * permanent components, and carry over everything the permanent remembers about how it was cast.
     * [state] is the pre-entry state the face-down cast mode is read from.
     */
    private fun becomePermanent(
        state: GameState,
        c: ComponentContainer,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        controllerId: EntityId,
        resolvingAsSpellCopy: Boolean,
        auraTargetId: EntityId?
    ): ComponentContainer {
        var updated = c.without<SpellOnStackComponent>()
            .without<TargetsComponent>()
            // A keyword stamped on the spell lasts only while it's a spell; one meant to outlast the
            // stack was frozen into entryKeywordGrants and is granted to the permanent instead.
            .without<com.wingedsheep.engine.state.components.stack.SpellGrantedKeywordsComponent>()
            .without<com.wingedsheep.engine.state.components.stack.CastThisWayEntryRiderComponent>()
            .without<EntryControllerComponent>()
            // The crew/saddle record outlives the permanent as last-known information; a recast
            // card is a new object nothing has crewed (CR 400.7).
            .without<CrewSaddleContributorsComponent>()
            .with(ControllerComponent(controllerId))

        if (resolvingAsSpellCopy) {
            updated = updated.with(TokenComponent)
        }

        // If cast face-down (morph / disguise), add FaceDownComponent and strip any
        // RevealedToComponent from hand-peek effects (zone change = new object).
        // MorphDataComponent was already added when the spell was cast; the mode marker is
        // what carries disguise's ward {2} (CR 702.168a) and the face-down art.
        if (spellComponent.castFaceDown) {
            updated = updated.with(FaceDownComponent)
                .without<RevealedToComponent>()
            val castDef = state.getEntity(spellId)?.get<CardComponent>()
                ?.let { cardRegistry.getCard(it.cardDefinitionId) }
            FaceDownTurnUp.castMode(castDef)?.let { updated = updated.with(FaceDownModeComponent(it)) }
            // Illusionary Mask's rider belongs to "the creature that spell becomes as it resolves".
            if (spellComponent.turnsFaceUpInstead) {
                updated = com.wingedsheep.engine.mechanics.FaceUpInstead.stamp(updated, staticAbilityHandler, cardRegistry)
            }
        }

        // All permanents enter summoning sick (CR 302.6 / 508.1a — the control-continuity
        // check is about the permanent, not whether it was a creature the whole turn). Vehicles
        // and animated lands that become creatures mid-turn must inherit the marker too.
        // Downstream checks gate on isCreature/{T}-cost so this is harmless for lands and
        // non-creature artifacts until they become creatures (Crew, animate-land, etc.).
        updated = updated.with(SummoningSicknessComponent)

        // Track that this permanent entered the battlefield this turn
        updated = updated.with(EnteredThisTurnComponent)

        updated = withCastOriginMarkers(updated, spellComponent, cardDef)
        updated = withCastChoices(updated, spellComponent, resolvingAsSpellCopy)
        // A payment of delve or escape links those cards to the resolving permanent. A card
        // that left exile and came back while the spell was on the stack is a new object.
        val exiled = spellComponent.escapedWith.ifEmpty { spellComponent.delvedCards }
        if (!resolvingAsSpellCopy && exiled.isNotEmpty()) {
            val linked = exiled.filter { (card, stamp) ->
                state.objectRef(card)?.generation == stamp
            }.keys.toList()
            updated = updated.with(com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent(linked))
        }
        updated = withAlternativeCostMarkers(updated, spellComponent, cardDef)
        updated = withRoomDoors(updated, spellComponent, cardDef)
        updated = withCastRecord(updated, spellComponent)

        // Add continuous effects from static abilities (but not for face-down creatures)
        if (!spellComponent.castFaceDown) {
            updated = staticAbilityHandler.addContinuousEffectComponent(updated)
            updated = staticAbilityHandler.addReplacementEffectComponent(updated)
        }

        // Aura attachment: add AttachedToComponent pointing to the target
        if (auraTargetId != null) {
            updated = updated.with(
                com.wingedsheep.engine.state.components.battlefield.AttachedToComponent(auraTargetId)
            )
        }

        // CR 707.10f token-copy riders: a copy of a permanent spell that carried added keywords
        // (e.g. "the copy gains haste", Choreographed Sparks) bakes them onto the resulting
        // token's base keywords for its whole life on the battlefield.
        val copyRiders = updated.get<com.wingedsheep.engine.state.components.stack.SpellCopyTokenRidersComponent>()
        if (copyRiders != null && copyRiders.addedKeywords.isNotEmpty()) {
            val card = updated.get<CardComponent>()
            if (card != null) {
                updated = updated.with(card.copy(baseKeywords = card.baseKeywords + copyRiders.addedKeywords))
            }
        }

        return updated
    }

    /** The zone the permanent was cast from, for "if it was cast from …" payoffs. */
    private fun withCastOriginMarkers(
        container: ComponentContainer,
        spellComponent: SpellOnStackComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?
    ): ComponentContainer {
        var updated = container
        if (spellComponent.castFromZone != null) {
            updated = updated.with(
                com.wingedsheep.engine.state.components.battlefield.WasCastComponent(
                    castBy = spellComponent.castBy,
                    // Offering shares emerge's cost payment path but is a different keyword.
                    sacrificed = spellComponent.sacrificedPermanents,
                    castUsing = when (val cost = spellComponent.alternativeCost) {
                        AlternativeCostType.EMERGE ->
                            Keyword.EMERGE.takeIf { EmergeCasts.printedEmerge(cardDef)?.offeringType == null }
                        else -> cost?.castUsing
                    }
                )
            )
        }
        // Track if this permanent was cast from hand (for cards like Phage the Untouchable)
        if (spellComponent.castFromZone == Zone.HAND) {
            updated = updated.with(CastFromHandComponent)
        }

        // Track if this permanent was cast from a graveyard (for triggers that care about
        // creatures cast from graveyard — e.g., Twilight Diviner).
        if (spellComponent.castFromZone == Zone.GRAVEYARD) {
            updated = updated.with(com.wingedsheep.engine.state.components.battlefield.CastFromGraveyardComponent)
        }

        // Track if this permanent was cast from a library ("if you cast it from your library").
        if (spellComponent.castFromZone == Zone.LIBRARY) {
            updated = updated.with(com.wingedsheep.engine.state.components.battlefield.CastFromLibraryComponent)
        }

        // Track if this permanent was cast from exile (impulse draws, plot/foretell, an
        // adventurer's permanent half, linked-exile grants) — Extraordinary Journey.
        if (spellComponent.castFromZone == Zone.EXILE) {
            updated = updated.with(com.wingedsheep.engine.state.components.battlefield.CastFromExileComponent)
        }
        return updated
    }

    private fun withCastChoices(
        container: ComponentContainer,
        spellComponent: SpellOnStackComponent,
        resolvingAsSpellCopy: Boolean,
    ): ComponentContainer {
        var updated = container
        // Carry the cast-time choices durably onto the permanent (CR 601.2b choices ride the
        // stable entity onto the battlefield) so triggered/activated abilities can read "the X
        // / color / type / kicked-ness this was cast with" via DynamicAmount.CastX /
        // DynamicAmount.CastChoice / Conditions.CastChoice* for its whole life on the
        // battlefield, with no counter laundering. The bag is stripped when the permanent leaves
        // the battlefield (new object, CR 400.7) — see ZoneMovementUtils.stripBattlefieldComponents.
        //
        // Merge the *as-it-enters* choices already written by the EntersWithChoice resumers
        // (color/type/mode/…) with the *as-it-was-cast* choices carried on the stack object
        // (X / kicked / blight) into one CastChoicesComponent.
        val entered = updated.get<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()
        var bag = entered ?: com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent()
        spellComponent.xValue?.let { bag = bag.copy(x = it) }
        spellComponent.chosenCreatureType?.let { type ->
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.CREATURE_TYPE,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.TextChoice(type)
            )
        }
        spellComponent.additionalCostChoices.forEach { (slot, index) ->
            bag = bag.withChoice(slot, com.wingedsheep.engine.state.components.battlefield.ChoiceValue.NumberChoice(index))
        }
        // The optional additional cost declared while casting (kicker → KICKED, bargain →
        // BARGAINED, CR 702.166b) marks the permanent under its own slot, so a bargained
        // permanent's "if it was bargained" enters trigger reads true while a kicker payoff
        // reading KICKED still reads false.
        spellComponent.declaredCostSlot?.let { slot ->
            bag = bag.withChoice(
                slot,
                spellComponent.additionalCostChoices[slot]?.let {
                    com.wingedsheep.engine.state.components.battlefield.ChoiceValue.NumberChoice(it)
                } ?: com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // Sneak (CR 702.190): durably mark the permanent so Conditions.SneakCostWasPaid
        // reads "its sneak cost was paid" for its whole life on the battlefield.
        if (spellComponent.wasSneaked) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.SNEAK,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // Web-slinging (CR 702.188): durably mark the permanent so Conditions.WebSlungCostWasPaid
        // reads "it was cast using web-slinging" for its whole life, and carry the returned
        // creature's mana value (CR 118.9c) so a rider like Scarlet Spider, Ben Reilly can enter
        // with that many +1/+1 counters via DynamicAmount.CastChoice(WEB_SLUNG_RETURNED_MV).
        if (spellComponent.wasWebSlung) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.WEB_SLUNG,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            ).withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.WEB_SLUNG_RETURNED_MV,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.NumberChoice(
                    spellComponent.webSlungReturnedManaValue
                )
            )
        }
        // Mayhem (CR 702.187): durably mark a permanent cast from the graveyard for its
        // mayhem cost so Conditions.MayhemCostWasPaid reads it for the permanent's whole
        // life. (Note: mayhem does NOT exile the spell on resolution — a permanent just
        // enters the battlefield here via the normal permanent-resolution path.)
        if (spellComponent.wasMayhem) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.MAYHEM_CAST,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // Escape (CR 702.138b): a permanent whose spell was cast from the graveyard with escape
        // "escaped" — durably mark it so Conditions.Escaped reads true for its whole life
        // (Phlage's "sacrifice it unless it escaped", "escapes with a +1/+1 counter").
        if (spellComponent.alternativeCost == com.wingedsheep.engine.core.AlternativeCostType.ESCAPE) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.ESCAPED,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // Surge (CR 702.117a): durably mark a permanent cast for its surge cost so
        // Conditions.SurgeCostWasPaid reads it for the permanent's whole life (Reckless
        // Bushwhacker's "when this creature enters, if its surge cost was paid").
        if (spellComponent.alternativeCost == com.wingedsheep.engine.core.AlternativeCostType.SURGE) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.SURGE_CAST,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // Prowl (CR 702.76a): the same durable mark for Conditions.ProwlCostWasPaid (Latchkey
        // Faerie's "when this creature enters, if its prowl cost was paid").
        if (spellComponent.alternativeCost == com.wingedsheep.engine.core.AlternativeCostType.PROWL) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.PROWL_CAST,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // A card's own priced cast-from-zone permission (Worldheart Phoenix's "by paying
        // {W}{U}{B}{R}{G} rather than paying its mana cost"): durably mark the permanent so
        // Conditions.SelfZoneCostWasPaid reads it for the permanent's whole life.
        if (spellComponent.alternativeCost == com.wingedsheep.engine.core.AlternativeCostType.SELF_ZONE) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.SELF_ZONE_COST_PAID,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // A card's own alternative cost (CR 118.9): durably mark the permanent so
        // Conditions.SelfAlternativeCostWasPaid reads it for the permanent's whole life.
        if (spellComponent.alternativeCost == com.wingedsheep.engine.core.AlternativeCostType.SELF_ALTERNATIVE) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.SELF_ALTERNATIVE_COST_PAID,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // Waterbend (Avatar): durably mark a permanent cast with its (optional) waterbend
        // cost paid so Conditions.WaterbendWasPaid reads it for the permanent's whole life.
        if (spellComponent.wasWaterbendPaid) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.WATERBEND_PAID,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            )
        }
        // Gift (CR 702.174a–b): the promise was elected as an additional cost while casting,
        // so the permanent carries both the flag and the promised opponent durably. Its gift
        // trigger ("when this permanent enters, if its gift cost was paid, …") and any
        // "if the gift was(n't) promised" rider read them back through
        // Conditions.GiftWasPromised / Player.ChosenOpponent — no resolution-time question.
        spellComponent.giftRecipient?.let { recipient ->
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.GIFT_PROMISED,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.Flag
            ).withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.OPPONENT,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.EntityChoice(recipient)
            )
        }
        // Convoke (CR 702.51c): the creatures that convoked the spell, for "the number of creatures
        // that convoked it" and "each creature that convoked it" for the permanent's whole life.
        if (spellComponent.convokedCreatures.isNotEmpty()) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.CONVOKED_CREATURES,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.EntitiesChoice(
                    spellComponent.convokedCreatures
                )
            )
        }
        // Delve (CR 702.66a): the cards exiled to pay it, for "if a creature card with flying was
        // exiled with this creature's delve ability" (Soulflayer) for the permanent's whole life.
        if (spellComponent.delvedCards.isNotEmpty()) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.DELVED_CARDS,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.EntitiesChoice(
                    spellComponent.delvedCards
                )
            )
        }
        if (spellComponent.additionalCostBlightAmount > 0) {
            bag = bag.withChoice(
                com.wingedsheep.sdk.scripting.ChoiceSlot.BLIGHT_AMOUNT,
                com.wingedsheep.engine.state.components.battlefield.ChoiceValue.NumberChoice(
                    spellComponent.additionalCostBlightAmount
                )
            )
        }
        // "As you cast this spell" captures (CR 601.2i) — "if you controlled a Dragon as you cast
        // this spell" — frozen on the spell as it was cast, carried onto the permanent it becomes so
        // its enters trigger / enters-with replacement reads them via DynamicAmount.CapturedAtCast.
        // A copy of a permanent spell wasn't cast (CR 707.10f makes it a token), so its token gets
        // none: per the DTK rulings only a revealed Dragon, never a controlled one, earns its bonus.
        if (!resolvingAsSpellCopy && spellComponent.castTimeValues.isNotEmpty()) {
            bag = bag.copy(castTimeValues = spellComponent.castTimeValues)
        }
        if (bag.x != null || bag.chosen.isNotEmpty() || bag.castTimeValues.isNotEmpty()) {
            updated = updated.with(bag)
        }
        return updated
    }

    /** Markers for the alternative cost the permanent was cast for — warp, dash, evoke, impending. */
    private fun withAlternativeCostMarkers(
        container: ComponentContainer,
        spellComponent: SpellOnStackComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?
    ): ComponentContainer {
        var updated = container
        // Track if this permanent was cast for its warp cost
        if (spellComponent.wasWarped) {
            updated = updated.with(WarpedComponent)
        }

        // Track if this permanent was cast for its dash cost (CR 702.109a — grants haste
        // live off this marker; see DashedComponent's doc).
        if (spellComponent.wasDashed) {
            updated = updated.with(com.wingedsheep.engine.state.components.battlefield.DashedComponent)
        }

        // Track if this permanent's blitz cost was paid (CR 702.152a — haste and the dies-draw
        // trigger live off this marker; see BlitzedComponent's doc).
        if (spellComponent.wasBlitzed) {
            updated = updated.with(com.wingedsheep.engine.state.components.battlefield.BlitzedComponent)
        }

        // Track if this permanent was cast for its evoke cost
        if (spellComponent.wasEvoked) {
            updated = updated.with(com.wingedsheep.engine.state.components.battlefield.EvokedComponent)
        }

        // Impending (CR 702.176a): a permanent cast for its impending cost enters with
        // N time counters. The "isn't a creature" static and the end-step removal trigger
        // both gate on impending-cost-paid AND has-time-counter, so we stamp a
        // CastForImpendingComponent marker that survives the countdown — without it, a
        // normally-cast permanent that gained a time counter from some other effect
        // would incorrectly stop being a creature.
        if (spellComponent.wasImpending) {
            val impendingTime = cardDef?.keywordAbilities
                ?.filterIsInstance<KeywordAbility.Impending>()
                ?.firstOrNull()?.time ?: 0
            if (impendingTime > 0) {
                // The N time counters themselves are placed with the other entry counters
                // (applyEntryCounterReplacements), so the placement replacements see them.
                updated = updated
                    .with(com.wingedsheep.engine.state.components.battlefield.CastForImpendingComponent)
            }
        }
        return updated
    }

    private fun withRoomDoors(
        container: ComponentContainer,
        spellComponent: SpellOnStackComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?
    ): ComponentContainer {
        // For Rooms, attach a RoomComponent recording every face's unlock data and the door-state
        // designation set. The cast face enters unlocked (CR 709.5d); other halves are locked. The
        // half's stack-only characteristics (CR 709.3b) end here: the ability bake that follows
        // gives the permanent the cost and colors of its unlocked halves.
        if (cardDef == null || !cardDef.isRoom) {
            return container.without<com.wingedsheep.engine.state.components.identity.RoomComponent>()
        }
        val original = container.get<com.wingedsheep.engine.mechanics.SplitSpellCharacteristicsComponent>()?.original
        val card = if (original != null) {
            container.with(original).without<com.wingedsheep.engine.mechanics.SplitSpellCharacteristicsComponent>()
        } else {
            // A copy of the spell records no original; only its text was narrowed to the cast half.
            container.get<CardComponent>()?.let { container.with(it.copy(oracleText = cardDef.oracleText)) } ?: container
        }
        return card.with(com.wingedsheep.engine.mechanics.RoomCharacteristics.enteringDoors(cardDef, spellComponent.faceIndex))
    }

    private fun withCastRecord(
        container: ComponentContainer,
        spellComponent: SpellOnStackComponent
    ): ComponentContainer {
        // A record from an earlier cast of this card must not outlive it (a free recast stamps none).
        var updated = container.without<com.wingedsheep.engine.state.components.battlefield.CastRecordComponent>()
        // Record mana colors and provenance spent to cast (for mana-spent-gated triggers and
        // enters-the-battlefield "for each mana from a [subtype] spent to cast it" payoffs).
        if (spellComponent.manaSpentWhite > 0 || spellComponent.manaSpentBlue > 0 ||
            spellComponent.manaSpentBlack > 0 || spellComponent.manaSpentRed > 0 ||
            spellComponent.manaSpentGreen > 0 || spellComponent.manaSpentColorless > 0 ||
            spellComponent.manaSpentBySubtype.isNotEmpty() || spellComponent.manaSpentByCardType.isNotEmpty() ||
            spellComponent.manaSpentSnow > 0) {
            updated = updated.with(com.wingedsheep.engine.state.components.battlefield.CastRecordComponent(
                whiteSpent = spellComponent.manaSpentWhite,
                blueSpent = spellComponent.manaSpentBlue,
                blackSpent = spellComponent.manaSpentBlack,
                redSpent = spellComponent.manaSpentRed,
                greenSpent = spellComponent.manaSpentGreen,
                colorlessSpent = spellComponent.manaSpentColorless,
                manaSpentBySubtype = spellComponent.manaSpentBySubtype,
                manaSpentByCardType = spellComponent.manaSpentByCardType,
                snowSpent = spellComponent.manaSpentSnow
            ))
        }
        return updated
    }

    // -------------------------------------------------------------------------
    // Before the permanent is placed: trackers, attachment, enters-tapped and enters-with
    // -------------------------------------------------------------------------

    private fun countFaceDownEntry(
        state: GameState,
        spellComponent: SpellOnStackComponent,
        controllerId: EntityId
    ): GameState {
        var newState = state
        // "A face-down creature entered the battlefield under your control this turn" (Tunnel
        // Tipster, Oblivious Bookworm). The per-player counter is also bumped by the
        // MoveToZone/MoveCollection face-down paths (manifest, cloak) in ZoneTransitionService;
        // a morph/disguise *cast* resolves through here instead and never touches that service,
        // so without this the tracker would miss the most common face-down entry of all.
        // Cleared at the turn boundary by CleanupPhaseManager.
        if (spellComponent.castFaceDown) {
            newState = newState.updateEntity(controllerId) { playerContainer ->
                val existing = playerContainer
                    .get<com.wingedsheep.engine.state.components.player.PermanentEnteredFaceDownThisTurnComponent>()
                    ?: com.wingedsheep.engine.state.components.player.PermanentEnteredFaceDownThisTurnComponent()
                playerContainer.with(
                    com.wingedsheep.engine.state.components.player
                        .PermanentEnteredFaceDownThisTurnComponent(existing.count + 1)
                )
            }
        }
        return newState
    }

    private fun scheduleSpellCopyTokenSacrifice(
        state: GameState,
        spellId: EntityId,
        controllerId: EntityId
    ): GameState {
        var newState = state
        // CR 707.10f token-copy riders: register the delayed "sacrifice this token" trigger after
        // the permanent enters. The token shares the resolving spell-copy's entity id, so the
        // delayed trigger targets `spellId` directly.
        val copyRiders = newState.getEntity(spellId)
            ?.get<com.wingedsheep.engine.state.components.stack.SpellCopyTokenRidersComponent>()
        val sacrificeStep = copyRiders?.sacrificeAtStep
        if (sacrificeStep != null) {
            val sourceName = newState.getEntity(spellId)?.get<CardComponent>()?.name ?: "Unknown"
            val (triggerId, allocatedState) = newState.newRoutingId()
            newState = allocatedState.addDelayedTrigger(
                DelayedTriggeredAbility(
                    id = triggerId,
                    effect = com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect(
                        com.wingedsheep.sdk.scripting.targets.EffectTarget.SpecificEntity(spellId)
                    ),
                    fireAtStep = sacrificeStep,
                    sourceId = spellId,
                    objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(captured = true,
                        origin = newState.objectRef(spellId), source = newState.objectRef(spellId)),
                    sourceName = sourceName,
                    controllerId = controllerId,
                    fireOnPlayerId = if (copyRiders.sacrificeOnlyOnControllersTurn) controllerId else null
                )
            )
        }
        return newState
    }

    private fun registerAuraOnHost(state: GameState, spellId: EntityId, auraTargetId: EntityId?): GameState {
        var newState = state
        // Aura: add reverse AttachmentsComponent on the enchanted permanent
        if (auraTargetId != null) {
            newState = newState.updateEntity(auraTargetId) { container ->
                val existing = container.get<com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent>()
                val updatedIds = (existing?.attachedIds ?: emptyList()) + spellId
                container.with(com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent(updatedIds))
            }
        }
        return newState
    }

    private fun applyOwnEntersTapped(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        controllerId: EntityId
    ): GameState {
        var newState = state
        // Handle "enters the battlefield tapped" replacement effect
        // Note: payLifeCost shock lands are handled in resolvePermanentSpell before this method is called.
        if (cardDef != null && !spellComponent.castFaceDown) {
            val entersTapped = cardDef.entryReplacements(state, spellId).filterIsInstance<EntersTapped>().firstOrNull()
            if (entersTapped != null && entersTapped.payLifeCost == null) {
                val shouldEnterTapped = if (entersTapped.unlessCondition != null) {
                    val context = EffectContext(
                        sourceId = spellId,
                        controllerId = controllerId,
                    )
                    !conditionEvaluator.evaluate(
                        newState, entersTapped.unlessCondition!!, context
                    )
                } else {
                    true
                }
                if (shouldEnterTapped) {
                    newState = newState.updateEntity(spellId) { c -> c.with(TappedComponent) }
                }
            }
        }
        return newState
    }

    /**
     * The counters the permanent enters with (CR 614.1c): its own and global enters-with
     * replacements, a graveyard-cast rider, and a planeswalker's or battle's intrinsic entry
     * counters. Appends the resulting events to [counterEvents].
     */
    private fun applyEntryCounterReplacements(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardComponent: CardComponent?,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        controllerId: EntityId,
        castRider: com.wingedsheep.engine.state.components.stack.CastThisWayEntryRiderComponent?,
        counterEvents: MutableList<GameEvent>
    ): GameState {
        var newState = state
        if (cardDef != null) {
            val totalManaSpent = spellComponent.manaSpentWhite + spellComponent.manaSpentBlue +
                spellComponent.manaSpentBlack + spellComponent.manaSpentRed +
                spellComponent.manaSpentGreen + spellComponent.manaSpentColorless
            val (counterState, events) = applyEntersWithReplacements(
                newState, spellId, cardDef, controllerId, spellComponent.xValue, totalManaSpent,
                grantedReplacements = spellComponent.entryReplacementGrants,
                enteringSpell = spellComponent,
                faceDown = spellComponent.castFaceDown
            )
            newState = counterState
            counterEvents.addAll(events)
        }

        // The Tomb of Aclazotz cast-this-way entry rider: a creature cast from the graveyard under
        // its grant enters with a finality counter and gains "Vampire" in addition to its other
        // types. Applied after the printed enters-with replacements so both stack cleanly (CR 614).
        if (castRider != null && !spellComponent.castFaceDown) {
            val (riderState, riderEvents) =
                com.wingedsheep.engine.handlers.effects.EntersWithReplacements.applyCastFromGraveyardRider(
                    newState, spellId, controllerId,
                    castRider.entersWithCounter, castRider.addedSubtype,
                    castRider.grantedAbility,
                    exileOnLeave = castRider.exileOnLeave,
                    predicateEvaluator = conditionEvaluator.predicates
                )
            newState = riderState
            counterEvents.addAll(riderEvents)
        }

        // Counters owed to the permanent: bought while casting (Chorus of the Conclave: "that
        // creature enters with that many additional +1/+1 counters on it"), or put on the spell
        // while it was on the stack (Runadi, Jade Orb of Dragonkind). Recorded on the spell, so they
        // arrive even if whatever granted them has since left the battlefield. Placed through the
        // shared entry-counter path so counter-modifying replacements see them (CR 122.6).
        for (owed in spellComponent.additionalEntryCounters) {
            if (owed.count <= 0) continue
            val (owedState, owedEvents) = com.wingedsheep.engine.handlers.effects.EntersWithReplacements.placeEntryCounters(
                newState, spellId,
                owed.counterType, owed.count,
                controllerId, cardComponent?.name ?: "",
                predicateEvaluator = conditionEvaluator.predicates
            )
            newState = owedState
            counterEvents.addAll(owedEvents)
        }

        // Impending (CR 702.176a): "If you chose to pay this permanent's impending cost, it enters
        // with N time counters on it" — entry counters like any other (CR 122.6).
        if (spellComponent.wasImpending && cardDef != null) {
            val impendingTime = cardDef.keywordAbilities
                .filterIsInstance<KeywordAbility.Impending>()
                .firstOrNull()?.time ?: 0
            if (impendingTime > 0) {
                val (impendingState, impendingEvents) = EntersWithReplacements.placeEntryCounters(
                    newState, spellId, CounterType.TIME, impendingTime,
                    controllerId, cardComponent?.name ?: "",
                    predicateEvaluator = conditionEvaluator.predicates
                )
                newState = impendingState
                counterEvents.addAll(impendingEvents)
            }
        }

        // Handle the intrinsic entry counters of a planeswalker (starting loyalty, CR 306.5b) or a
        // battle (printed defense, CR 310.4b). This is the cast pipeline's entry point for those
        // intrinsic entry replacements — it runs here, while the permanent is still on the stack,
        // because resolution places permanents via addToZone rather than
        // ZoneTransitionService.moveToZone. Every other entry reaches the same shared
        // placeEntryCounters call through ZoneMovementUtils.applyIntrinsicEntryCountersIfNeeded.
        // A spell copy may enter with a starting loyalty other than the printed one (casualty X's
        // "the copy has starting loyalty X", CR 707.10f). Failing that, a copy exception's
        // "its starting loyalty is N" carried as a copiable value — a Clone entering as a copy of
        // Jace, Mirror Mage's token starts at 1 — wins over the printed loyalty.
        val spellEntity = newState.getEntity(spellId)
        val copyStartingLoyalty = spellEntity
            ?.get<com.wingedsheep.engine.state.components.stack.SpellCopyTokenRidersComponent>()?.startingLoyalty
            ?: spellEntity?.get<CardComponent>()?.startingLoyaltyOverride
        val intrinsicEntryCounters = if (cardDef != null && !spellComponent.castFaceDown) {
            when {
                // Compleated (CR 702.150a): two fewer loyalty counters for each Phyrexian mana
                // symbol the caster paid with life.
                cardDef.startingLoyalty != null -> {
                    val lifePips = if (Keyword.COMPLEATED in cardDef.keywords) spellComponent.phyrexianLifePips else 0
                    // Printed loyalty X (Nissa, Steward of Elements) is the X chosen for the
                    // spell it resolved from (CR 107.3m); a spell copy carries the same X.
                    val printed = copyStartingLoyalty
                        ?: if (cardDef.loyaltyIsX) spellComponent.xValue ?: 0 else cardDef.startingLoyalty!!
                    CounterType.LOYALTY to (printed - 2 * lifePips).coerceAtLeast(0)
                }
                cardDef.startingDefense != null ->
                    com.wingedsheep.engine.mechanics.battle.Battles.DEFENSE_COUNTER to cardDef.startingDefense!!
                else -> null
            }
        } else null
        if (intrinsicEntryCounters != null) {
            val (entryCounterState, entryCounterEvents) = EntersWithReplacements.placeEntryCounters(
                newState, spellId, intrinsicEntryCounters.first, intrinsicEntryCounters.second,
                controllerId, cardComponent?.name ?: "",
                predicateEvaluator = conditionEvaluator.predicates
            )
            newState = entryCounterState
            counterEvents.addAll(entryCounterEvents)
        }
        return newState
    }

    /** The designations a Class, a double-faced card and a Saga enter with. */
    private fun applyEntryDesignations(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?
    ): GameState {
        var newState = state
        // Handle Class entering the battlefield (Rule 716)
        // Add ClassLevelComponent starting at level 1
        if (cardDef != null && !spellComponent.castFaceDown && cardDef.isClass) {
            newState = newState.updateEntity(spellId) { c ->
                c.with(ClassLevelComponent(currentLevel = 1))
            }
        }

        // Handle double-faced cards entering the battlefield (Rule 712)
        // A resolving DFC spell enters with the same face that was up on the stack (Rule 712.13).
        if (cardDef != null && !spellComponent.castFaceDown && cardDef.isDoubleFaced) {
            val backFace = cardDef.backFace!!
            newState = newState.updateEntity(spellId) { c ->
                c.with(
                    com.wingedsheep.engine.state.components.identity.DoubleFacedComponent(
                        frontCardDefinitionId = cardDef.name,
                        backCardDefinitionId = backFace.name,
                        currentFace = com.wingedsheep.engine.state.components.identity.DoubleFacedComponent.Face.FRONT
                    )
                )
            }

            newState = DayNightService.applyDayboundEntry(newState, cardRegistry, spellId)
        }

        // Handle Saga entering the battlefield (Rule 714.3a)
        // Add SagaComponent and initial lore counter (triggers chapter I detection)
        if (cardDef != null && !spellComponent.castFaceDown && cardDef.isSaga) {
            val entering = newState.getEntity(spellId)
            val current = entering?.get<CountersComponent>() ?: CountersComponent()
            // One lore counter (CR 714.3a), or the read-ahead chosen number (CR 714.3b) — counters
            // it's given as it enters, so the placement replacements apply (CR 122.6).
            val loreCount = com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils.applyCounterPlacementModifiers(
                newState, spellId, CounterType.LORE,
                entering?.let { com.wingedsheep.engine.handlers.effects.ZoneMovementUtils.sagaEntryLoreCount(it) } ?: 1,
                // CR 122.6a — the entering permanent's controller puts the counters on it.
                placerId = entering?.get<com.wingedsheep.engine.state.components.identity.ControllerComponent>()?.playerId
                    ?: spellComponent.casterId,
                predicateEvaluator = conditionEvaluator.predicates, byEffect = true
            )
            val sagaComponent = SagaComponent(triggeredChapters = (1..loreCount).toSet())
            newState = newState.updateEntity(spellId) { c ->
                c.with(sagaComponent)
                    .with(current.withAdded(CounterType.LORE, loreCount))
            }
        }
        return newState
    }

    // -------------------------------------------------------------------------
    // After the permanent is placed: riders that need a real permanent
    // -------------------------------------------------------------------------

    private fun applyGlobalEntersTapped(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        controllerId: EntityId,
        castRider: com.wingedsheep.engine.state.components.stack.CastThisWayEntryRiderComponent?
    ): GameState {
        var newState = state
        // A permission's "if you do, it enters tapped" rider (Kaldring, the Rimestaff), frozen on
        // the spell at cast and matched against the permanent as it enters, face up. An applicable
        // "enters untapped" replacement still wins (CR 614).
        if (castRider != null && !spellComponent.wasSneaked &&
            newState.matchesEntersTappedRiders(spellId, controllerId, castRider.entersTapped, conditionEvaluator.predicates) &&
            newState.getEntity(spellId)?.has<TappedComponent>() != true &&
            !com.wingedsheep.engine.handlers.effects.EnterUntappedReplacements
                .entersUntapped(newState, spellId, controllerId, predicateEvaluator = conditionEvaluator.predicates)
        ) {
            newState = newState.updateEntity(spellId) { c -> c.with(TappedComponent) }
        }
        // Global "[filter] enter tapped" replacements sourced from OTHER battlefield permanents
        // (Authority of the Consuls — "Creatures your opponents control enter tapped"). The
        // self-only EntersTapped handled earlier covers a permanent's own printed clause; a
        // permanent cast normally must ALSO be tapped by another permanent's global
        // PermanentsEnterTapped, matching the PlayLand (PlayLandHandler) and moveToZone /
        // reanimation (ZoneTransitionService) paths that already consult it. Checked after the
        // entity is on the battlefield so its controller/type resolve for the filter. CR 614: an
        // applicable "enters untapped" replacement still wins, and a self-EntersTapped that already
        // tapped it stands. Sneak sets its own tapped-and-attacking state below, so skip it here.
        // "Instead it enters tapped and attacking" (PermanentsEnterTapped.attackDefender — Kira
        // Nerys, Firebrand): a tapped-and-attacking entry, so an "enters untapped" replacement
        // doesn't undo the tap. A sneaked permanent is already attacking its own defender.
        if (!spellComponent.wasSneaked &&
            com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                .entersAttacking(newState, spellId, predicateEvaluator = conditionEvaluator.predicates)
        ) {
            return com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                .enterTappedAndAttacking(newState, spellId, controllerId)
        }
        // A face-down spell enters as a 2/2 creature (CR 708.2a) and is matched as one: Authority of
        // the Consuls taps an opponent's morph like any other creature.
        if (cardDef != null && !spellComponent.wasSneaked) {
            val alreadyTapped = newState.getEntity(spellId)?.has<TappedComponent>() == true
            val entersUntapped = com.wingedsheep.engine.handlers.effects.EnterUntappedReplacements
                .entersUntapped(newState, spellId, controllerId, predicateEvaluator = conditionEvaluator.predicates)
            if (!alreadyTapped && !entersUntapped &&
                com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                    .entersTapped(newState, spellId, controllerId, predicateEvaluator = conditionEvaluator.predicates,
                        playedBy = spellComponent.castBy.takeIf { spellComponent.castFromZone != null })
            ) {
                newState = newState.updateEntity(spellId) { c -> c.with(TappedComponent) }
            }
        }
        return newState
    }

    private fun enterSneakAttacking(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        controllerId: EntityId
    ): GameState {
        var newState = state
        // Sneak (CR 702.190b / 506.3a): a permanent spell whose sneak cost was paid enters
        // tapped and attacking the same player, planeswalker, or battle the returned unblocked
        // creature was attacking. A non-creature permanent can't attack, so it just enters tapped
        // (506.3a).
        if (spellComponent.wasSneaked) {
            newState = newState.updateEntity(spellId) { c -> c.with(TappedComponent) }
            val projected = newState.projectedState
            // CR 506.3c / 508.4a: the creature only enters attacking if the carried defender is
            // still a legal attack target — a defending player still in the game, their
            // planeswalker still on the battlefield, or a battle still on the battlefield and
            // protected by one of them. If it's no longer valid, the creature enters but is never
            // attacking — no redirect.
            val legalDefender = spellComponent.sneakAttackDefenderId?.takeIf { d ->
                com.wingedsheep.engine.mechanics.combat.CombatDefenders.isLegalEnteringAttackTarget(newState, controllerId, d)
            }
            if (legalDefender != null && projected.isCreature(spellId)) {
                newState = newState.updateEntity(spellId) { c ->
                    c.with(AttackingComponent(legalDefender, defendingPlayerId = com.wingedsheep.engine.mechanics.combat.CombatDefenders.defendingPlayerOf(newState, legalDefender)))
                }
                newState = com.wingedsheep.engine.mechanics.combat.AttackedPermanents.markAttacked(newState, legalDefender)
            }
        }
        return newState
    }

    private fun addCastFaceDoorUnlockedEvents(
        newState: GameState,
        spellId: EntityId,
        cardComponent: CardComponent?,
        controllerId: EntityId,
        counterEvents: MutableList<GameEvent>
    ) {
        // For Rooms cast a half (CR 709.5d/h): the cast face's door becomes unlocked
        // on ETB. Emit a DoorUnlockedEvent so face-scoped "When you unlock this door"
        // triggers fire from the cast-time unlock too.
        val castFaceRoomComp = newState.getEntity(spellId)
            ?.get<com.wingedsheep.engine.state.components.identity.RoomComponent>()
        if (castFaceRoomComp != null && castFaceRoomComp.unlocked.size == 1) {
            val unlockedFace = castFaceRoomComp.faces.first { it.id in castFaceRoomComp.unlocked }
            counterEvents.add(
                com.wingedsheep.engine.core.DoorUnlockedEvent(
                    roomId = spellId,
                    roomName = cardComponent?.name ?: unlockedFace.name,
                    faceId = unlockedFace.id,
                    faceName = unlockedFace.name,
                    controllerId = controllerId,
                    becameFullyUnlocked = castFaceRoomComp.isFullyUnlocked
                )
            )
            if (castFaceRoomComp.isFullyUnlocked) {
                counterEvents.add(
                    com.wingedsheep.engine.core.RoomFullyUnlockedEvent(
                        roomId = spellId,
                        roomName = cardComponent?.name ?: unlockedFace.name,
                        controllerId = controllerId
                    )
                )
            }
        }
    }

    private fun scheduleWarpExile(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardComponent: CardComponent?,
        controllerId: EntityId
    ): GameState {
        var newState = state
        // Warp: create delayed trigger to exile at beginning of next end step. Snapshot the
        // permanent's battlefield-entry timestamp so the exile only affects this battlefield
        // object — if the permanent leaves and re-enters before the trigger resolves (blink),
        // it's a new object the delayed trigger no longer tracks (CR 603.7c / 400.7).
        if (spellComponent.wasWarped) {
            val entryTimestamp = newState.getEntity(spellId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()
                ?.timestamp
            val (triggerId, allocatedState) = newState.newRoutingId()
            val delayedTrigger = DelayedTriggeredAbility(
                id = triggerId,
                effect = WarpExileEffect(
                    target = EffectTarget.SpecificEntity(spellId),
                    enteredBattlefieldTimestamp = entryTimestamp
                ),
                fireAtStep = Step.END,
                sourceId = spellId,
                        objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(captured = true,
                            origin = newState.objectRef(spellId), source = newState.objectRef(spellId)),
                sourceName = cardComponent?.name ?: "Unknown",
                controllerId = controllerId
            )
            newState = allocatedState.addDelayedTrigger(delayedTrigger)
        }
        return newState
    }

    private fun scheduleDashReturn(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardComponent: CardComponent?,
        controllerId: EntityId
    ): GameState {
        var newState = state
        // Dash (CR 702.109a): create delayed trigger to return this permanent to its owner's
        // hand at the beginning of the next end step. Same blink-safety shape as warp above.
        if (spellComponent.wasDashed) {
            val entryTimestamp = newState.getEntity(spellId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()
                ?.timestamp
            val (triggerId, allocatedState) = newState.newRoutingId()
            val delayedTrigger = DelayedTriggeredAbility(
                id = triggerId,
                effect = MoveTrackedBattlefieldObjectEffect(
                    target = EffectTarget.SpecificEntity(spellId),
                    destination = Zone.HAND,
                    enteredBattlefieldTimestamp = entryTimestamp
                ),
                fireAtStep = Step.END,
                sourceId = spellId,
                        objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(captured = true,
                            origin = newState.objectRef(spellId), source = newState.objectRef(spellId)),
                sourceName = cardComponent?.name ?: "Unknown",
                controllerId = controllerId
            )
            newState = allocatedState.addDelayedTrigger(delayedTrigger)
        }
        return newState
    }

    // Both blitz and flash with a sacrifice rider follow only this battlefield object.
    private fun scheduleCastSacrifice(
        state: GameState,
        spellId: EntityId,
        cardComponent: CardComponent?,
        controllerId: EntityId,
        step: Step,
        sacrificedByItsController: Boolean = false
    ): GameState {
        val (triggerId, allocatedState) = state.newRoutingId()
        return allocatedState.addDelayedTrigger(
            DelayedTriggeredAbility(
                id = triggerId,
                effect = com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect(
                    EffectTarget.Self, sacrificedByItsController = sacrificedByItsController
                ),
                fireAtStep = step,
                sourceId = spellId,
                objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(captured = true,
                    origin = state.objectRef(spellId), source = state.objectRef(spellId)),
                sourceName = cardComponent?.name ?: "Unknown",
                controllerId = controllerId
            )
        )
    }

    private fun enterPreparedIfKeyworded(
        state: GameState,
        spellId: EntityId,
        spellComponent: SpellOnStackComponent,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        controllerId: EntityId
    ): GameState {
        // Prepared (Secrets of Strixhaven): becoming prepared creates a copy of the card's prepare
        // spell in exile that its controller may cast; casting it unprepares the creature.
        if (cardDef == null || spellComponent.castFaceDown) return state
        return PreparationLogic.enterPreparedIfKeyworded(state, spellId, cardDef, controllerId)
    }

    // =========================================================================
    // Enters With Replacements ("enters with counters / keywords", CR 614.1c)
    // =========================================================================

    /**
     * Apply the resolving permanent's "enters with …" replacement effects — counters
     * (EntersWithCounters / EntersWithDynamicCounters) and abilities (EntersWithAbilities) —
     * plus any global ones sourced from other battlefield permanents (e.g., Gev, Scaled
     * Scorch: "Other creatures you control enter with additional +1/+1 counters").
     * Thin wrapper over [EntersWithReplacements] carrying the cast context (X, mana spent).
     */
    internal fun applyEntersWithReplacements(
        state: GameState,
        entityId: EntityId,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        controllerId: EntityId,
        xValue: Int? = null,
        totalManaSpent: Int = 0,
        grantedReplacements: List<com.wingedsheep.sdk.scripting.ReplacementEffect> = emptyList(),
        faceDown: Boolean = false,
        enteringSpell: SpellOnStackComponent? = null
    ): Pair<GameState, List<GameEvent>> {
        var newState = state
        val events = mutableListOf<GameEvent>()

        // A face-down permanent has no abilities of its own (CR 708.2a); other permanents' still apply.
        if (!faceDown) {
            val (ownState, ownEvents) = EntersWithReplacements.applyFromDefinition(
                newState, entityId, cardDef, controllerId, xValue, totalManaSpent,
                predicateEvaluator = conditionEvaluator.predicates,
                grantedReplacements = grantedReplacements,
                discardedAsCostCards = enteringSpell?.discardedAsCostCards.orEmpty()
            )
            newState = ownState
            events.addAll(ownEvents)

            // Each instance of sunburst is a separate entry replacement (CR 702.44c).
            val printedSunburst = if (Keyword.SUNBURST in cardDef.keywords) 1 else 0
            val grantedSunburst = enteringSpell?.entryKeywordGrants.orEmpty().count { it.keyword == Keyword.SUNBURST.name }
            repeat(printedSunburst + grantedSunburst) {
                val (sunburstState, sunburstEvents) = applySunburst(newState, entityId, controllerId, enteringSpell)
                newState = sunburstState
                events.addAll(sunburstEvents)
            }
        }

        val (globalState, globalEvents) = EntersWithReplacements.applyGlobal(
            newState, entityId, controllerId, cardRegistry,
            predicateEvaluator = conditionEvaluator.predicates
        )
        newState = globalState
        events.addAll(globalEvents)

        return newState to events
    }

    /**
     * Sunburst (CR 702.44a) — "If this object is entering the battlefield from the stack as a
     * creature, it enters with a +1/+1 counter on it for each color of mana spent to cast it.
     * Otherwise, it enters with a charge counter on it for each color of mana spent to cast it."
     *
     * Synthesized here, on the stack-resolution path only, because the keyword functions only as
     * the object enters *from the stack*: a sunburst permanent put onto the battlefield any other way
     * gets no counters. Whether it enters as a creature — and whether it still has sunburst at all —
     * is read off the object as it would exist on the battlefield (CR 614.12,
     * [com.wingedsheep.engine.handlers.effects.EntryCharacteristics]), so an artifact March of the
     * Machines animates gets +1/+1 counters. Printed and granted instances gate the projection so
     * ordinary permanents never pay for it. Colorless mana is not a color (CR 105.1), so a spell paid
     * only with colorless mana enters with no counters.
     */
    private fun applySunburst(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        enteringSpell: SpellOnStackComponent?,
    ): Pair<GameState, List<GameEvent>> {
        val predicates = conditionEvaluator.predicates
        // The spell grant follows the permanent under CR 400.7a. Install it in the scratch
        // battlefield, with the entering object's identity, before checking the projected keyword.
        val entering = if (enteringSpell != null && enteringSpell.entryKeywordGrants.isNotEmpty()) {
            val battlefield = com.wingedsheep.engine.handlers.effects.EntryCharacteristics.asEntering(
                state, entityId, controllerId, cardRegistry, predicates
            )
            grantEntryKeywords(battlefield, entityId, enteringSpell, controllerId).projectedState
        } else {
            com.wingedsheep.engine.handlers.effects.EntryCharacteristics.projectedAsEntering(
                state, entityId, controllerId, entryCopy = null, cardRegistry, predicates
            ) ?: return state to emptyList()
        }
        if (!entering.hasKeyword(entityId, Keyword.SUNBURST)) return state to emptyList()
        val colors = predicates.amounts.evaluate(
            state,
            com.wingedsheep.sdk.scripting.values.DynamicAmount.DistinctColorsManaSpent(),
            EffectContext(sourceId = entityId, controllerId = controllerId),
        )
        val kind = if (entering.isCreature(entityId)) CounterType.PLUS_ONE_PLUS_ONE else CounterType.CHARGE
        val name = state.getEntity(entityId)?.get<CardComponent>()?.name ?: ""
        return EntersWithReplacements.placeEntryCounters(
            state, entityId, kind, colors, controllerId, name, predicateEvaluator = predicates
        )
    }
}
