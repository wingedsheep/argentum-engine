package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.state.components.identity.entryReplacements
import com.wingedsheep.engine.core.CardExiledWithMadnessEvent
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.CardsMilledEvent
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.ZoneTransitionCause
import com.wingedsheep.engine.event.LookBackGrants
import com.wingedsheep.engine.event.withHostDeparture
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PUBLIC_OBJECT_ZONES
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.copy.withCopyIdentity
import com.wingedsheep.engine.handlers.effects.permanent.types.restoreDfcFrontFace
import com.wingedsheep.engine.handlers.effects.permanent.types.stampDoubleFacedFrontFace
import com.wingedsheep.engine.handlers.effects.permanent.types.withFaceIntrinsicComponents
import com.wingedsheep.engine.handlers.effects.zones.EntryLocks
import com.wingedsheep.engine.mechanics.daynight.DayNightService
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.*
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureChoice
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.state.components.combat.*
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderZoneChoiceAskedComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.DoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.FaceDownModeComponent
import com.wingedsheep.engine.state.components.identity.FlippedComponent
import com.wingedsheep.engine.state.components.identity.MadnessExiledComponent
import com.wingedsheep.engine.state.components.identity.MorphDataComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.engine.state.components.identity.PutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.copiableDoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.copiableNumericKeywords
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition
import com.wingedsheep.engine.state.components.identity.revertTextBoxExchange
import com.wingedsheep.engine.state.components.player.ArtifactsDiedThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardTypesReturnedToHandFromBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsDiscardedThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsLeftGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsPutIntoExileThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardByOriginThisTurnComponent
import com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.player.CreatureCardsPutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.player.CreatureDeathsThisTurnComponent
import com.wingedsheep.engine.state.components.player.CreatureLeftBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.CreaturesDiedThisTurnComponent
import com.wingedsheep.engine.state.components.player.NonTokenCreaturesDiedThisTurnComponent
import com.wingedsheep.engine.state.components.player.OpponentCreaturesExiledThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentDestructionRecord
import com.wingedsheep.engine.state.components.player.PermanentEnteredFaceDownThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentLeftBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsDestroyedThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsPutIntoGraveyardFromBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsPutIntoHandFromBattlefieldThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsSacrificedThisTurnComponent
import com.wingedsheep.engine.state.components.player.PermanentsWithCountersPutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.player.PlayerDescendedThisTurnComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.withHostDeparture
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent


/**
 * An effect-supplied entry counter ([com.wingedsheep.sdk.scripting.effects.EntryCounter]) with its
 * count already evaluated — the mover evaluates it before the card leaves its old zone, so the
 * transition only adds numbers.
 */
data class SuppliedEntryCounter(
    val counterType: com.wingedsheep.sdk.core.CounterType,
    val onlyIf: com.wingedsheep.sdk.scripting.GameObjectFilter? = null,
    val count: Int = 1,
)

/**
 * Options controlling how an entity enters a destination zone.
 */
data class ZoneEntryOptions(
    val auraHostId: EntityId? = null,
    val entryCopy: com.wingedsheep.engine.handlers.effects.copy.EntryCopyChoice? = null,
    /** "As this enters, choose …" answers made before the move ([EffectEntryChoices]). */
    val entryChoices: Map<com.wingedsheep.sdk.scripting.ChoiceSlot, com.wingedsheep.engine.state.components.battlefield.ChoiceValue> = emptyMap(),
    /**
     * The entrant's as-enters payment was made before the move ([EffectEntryPayments]): its
     * [com.wingedsheep.sdk.scripting.EntersOnlyIfPaid] cost — without it such a card goes to its
     * owner's graveyard instead of entering — or a shock land's life
     * ([com.wingedsheep.sdk.scripting.EntersTapped.payLifeCost]) — without it the land enters tapped.
     */
    val paidToEnter: Boolean = false,
    /**
     * The counter-or-haste answers for each instance of Riot a battlefield lord *grants* the entrant
     * ([EffectEntryChoices], CR 702.136b), applied as it arrives — a granted permanent has none of
     * the printed riot replacement/static abilities that would read a recorded `MODE` choice.
     */
    val grantedRiotModes: List<String> = emptyList(),
    /** What the entrant devoured, sacrificed before the move ([EffectEntryChoices], CR 702.82a). */
    val devoured: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
    /**
     * Effect-supplied counters are part of entry, including counter replacements and prevention.
     * Each one's `onlyIf` is read off the entrant's prospective characteristics.
     */
    val entryCounters: List<SuppliedEntryCounter> = emptyList(),
    /** Original battlefield for one simultaneous event, before any entries or departures. */
    val entryCounterReplacementState: GameState? = null,
    /** Opaque game-local token shared only by cards entering in this instruction. */
    val simultaneousEntryGroup: String? = null,
    val entryCounterSourceId: EntityId? = null,
    val entryCounterEffectControllerId: EntityId? = null,
    val controllerId: EntityId? = null,
    /**
     * For a move into exile: the player who controlled the spell or ability doing the exiling,
     * stamped onto the card's [com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent]
     * for "if it was exiled by an ability you controlled" (Evelyn, the Covetous). Null when the
     * move has no controlling effect behind it.
     */
    val exiledBy: EntityId? = null,
    /**
     * For a destruction (CR 701.8a): the player who controlled the spell or ability doing the
     * destroying, recorded on the permanent's last-known controller's
     * [com.wingedsheep.engine.state.components.player.PermanentsDestroyedThisTurnComponent] when it
     * reaches the graveyard ("destroyed this turn by a spell or ability an opponent controlled" —
     * Cobra Trap). Null for every move that isn't a destruction by an effect.
     */
    val destroyedBy: EntityId? = null,
    val libraryPlacement: LibraryPlacement = LibraryPlacement.Top,
    val tapped: Boolean = false,
    val tappedAndAttacking: Boolean = false,
    val faceDown: Boolean = false,
    val morphData: MorphDataComponent? = null,
    /**
     * Which mechanic put this permanent onto the battlefield face down — morph, manifest, cloak
     * or disguise. Stamped onto the permanent as [FaceDownModeComponent]; drives the face-down art
     * every player sees and the ward {2} disguise/cloak list among the face-down characteristics.
     * Null when [faceDown] is false (or for a face-down *exile*, which has no mode marker).
     */
    val faceDownMode: FaceDownMode? = null,
    val skipZoneChangeRedirect: Boolean = false,
    val faceDownExile: Boolean = false,
    val lastKnownAttachedTo: EntityId? = null,
    /**
     * True when this move is the exile of a material chosen to pay a Craft cost (CR 702.167).
     * Stamped onto the emitted [ZoneChangeEvent.craftMaterial] so a SELF "exiled while activating
     * a craft ability" trigger (Market Gnome) can distinguish it from any other exile. Set only by
     * the Craft cost payment, and only for the material exiles — never for the crafted card's own
     * self-exile.
     */
    val craftMaterial: Boolean = false,
    /**
     * True when this move is the sacrifice of the creature chosen to pay an emerge cost
     * (CR 702.119a). Stamped onto the emitted [ZoneChangeEvent.emergeSacrifice] for "when you
     * sacrifice this while casting a spell with emerge" (Foul Emissary). Set only by the emerge
     * cast's cost payment.
     */
    val emergeSacrifice: Boolean = false,
    /**
     * The player performing the move, who may differ from both owner and entry controller.
     * Used by "whenever a player puts … onto the battlefield" and by library moves where that
     * player chose the card and watched where it landed (CR 400.2). For known positions see
     * [com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils.placementAudience].
     *
     * Left `null` by callers with no player behind the move, which yields no knowledge for anyone.
     */
    val moverId: EntityId? = null,
    /**
     * True when a resolving madness ability moves the card it didn't cast out of exile, the one move
     * after which effects referencing the discarded card still find it (CR 400.7k).
     */
    val uncastMadness: Boolean = false,
    /** Original spell/ability controller, even when a player loop rebinds the mover. */
    val shuffleControllerId: EntityId? = null,
    /**
     * True when a move into a library is revealed to every player on the way in, which makes the
     * placement public knowledge rather than the mover's alone. Independent of the source zone —
     * a move out of a public zone is already table-wide without this.
     */
    val libraryMovePublic: Boolean = false,
    /**
     * The look-back grants ([LookBackGrants]) this permanent had immediately before the event this
     * move is part of, frozen by a caller that moves several objects as one simultaneous event (a
     * board wipe, a state-based-action pass) one at a time. Leaves-the-battlefield abilities look
     * back in time to before the event (CR 603.10a), so a condition over *other* objects — "as long
     * as you control a transformed permanent" — and an Aura that moved first must not be read off
     * the partly-moved state. Null for a lone move: the pre-move state already is the look-back.
     */
    val lookBackGrants: LookBackGrants? = null,
    /**
     * Internal card-arrival half of a melded or merged permanent's departure (CR 712.21, 730.3);
     * replacements already chose every component's destination.
     */
    val meldedPermanent: com.wingedsheep.engine.state.ObjectRef? = null,
    /**
     * Enter as an Aura the card isn't printed as (`PutOntoBattlefieldAsAuraEffect`): applied as the
     * object arrives, before [auraHostId] attaches it or the entry is recorded, so "a creature
     * entered" observers never see it as a creature.
     */
    val asAura: com.wingedsheep.engine.handlers.effects.zones.AuraEntry? = null,
    /**
     * Enter an Aura card as a non-Aura enchantment (`PutOntoBattlefieldAsNonAuraEffect`): applied
     * as the object arrives, like [asAura], so it is never an unattached Aura.
     */
    val asNonAura: com.wingedsheep.engine.handlers.effects.zones.NonAuraEntry? = null,
    /**
     * Characteristics the entrant has as it enters ("they enter as 5/5 creatures in addition to
     * their other types", `EntersWithCharacteristics`). Applied as the object arrives, before the
     * rest of entry, so entry replacements and enters triggers see them. A face-down entrant
     * carries them on its [FaceDownModeComponent] instead, as the face-down characteristics the
     * effect specifies (CR 708.2a) — they replace the 2/2 rather than layering onto the card.
     */
    val entersWith: com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics? = null
)

/**
 * How to place a card in the library zone.
 */
sealed interface LibraryPlacement {
    data object Top : LibraryPlacement
    data object Bottom : LibraryPlacement
    data object Shuffled : LibraryPlacement
    data class NthFromTop(val position: Int) : LibraryPlacement
}

/**
 * Result of a zone transition.
 */
data class ZoneTransitionResult(
    val state: GameState,
    val events: List<EngineGameEvent>,
    val redirectResult: ZoneChangeRedirectResult? = null,
    val actualDestination: Zone? = null,
    val transitions: List<ZoneTransitionOutcome> = emptyList()
)

/** Actual moves from one invocation; replacement riders cannot impersonate its primary move. */
data class ZoneTransitionOutcome(
    val oldObject: com.wingedsheep.engine.state.ObjectRef?,
    val newObject: com.wingedsheep.engine.state.ObjectRef?,
    val fromZone: Zone?,
    val toZone: Zone,
    val requestedDestination: Zone,
    val cause: ZoneTransitionCause = ZoneTransitionCause.PRIMARY
)


/**
 * Single canonical zone transition pipeline.
 *
 * ALL zone movement in the engine should go through this service.
 * This ensures that every zone change applies the full cleanup/setup pipeline
 * consistently, preventing bugs from missing steps.
 *
 * Pipeline:
 * 1. Look up entity, CardComponent, owner, current zone
 * 2. Capture last-known info if leaving battlefield
 * 3. Check zone change redirect (unless skipZoneChangeRedirect)
 * 4. EXIT CLEANUP if leaving battlefield:
 *    a. cleanupReverseAttachmentLink
 *    b. cleanupCombatReferences
 *    c. stripBattlefieldComponents
 *    d. removeFloatingEffectsTargeting
 * 5. Strip face-down if leaving exile
 * 6. Remove from current zone
 * 7. ENTRY SETUP based on destination
 * 8. Emit ZoneChangeEvent
 * 9. Apply redirect additional effects if any
 */
class ZoneTransitionService(
    /** The definitions this engine plays with; read by the battlefield-entry setup. */
    val cardRegistry: CardRegistry,
    /**
     * The engine's evaluator ([com.wingedsheep.engine.core.EngineServices.predicateEvaluator]).
     * Carried here, beside the registry, for the replacement and entry checks a zone move runs —
     * and for the zone, replacement and damage helpers that are handed this service.
     */
    val predicateEvaluator: PredicateEvaluator
) {

    /**
     * Registers static abilities and replacement effects on permanents that enter the battlefield
     * through [moveToZone] (reanimation, returns from exile, leyline starts, etc.). The cast
     * pipeline ([com.wingedsheep.engine.mechanics.stack.StackResolver]) places permanents via
     * [GameState.addToZone] directly, not [moveToZone], so it owns its own call to the handler.
     */
    private val staticAbilityHandler = StaticAbilityHandler(cardRegistry)

    /** Evaluates the `unless` clause of an entering card's own [EntersTapped]. */
    private val conditionEvaluator = predicateEvaluator.conditions

    /** Phases in what the departed [sources] held "until it leaves the battlefield". */
    fun phaseInHeldBy(state: GameState, sources: Collection<EntityId>): Pair<GameState, List<EngineGameEvent>> {
        var current = state
        val events = mutableListOf<EngineGameEvent>()
        for (source in sources) {
            val (next, more) = com.wingedsheep.engine.handlers.effects.permanent.phasing.LinkedPhaseIn
                .onSourceLeft(current, source, cardRegistry, predicateEvaluator)
            current = next
            events += more
        }
        return current to events
    }

    /**
     * Move one entity between zones with full cleanup + setup.
     *
     * @param state The current game state
     * @param entityId The entity to move
     * @param destinationZone The target zone
     * @param options Entry options (tapped, controller override, library placement, etc.)
     * @param fromZoneKey Override the source zone key (if caller already knows it).
     *        If null, the service will find it automatically.
     * @return ZoneTransitionResult with updated state, events, and redirect info
     */
    fun moveToZone(
        state: GameState,
        entityId: EntityId,
        destinationZone: Zone,
        options: ZoneEntryOptions = ZoneEntryOptions(),
        fromZoneKey: ZoneKey? = null
    ): ZoneTransitionResult {
        if (state.variants != null && entityId in state.faceUpVariants) {
            return ZoneTransitionResult(state, emptyList())
        }
        val moved = move(state, entityId, destinationZone, options, fromZoneKey)
        // An optional replacement ("you may … instead") this move met: record the question it
        // couldn't ask, or the accepted arrival, for the action processor (OptionalReplacements).
        val redirect = moved.redirectResult ?: return moved
        if (redirect.unaskedOptional == null && !redirect.acceptedOptional) return moved
        // A member of a simultaneous event shares the event's look-back; a lone move is its own event.
        val event = options.lookBackGrants?.event ?: state.nextObjectGeneration
        return moved.copy(state = com.wingedsheep.engine.replacement.OptionalReplacements.note(moved.state, entityId, redirect, event))
    }

    /**
     * "Enters under the control of an opponent of your choice" (Captive Audience): the opponent
     * was asked before the move (EffectEntryChoices) and is who it enters under. Otherwise "if
     * a creature would enter under an opponent's control, it enters under your control
     * instead" (Gather Specimens) may hand it to another player — judged on the card as it
     * would enter, face-down as a 2/2 creature. The movers that ask entry questions before the
     * move (MoveToZone, MoveCollection) already redirected the controller they pass, so the
     * questions went to the new controller; re-resolving from it lands on the same player.
     */
    private fun destinationController(
        state: GameState,
        entityId: EntityId,
        cardComponent: CardComponent,
        ownerId: EntityId,
        fromZone: Zone,
        destination: Zone,
        options: ZoneEntryOptions,
    ): EntityId {
        return (if (destination == Zone.BATTLEFIELD && !options.faceDown) {
            ChosenEntryController.of(
                options.entryCopy?.copiedCard?.let { cardRegistry.getCard(it.cardDefinitionId) }
                    ?: cardRegistry.getCard(cardComponent.cardDefinitionId),
                options.entryChoices,
            )
        } else null) ?: (options.controllerId ?: ownerId).let { wouldBe ->
            if (destination != Zone.BATTLEFIELD || fromZone == Zone.BATTLEFIELD) wouldBe
            else EntryControllerRedirects.resolveCard(
                EntersWithReplacements.prospectiveEntryView(state, entityId, options.entryCounterReplacementState),
                entityId, wouldBe, cardRegistry, predicateEvaluator,
                faceDown = options.faceDown, faceDownMode = options.faceDownMode, entersWith = options.entersWith,
            )
        }
    }

    /**
     * A card off the battlefield can be enchanted ("Enchant creature card in a graveyard",
     * Animate Dead). When it leaves that zone the Aura becomes unattached on the spot
     * (CR 701.3d: "the object leaves the zone it was in") — the card is a new object
     * (CR 400.7), even when it comes back under the same entity id — and the CR 704.5m
     * state-based action then puts the unattached Aura into its owner's graveyard unless an
     * effect attaches it again first. (A battlefield host's attachments are instead marked
     * and judged by that state-based action, after leaves-trigger detection.)
     */
    private fun unattachFromCard(state: GameState, cardId: EntityId, events: MutableList<EngineGameEvent>): GameState {
        val attachedIds = state.getEntity(cardId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent>()?.attachedIds.orEmpty()
        if (attachedIds.isEmpty()) return state
        var current = state
        for (attachmentId in attachedIds) {
            if (current.getEntity(attachmentId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId != cardId) continue
            val (detached, unattachEvents) = ZoneMovementUtils.unattachEmittingEvent(current, attachmentId)
            current = detached
            events.addAll(unattachEvents)
        }
        return current.updateEntity(cardId) {
            it.without<com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent>()
        }
    }

    private fun move(
        state: GameState,
        entityId: EntityId,
        destinationZone: Zone,
        options: ZoneEntryOptions,
        fromZoneKey: ZoneKey?
    ): ZoneTransitionResult {
        // 1. Look up entity info
        val container = state.getEntity(entityId)
            ?: return ZoneTransitionResult(state, emptyList())

        val cardComponent = container.get<CardComponent>()
            ?: return ZoneTransitionResult(state, emptyList())

        val ownerId = cardComponent.ownerId
            ?: return ZoneTransitionResult(state, emptyList())

        val currentZoneKey = fromZoneKey ?: findEntityZone(state, entityId)
            ?: return ZoneTransitionResult(state, emptyList())

        val oldObject = options.meldedPermanent ?: state.objectRef(entityId)
        val fromZone = currentZoneKey.zoneType
        val leavingBattlefield = fromZone == Zone.BATTLEFIELD && options.meldedPermanent == null

        // A token that has left the battlefield stays where it is until the SBA removes it
        // (CR 111.8) — "exile it, then return it" (Flicker of Fate) must not bring a token back.
        if (container.has<TokenComponent>() && fromZone != Zone.BATTLEFIELD && fromZone != Zone.STACK) {
            return ZoneTransitionResult(state, emptyList())
        }

        // 3. Check zone change redirect (unless skipped)
        val redirectResult = if (!options.skipZoneChangeRedirect) {
            ZoneMovementUtils.checkZoneChangeRedirect(
                state, entityId, fromZone, destinationZone,
                // Cards entering in one instruction enter simultaneously: a permanent another of
                // them brings in (Containment Priest returned alongside a creature) isn't on the
                // battlefield yet to replace their entry.
                battlefieldSourceState = options.entryCounterReplacementState ?: state,
                predicateEvaluator = predicateEvaluator,
                // A wipe moved one object at a time froze each member's granted abilities first.
                frozenOwnGrants = options.lookBackGrants?.ownGrantedReplacements,
                entryCopy = options.entryCopy, entryController = options.controllerId, faceDownEntry = options.faceDown,
                entersAsCreature = {
                    // Judged on the same board as the entry itself: without the others entering with it.
                    EntryCharacteristics.wouldBeCreature(
                        EntersWithReplacements.prospectiveEntryView(
                            state, entityId, options.entryCounterReplacementState),
                        entityId, options.controllerId, options.entryCopy, options.faceDown,
                        cardRegistry, predicateEvaluator, options.entersWith
                    )
                }
            )
        } else {
            ZoneChangeRedirectResult(destinationZone)
        }
        val actualDestZone = redirectResult.destinationZone
        // The redirect's own entry counters join the mover's, so counter replacements see one event.
        @Suppress("NAME_SHADOWING")
        val options = if (redirectResult.counters.isEmpty()) options else options.copy(
            entryCounters = options.entryCounters + redirectResult.counters.map { (type, count) ->
                SuppliedEntryCounter(type, count = count)
            }
        )

        // An entry prohibition ("permanent cards in graveyards can't enter the battlefield") beats
        // whatever directed the move (CR 101.2): the card stays where it is, as an instant would
        // (CR 304.4). Checked after the redirect, so it judges the zone the card would really enter.
        if (actualDestZone == Zone.BATTLEFIELD &&
            EntryLocks.cantEnter(
                state, entityId, fromZone, cardRegistry, predicateEvaluator, faceDown = options.faceDown
            )
        ) {
            return ZoneTransitionResult(state, emptyList(), redirectResult, actualDestination = fromZone)
        }

        // "If this would enter, you may [pay] instead. If you don't, put it into its owner's
        // graveyard" (EntersOnlyIfPaid). Every mover that can meet it asks before the move and
        // passes the answer (EntryPayment); a card arriving here unpaid was declined or couldn't
        // pay, so it never enters and goes to the graveyard — through this same service, so a
        // graveyard replacement (Rest in Peace) still applies. A card already in the graveyard
        // stays put: it never left, so no replacement can exile it. Read off the card as it would
        // enter (CR 614.12), copy included. A face-down entry has no abilities (CR 708.2) and a
        // battlefield-to-battlefield move is not an entry.
        if (actualDestZone == Zone.BATTLEFIELD && fromZone != Zone.BATTLEFIELD &&
            !options.paidToEnter && !options.faceDown
        ) {
            val cost = EntryPayment.enteringCost(
                state, entityId, options.entryCopy, cardRegistry, predicateEvaluator, options.controllerId
            )
            if (cost != null && !EntryCharacteristics.wouldLoseAllAbilities(
                    state, entityId, options.controllerId, cardRegistry, predicateEvaluator
                )
            ) {
                EntryPayment.sacrificeAll(state, options.controllerId ?: ownerId, entityId, cost, this)?.let { sacrifice ->
                    val entry = move(sacrifice.state, entityId, destinationZone, options.copy(paidToEnter = true), currentZoneKey)
                    return entry.copy(events = sacrifice.events + entry.events)
                }
                if (fromZone == Zone.GRAVEYARD) {
                    return ZoneTransitionResult(state, emptyList(), redirectResult, actualDestination = Zone.GRAVEYARD)
                }
                return moveToZone(state, entityId, Zone.GRAVEYARD, ZoneEntryOptions(), currentZoneKey)
            }
        }

        // A redirect into the library places the card where it says — shuffled in (Darksteel
        // Colossus, Progenitus) or on the bottom (Nissa's Chosen) — rather than on top. Callers that
        // skipped the redirect check set libraryPlacement themselves.
        val effectiveLibraryPlacement =
            redirectResult.libraryPlacementFor(actualDestZone) ?: options.libraryPlacement

        // Determine controller and destination zone key. Control-changing effects (Threaten,
        // Empress Galina) live in Layer 2 of the projection and never touch the base
        // ControllerComponent, so a battlefield exit must read the projected controller first —
        // it becomes the last-known controller (CR 608.2h) carried on the snapshot and credited
        // by the per-player LTB/death trackers below.
        val controllerId = if (leavingBattlefield) {
            state.projectedState.getController(entityId)
                ?: container.get<ControllerComponent>()?.playerId
                ?: ownerId
        } else {
            ownerId
        }

        val destControllerId = destinationController(
            state, entityId, cardComponent, ownerId, fromZone, actualDestZone, options
        )
        if (actualDestZone == Zone.BATTLEFIELD && fromZone != Zone.BATTLEFIELD &&
            EntryLocks.controllerHasLeft(state, destControllerId)
        ) {
            return ZoneTransitionResult(state, emptyList(), redirectResult, actualDestination = fromZone)
        }
        val destZoneKey = if (actualDestZone == Zone.BATTLEFIELD) {
            ZoneKey(destControllerId, actualDestZone)
        } else {
            ZoneKey(ownerId, actualDestZone)
        }

        // Same-zone instructions do not leave and re-enter, except a fresh exile instruction.
        // In particular they must not run battlefield exit cleanup or emit a fictional move.
        if (fromZone == actualDestZone && actualDestZone != Zone.EXILE &&
            (currentZoneKey == destZoneKey || actualDestZone in setOf(Zone.BATTLEFIELD, Zone.STACK, Zone.COMMAND))) {
            return stayInZone(
                state, entityId, ownerId, currentZoneKey, destZoneKey, effectiveLibraryPlacement, options, redirectResult
            )
        }

        // 2. One frozen snapshot of the permanent as it last existed on the battlefield
        // (CR 113.7a / 603.10 / 608.2h), or null when this transition doesn't leave the
        // battlefield. Carried on the ZoneChangeEvent for trigger resolution AND stashed on the
        // entity itself (LastKnownPermanentComponent) for resolution-time reads that outlive the
        // permanent ("Destroy target creature. Its controller creates two Map tokens.").
        val lastKnownSnapshot = if (leavingBattlefield) {
            captureLastKnown(state, entityId, container, cardComponent, oldObject, controllerId, options)
                .copy(leftTo = actualDestZone)
        } else null
        val lastKnownTypeLine = lastKnownSnapshot?.typeLine
        val lastKnownCounters = lastKnownSnapshot?.counters.orEmpty()
        // The {X} this permanent was cast with (DynamicAmount.CastX), captured before the
        // CastChoicesComponent is stripped so dies/leaves triggers reading CastX still see it
        // as last-known information (CR 603.10a).
        val lastKnownCastX = if (leavingBattlefield) {
            container.get<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()?.x
        } else null

        var newState = state.withoutObjectKeywordGrants(entityId)
        val events = mutableListOf<EngineGameEvent>()

        // 4. EXIT CLEANUP if leaving battlefield
        if (leavingBattlefield) {
            // An attached Aura/Equipment that leaves the battlefield becomes unattached from its
            // host (CR 701.3d) — Stitcher's Graft's "sacrifice that permanent" fires off exactly
            // this when the Equipment is destroyed. Reported here, before the link and the
            // ControllerComponent are cleared, so the trigger has its last-known information
            // (CR 603.6e). The three unattaches that leave the attachment on the battlefield run
            // through ZoneMovementUtils.unattachEmittingEvent instead.
            newState.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
                ?.let { attached ->
                    events += com.wingedsheep.engine.core.PermanentUnattachedEvent(
                        attachmentId = entityId,
                        attachmentName = cardComponent.name,
                        attachedToId = attached.targetId,
                        formerHost = ZoneMovementUtils.attachedHostObject(newState, entityId),
                        // `controllerId` above is already the projected last-known controller.
                        controllerId = controllerId,
                    )
                }
            newState = cleanupReverseAttachmentLink(newState, entityId)
            newState = cleanupCombatReferences(newState, entityId)
            // Equipment/Auras attached *to* this permanent come off when their host leaves the
            // battlefield (CR 704.5n unattaches Equipment, 704.5m graveyards Auras) — applied by
            // the UnattachedAurasCheck state-based action,
            // which runs after any "when equipped creature dies/leaves" triggers (Forebears Blade)
            // have been detected, so the attachment must NOT be cleared eagerly here. We only *mark*
            // the attachments now: the host's EntityId is reused across a blink (exile→battlefield),
            // so the SBA can't otherwise tell the host left and returned as a new object.
            newState = ZoneMovementUtils.markAttachmentsHostLeft(newState, entityId, lastKnownSnapshot)

            if (lastKnownSnapshot != null) newState = freezeOntoSpells(newState, entityId, lastKnownSnapshot)
        }

        // 5. Strip face-down if leaving exile
        if (fromZone == Zone.EXILE) {
            newState = stripExileMarkers(newState, entityId)
        }

        // Text changes follow a permanent spell onto the battlefield, but not other new objects.
        if (fromZone != actualDestZone && !(fromZone == Zone.STACK && actualDestZone == Zone.BATTLEFIELD) &&
            newState.getEntity(entityId)?.has<TextReplacementComponent>() == true
        ) {
            newState = newState.updateEntity(entityId) { it.without<TextReplacementComponent>() }
        }

        // 6. Remove from current zone
        // Use the provided fromZoneKey directly — it already identifies the correct zone.
        // Don't derive from ControllerComponent, as the card may be on a different
        // player's battlefield zone (e.g., control-changed permanents in some zone layouts).
        val removeZoneKey = currentZoneKey
        newState = newState.removeFromZone(removeZoneKey, entityId)
        if (fromZone == Zone.STACK) newState = newState.removeFromStack(entityId)

        if (!leavingBattlefield) newState = unattachFromCard(newState, entityId, events)

        // Drop any remaining linked-exile reference held by a granter still on the
        // battlefield (e.g. Maralen, Fae Ascendant). The card has just left exile by
        // some non-cast path — return, blink, exile-elsewhere — so the granter must
        // forget it. Cast paths through StackResolver.removeFromCurrentZone unlink
        // separately because they bypass this service.
        if (fromZone == Zone.EXILE) {
            newState = ZoneMovementUtils.unlinkFromAllLinkedExiles(newState, entityId)
            // The abilities an exiled card gained there (Uvilda, Dean of Perfection's refine
            // countdown) belong to that object and end as it leaves (CR 400.7). The cast path drops
            // them in SpellCaster, which bypasses this service.
            newState = newState.withoutObjectGrants(entityId)
        }
        // A card arriving in exile is a new object too: drop any exile grant a path that bypassed
        // this service left behind, so a re-exiled card never wakes up with its old countdown.
        if (actualDestZone == Zone.EXILE && fromZone != Zone.BATTLEFIELD) {
            newState = newState.withoutObjectGrants(entityId)
        }

        // A static ability granted to a card *while it sat in the graveyard* — Case of the Uneaten
        // Feast's "creature cards in your graveyard gain 'You may cast this card from your
        // graveyard'" — ends when the card leaves that zone (CR 400.7). The battlefield-exit prune
        // below only covers grants held by permanents, and the cast path never reaches this service
        // at all (StackResolver.removeFromCurrentZone prunes there), so this is what catches a
        // graveyard card returned to hand, exiled, or shuffled away and then put back the same turn.
        if (fromZone == Zone.GRAVEYARD && actualDestZone != Zone.GRAVEYARD) {
            newState = newState.copy(
                grantedStaticAbilities = newState.grantedStaticAbilities.filter { it.entityId != entityId }
            )
        }

        // CR 712.21: a melded permanent that leaves the battlefield is one permanent leaving and two
        // cards arriving. The host turns back into its own front face after the copy revert below;
        // the partner card follows it into the destination zone once the host has landed.
        val melded = if (leavingBattlefield) {
            newState.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.MeldedComponent>()
        } else null
        // CR 730.3: a merged (mutated) permanent likewise leaves as one permanent, and each of its
        // components is put into the new zone.
        val merged = if (leavingBattlefield) {
            newState.getEntity(entityId)?.get<com.wingedsheep.engine.mechanics.MergedComponent>()
        } else null

        // Strip battlefield components and remove floating effects AFTER removal
        if (leavingBattlefield) {
            // Capture LinkedExileComponent BEFORE stripping so LTB triggers (e.g. Seam Rip's
            // "return linked exile" on LeavesBattlefield) can still read it.
            // Rule 400.7 only applies once the card re-enters the battlefield as a new object;
            // until then, graveyard/exile instances need the component for last-known-info triggers.
            val preStripLinkedExile = newState.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>()
            val departedTimestamp = lastKnownSnapshot?.battlefieldEntryTimestamp
            if (lastKnownSnapshot != null) {
                newState = freezeOntoAbilities(newState, entityId, lastKnownSnapshot)
            }
            if (departedTimestamp != null && !preStripLinkedExile?.exiledIds.isNullOrEmpty()) {
                newState = newState.copy(departedLinkedExile = newState.departedLinkedExile +
                    (departedTimestamp to preStripLinkedExile.exiledIds))
            }
            // Same last-known-info preservation for the noted-exile snapshot (Tawnos's Coffin):
            // its "return the exiled card with the noted counters" LTB trigger reads it after the
            // source has left.
            val preStripNotedExile = newState.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.NotedExileComponent>()
            // And for the per-recipient damage memory: an ability that outlives its source still
            // knows whom the source dealt damage to (CR 113.7a, CR 608.2h) — Wicked Akuba's
            // "target player dealt damage by this creature this turn", The Fallen's upkeep trigger.
            val preStripDamageMemory = newState.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.DealtDamageToThisGameComponent>()
            // Likewise whom it attacked this turn — Angel of Destiny's end-step trigger still makes
            // the players it attacked lose if the Angel is removed in response.
            val preStripAttackRecord = newState.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()
            // And how many it devoured: Marrow Chomper's enters trigger still counts them if the
            // Chomper is gone by the time the trigger resolves (CR 608.2h).
            val preStripDevoured = newState.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.DevouredComponent>()

            // An exchanged text box ends with the object (CR 400.7). Before the copy revert, which
            // would otherwise carry the exchanged text onto the restored identity.
            newState = newState.updateEntity(entityId) { c ->
                c.revertTextBoxExchange(cardRegistry)
            }
            // Revert permanent-level copy effects (Clone / Mockingbird / "becomes a copy of").
            // Per CR 400.7, a card that changes zones becomes a new object — its copy effect
            // ends and the card returns to its printed characteristics.
            val copyOf = newState.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.identity.CopyOfComponent>()
            val originalCardComponent = copyOf?.originalCardComponent
            if (originalCardComponent != null) {
                newState = newState.updateEntity(entityId) { c -> c.without<FlippedComponent>().withCopyIdentity(originalCardComponent, cardRegistry) }
            }
            // After the copy revert: a copy effect on the melded permanent snapshotted the meld
            // result as its "original", so only the host's own front face is its printed identity.
            if (melded != null) {
                newState = com.wingedsheep.engine.handlers.effects.permanent.types
                    .separateMeldedHost(newState, cardRegistry, entityId, melded)
            }
            if (merged != null) {
                newState = com.wingedsheep.engine.mechanics.MutateCasts.separate(newState, cardRegistry, entityId, merged)
            }

            newState = newState.updateEntity(entityId) { c -> stripBattlefieldComponents(c) }
            newState = removeFloatingEffectsTargeting(newState, entityId)

            // A permanent's battlefield-scoped granted *static* abilities end when it leaves the
            // battlefield (CR 400.7 — the card becomes a new object with no memory). These live in
            // their own GameState list with no floating-effect representation, so prune them here
            // alongside the floating effects. Without this a grant like Roar of the Fifth People's
            // chapter II ("creatures you control have '{T}: Add {R}, {G}, or {W}'") lingers on the
            // card after it hits the graveyard — inert in play (the ability enumerators gate on the
            // granter still being on the battlefield) but still surfaced as an active-effect badge.
            // Player-anchored grants (entityId = a player, e.g. Malicious Eclipse) are untouched.
            newState = newState.copy(
                grantedStaticAbilities = newState.grantedStaticAbilities.filter { it.entityId != entityId }
            )
            newState = ZoneMovementUtils.unpinPlayerTargetLocks(newState, entityId)
            newState = ZoneMovementUtils.unpinCombatRestrictions(newState, entityId)

            // Re-attach LinkedExileComponent on any non-battlefield destination so LTB triggers
            // that reference it (like Seam Rip's return effect or Champion of the Clachan's
            // bounce-back) still have access to it after the source has left. Rule 400.7 is
            // honoured because applyBattlefieldEntry strips the component when the card
            // re-enters the battlefield as a new object.
            if (preStripLinkedExile != null && actualDestZone != Zone.BATTLEFIELD) {
                newState = newState.updateEntity(entityId) { c ->
                    c.with(preStripLinkedExile)
                }
            }
            if (preStripNotedExile != null && actualDestZone != Zone.BATTLEFIELD) {
                newState = newState.updateEntity(entityId) { c ->
                    c.with(preStripNotedExile)
                }
            }
            // Stash the battlefield-exit snapshot on the entity so resolution-time reads that
            // outlive the permanent use last-known information (CR 608.2h) — e.g. TargetController
            // after an earlier step of the same effect destroyed the target. Skipped when a
            // redirect keeps the object on the battlefield (it stays live there). The look-back
            // grants are trigger-time facts read off the ZoneChangeEvent alone; the stash drops them.
            if (lastKnownSnapshot != null && actualDestZone != Zone.BATTLEFIELD) {
                newState = newState.updateEntity(entityId) { c ->
                    c.with(LastKnownPermanentComponent(lastKnownSnapshot.copy(lookBackGrants = null)))
                }
            }
            if (preStripDamageMemory != null && actualDestZone != Zone.BATTLEFIELD) {
                newState = newState.updateEntity(entityId) { c -> c.with(preStripDamageMemory) }
            }
            if (preStripAttackRecord != null && actualDestZone != Zone.BATTLEFIELD) {
                newState = newState.updateEntity(entityId) { c -> c.with(preStripAttackRecord) }
            }
            if (preStripDevoured != null && actualDestZone != Zone.BATTLEFIELD) {
                newState = newState.updateEntity(entityId) { c -> c.with(preStripDevoured) }
            }
        } else {
            // Any further zone change makes a new object (CR 400.7): information about the old
            // battlefield incarnation must not survive it. No-op when the component is absent.
            // The damage memory goes too — also the memory a spell recorded while on the stack.
            // So do counters: a card leaving exile with a silver/study/time counter arrives without
            // it (counters aren't retained across a zone change). Entry counters for a battlefield
            // destination are placed later, during entry setup.
            newState = newState.updateEntity(entityId) { c ->
                c.without<LastKnownPermanentComponent>()
                    .without<com.wingedsheep.engine.state.components.battlefield.DealtDamageToThisGameComponent>()
                    .without<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()
                    .without<com.wingedsheep.engine.state.components.battlefield.DevouredComponent>()
                    .without<CountersComponent>()
            }
        }

        // Consult the old object before a copy reverts or the destination changes its abilities.
        // Restore the same counters after normal cleanup. These are not new placements and
        // therefore neither create events nor interact with counter doublers on entry.
        val counters = container.get<CountersComponent>()
        if (counters != null && actualDestZone != Zone.HAND && actualDestZone != Zone.LIBRARY) {
            val retain = if (leavingBattlefield) {
                state.projectedState.hasKeyword(entityId, AbilityFlag.RETAIN_COUNTERS_EXCEPT_HAND_AND_LIBRARY)
            } else {
                AbilityFlag.RETAIN_COUNTERS_EXCEPT_HAND_AND_LIBRARY in cardComponent.baseFlags &&
                    !container.has<FaceDownComponent>() &&
                    !state.projectedState.hasLostAbilitiesInGraveyard(entityId)
            }
            if (retain) newState = newState.updateEntity(entityId) { it.with(counters) }
        }

        // 7. ENTRY SETUP based on destination
        when (actualDestZone) {
            Zone.BATTLEFIELD -> {
                newState = enterBattlefield(
                    state, newState, entityId, cardComponent, currentZoneKey, destZoneKey, options, events
                )
            }
            Zone.LIBRARY -> {
                if (effectiveLibraryPlacement is LibraryPlacement.Shuffled) {
                    // Drop reveals on every other library card before mixing the new one in
                    newState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                        .clearLibraryReveals(newState, ownerId)
                }
                newState = placeInLibrary(newState, entityId, destZoneKey, effectiveLibraryPlacement)
                if (effectiveLibraryPlacement is LibraryPlacement.Shuffled) {
                    events.add(com.wingedsheep.engine.core.LibraryShuffledEvent(
                        ownerId, causeControllerId = redirectResult.effectControllerId ?: options.shuffleControllerId
                    ))
                }
                // Every library entry in the engine passes through here, which makes this the one
                // place that decides who is allowed to keep seeing the card. It *replaces* the
                // card's reveal audience rather than adding to it, so whatever the card was known
                // as elsewhere — revealed in a hand, public on the battlefield — does not survive
                // being tucked away unless this placement itself grants it. A caller that says
                // nothing gets the safe answer: nobody knows.
                newState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                    .setPlacementKnowledge(
                        newState,
                        listOf(entityId),
                        com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                            .placementAudience(
                                fromZone = fromZone,
                                publiclyRevealed = options.libraryMovePublic,
                                moverId = options.moverId,
                                allPlayers = newState.turnOrder,
                                knownPosition = effectiveLibraryPlacement !is LibraryPlacement.Shuffled,
                            )
                    )
            }
            Zone.EXILE -> {
                newState = newState.addToZone(destZoneKey, entityId)
                // Record where this object came from, so a CR 610.3 "return it to its previous
                // zone" effect can put it back (`CardDestination.ToZoneExiledFrom`). Stamped for
                // every exile that comes through here, not just linked ones. This is the main
                // road, not a choke point: the direct-`addToZone` exiles listed on
                // ExiledFromZoneComponent write the same stamp themselves, and anything still
                // unstamped takes ToZoneExiledFrom's fallback.
                newState = newState.updateEntity(entityId) { c ->
                    c.with(
                        com.wingedsheep.engine.state.components.identity
                            .ExiledFromZoneComponent(
                                fromZone,
                                // A move redirected into exile (Rest in Peace) was exiled by the
                                // replacement's controller, not by whoever was moving it elsewhere.
                                exiledBy = if (destinationZone == Zone.EXILE) options.exiledBy
                                else redirectResult.effectControllerId
                            )
                    )
                }
                if (options.faceDownExile) {
                    // Whatever anyone knew this card as before (a scry, a reveal) doesn't follow the
                    // new object into hiding (CR 400.7). Whoever this effect lets look at it in exile
                    // gets that as its own grant afterwards (CR 406.3).
                    newState = newState.updateEntity(entityId) { c ->
                        c.with(FaceDownComponent)
                            .without<com.wingedsheep.engine.state.components.identity.RevealedToComponent>()
                    }
                }
                // Link the exiled card to a RedirectZoneChange(linkToSource) source (Valgavoth).
                redirectResult.linkSourceId?.let { sourceId ->
                    newState = ZoneMovementUtils.linkExiledToSource(newState, entityId, sourceId)
                }
            }
            Zone.STACK -> {
                newState = newState.pushToStack(entityId)
            }
            else -> {
                // HAND, GRAVEYARD, COMMAND, SIDEBOARD — simple addToZone
                newState = newState.addToZone(destZoneKey, entityId)
            }
        }

        // Capture the committed destination before any replacement rider can move it again.
        val newObject = newState.objectRef(entityId)
        val transitions = mutableListOf(
            ZoneTransitionOutcome(oldObject, newObject, fromZone, actualDestZone, destinationZone)
        )

        // 7b. Rule 712.8a: while a DFC is in a zone other than the battlefield or stack, it has
        // only the characteristics of its front face. Restore the saved front-face CardComponent.
        if (actualDestZone != Zone.BATTLEFIELD && actualDestZone != Zone.STACK) {
            newState = com.wingedsheep.engine.mechanics.BestowCasts.end(newState, entityId)
            newState = com.wingedsheep.engine.mechanics.PrototypeCasts.end(newState, entityId)
            newState = com.wingedsheep.engine.mechanics.SplitSpellCasts.end(newState, entityId)
            newState = com.wingedsheep.engine.mechanics.RoomCharacteristics.combine(newState, entityId, cardRegistry)
            newState = restoreDfcFrontFace(newState, cardRegistry, entityId)
        }

        // 7b'. CR 710.4: a flipped permanent that leaves the battlefield retains no memory of its
        // status — it is its upright half again everywhere else.
        if (actualDestZone != Zone.BATTLEFIELD) {
            val flipped = newState.getEntity(entityId)?.get<FlippedComponent>()
            if (flipped != null) {
                newState = newState.updateEntity(entityId) { c ->
                    c.without<FlippedComponent>().withCopyIdentity(flipped.unflippedCard, cardRegistry)
                }
            }
        }

        // 7c. Clear the CR 903.9a "already asked this stay" marker on every commander zone
        // change. The marker is attached by CommanderZoneChoiceCheck when the owner declines
        // the prompt; clearing it here means the next entry into a non-command zone produces a
        // fresh question, matching the rule's "since the last time state-based actions were
        // checked" wording (a new zone entry resets the clock). Cheap unconditional strip —
        // without<> is a no-op when the component is absent.
        if (newState.getEntity(entityId)?.has<CommanderComponent>() == true) {
            newState = newState.updateEntity(entityId) { c ->
                c.without<CommanderZoneChoiceAskedComponent>()
            }
        }

        // 8. Emit ZoneChangeEvent. A battlefield exit is a sacrifice (CR 701.21) when the central
        // sacrifice hook (trackPermanentSacrifice) pre-marked this entity in pendingSacrificeIds —
        // every sacrifice site routes through that hook, so the dozen call sites stay flag-free.
        // Consume the marker so a later non-sacrifice move of the same id isn't mis-tagged.
        val wasSacrificed = leavingBattlefield && entityId in newState.pendingSacrificeIds
        if (entityId in newState.pendingSacrificeIds) {
            newState = newState.copy(pendingSacrificeIds = newState.pendingSacrificeIds - entityId)
        }
        // Same one-shot lifetime for the discard-cause marker: the redirect check above has already
        // read it, so drop it before any later move of the same card can see a stale cause.
        if (entityId in newState.pendingDiscardCauseControllers) {
            newState = newState.copy(
                pendingDiscardCauseControllers = newState.pendingDiscardCauseControllers - entityId
            )
        }
        if (entityId in newState.pendingCyclingDiscardIds) {
            newState = newState.copy(pendingCyclingDiscardIds = newState.pendingCyclingDiscardIds - entityId)
        }
        events.add(
            ZoneChangeEvent(
                entityId = entityId,
                entityName = cardComponent.name,
                fromZone = fromZone,
                fromFaceDownExile = fromZone == Zone.EXILE && container.has<FaceDownComponent>(),
                toZone = actualDestZone,
                ownerId = ownerId,
                // The former ~16 lastKnown* scalars are now the snapshot's fields; the counter
                // counts derive from its `counters` map (plusOnePlusOneCounters / etc.).
                lastKnown = lastKnownSnapshot,
                simultaneousEntryGroup = options.simultaneousEntryGroup.takeIf { actualDestZone == Zone.BATTLEFIELD },
                exiledByEffect = options.exiledBy?.takeIf {
                    destinationZone == Zone.EXILE && actualDestZone == Zone.EXILE
                },
                putOntoBattlefieldBy = options.moverId?.takeIf { actualDestZone == Zone.BATTLEFIELD && it != ownerId },
                enteredBattlefieldTimestamp = if (actualDestZone == Zone.BATTLEFIELD)
                    newState.getEntity(entityId)?.get<BattlefieldEntryTimestampComponent>()?.timestamp else null,
                xValue = lastKnownCastX,
                wasSacrificed = wasSacrificed,
                destroyedBy = options.destroyedBy.takeIf { leavingBattlefield },
                // Only a battlefield exit can be a craft-material exile; the flag is carried on the
                // ZoneEntryOptions by the Craft cost payment for each chosen material.
                craftMaterial = leavingBattlefield && options.craftMaterial,
                emergeSacrifice = leavingBattlefield && options.emergeSacrifice,
                oldObject = oldObject,
                newObject = newObject,
                requestedDestination = destinationZone,
                meldedPermanent = options.meldedPermanent,
                hadLostGraveyardAbilities = fromZone == Zone.GRAVEYARD &&
                    state.projectedState.hasLostAbilitiesInGraveyard(entityId)
            )
        )

        val partnerIds = listOfNotNull(melded?.partnerId) + merged?.partnerIds(entityId).orEmpty()
        for (partnerId in partnerIds) {
            val partner = moveToZone(
                newState, partnerId, actualDestZone,
                options.copy(skipZoneChangeRedirect = true, meldedPermanent = oldObject,
                    libraryPlacement = effectiveLibraryPlacement),
                fromZoneKey = currentZoneKey
            )
            newState = partner.state
            events.addAll(partner.events.map {
                if (it is ZoneChangeEvent && it.meldedPermanent == oldObject)
                    it.copy(requestedDestination = destinationZone, lastKnown = lastKnownSnapshot) else it
            })
            transitions.addAll(partner.transitions.map { it.copy(requestedDestination = destinationZone) })
            if (actualDestZone == Zone.EXILE) redirectResult.linkSourceId?.let { source ->
                newState = ZoneMovementUtils.linkExiledToSource(newState, partnerId, source)
            }
        }

        // 8a2. Void: track that a nonland permanent left the battlefield this turn.
        // Uses the last-known projected type line so that creature-lands (which carry the
        // land type) correctly do NOT enable void.
        if (leavingBattlefield && lastKnownTypeLine?.isLand == false) {
            newState = newState.copy(nonlandPermanentLeftBattlefieldThisTurn = true)
        }

        // 8a3. Per-player permanent-LTB tracking (Shortcut to Mushrooms, LTR).
        // Counts every permanent type — including lands and tokens — leaving the
        // battlefield this turn under the last-known controller. Credited to the
        // last-known controller (which defaults to ownerId when no ControllerComponent
        // is present) so a Threaten-style steal-and-sacrifice counts for the thief.
        if (leavingBattlefield) {
            newState = newState.updateEntity(controllerId) { playerContainer ->
                val existing = playerContainer.get<PermanentLeftBattlefieldThisTurnComponent>()
                    ?: PermanentLeftBattlefieldThisTurnComponent()
                playerContainer.with(PermanentLeftBattlefieldThisTurnComponent(existing.count + 1))
            }
            // Creature-scoped sibling (Kutzil's Flanker). Uses the last-known projected type line so
            // a creature-land counts only if it was a creature as it left.
            if (lastKnownTypeLine?.isCreature == true) {
                newState = newState.updateEntity(controllerId) { playerContainer ->
                    val existing = playerContainer.get<CreatureLeftBattlefieldThisTurnComponent>()
                        ?: CreatureLeftBattlefieldThisTurnComponent()
                    playerContainer.with(CreatureLeftBattlefieldThisTurnComponent(existing.count + 1))
                }
            }
        }

        // 8b. Track creature deaths inline so subsequent effects can see counts
        if (leavingBattlefield && actualDestZone == Zone.GRAVEYARD && (lastKnownTypeLine ?: cardComponent.typeLine).isCreature) {
            val isToken = container.has<TokenComponent>()
            // Track all creature deaths (including tokens)
            newState = newState.updateEntity(controllerId) { playerContainer ->
                val existing = playerContainer.get<CreaturesDiedThisTurnComponent>()
                    ?: CreaturesDiedThisTurnComponent()
                playerContainer.with(CreaturesDiedThisTurnComponent(existing.count + 1))
            }
            // Track non-token creature deaths separately
            if (!isToken) {
                newState = newState.updateEntity(controllerId) { playerContainer ->
                    val existing = playerContainer.get<NonTokenCreaturesDiedThisTurnComponent>()
                        ?: NonTokenCreaturesDiedThisTurnComponent()
                    playerContainer.with(NonTokenCreaturesDiedThisTurnComponent(existing.count + 1))
                }
            }
            // Record the dying creature as it last existed (CR 603.10 / last-known information) so
            // filtered death conditions can match it ("a non-Zombie creature died this turn", "a
            // creature not named Ebondeath, Dracolich died this turn"). Only the characteristics a
            // filter reads are kept — not the copy/trigger payload the departure snapshot carries —
            // and a face-down creature has no name (CR 708.2a).
            lastKnownSnapshot?.let { lki ->
                val death = filterSnapshotOf(lki)
                newState = recordCreatureDeath(newState, controllerId, death)
            }
        }

        // 8b1. The turn's record of permanents put into a graveyard from the battlefield.
        if (leavingBattlefield && actualDestZone == Zone.GRAVEYARD) {
            newState = recordPermanentPutIntoGraveyard(
                newState, controllerId, (lastKnownTypeLine ?: cardComponent.typeLine).isArtifact, lastKnownCounters.keys
            )
        }

        // 8b1c. Track the card types of permanents put into their *owner's* graveyard or hand from
        // the battlefield ("if an enchantment was put into your graveyard from the battlefield this
        // turn" — Kami of Transience; "if a permanent was returned to your hand from the battlefield
        // this turn" — Miles O'Brien). Last-known projected type line, like 8b1; tokens count.
        if (leavingBattlefield && (actualDestZone == Zone.GRAVEYARD || actualDestZone == Zone.HAND)) {
            newState = recordDepartedCardTypes(
                newState, (lastKnownTypeLine ?: cardComponent.typeLine).cardTypes, controllerId, ownerId, actualDestZone
            )
        }

        // 8b1d. Record a permanent destroyed by a spell or ability (CR 701.8a: moved from the
        // battlefield to its owner's graveyard by a destroy instruction), with the player who
        // controlled that spell or ability, under the permanent's last-known controller. "If a
        // noncreature permanent under your control was destroyed this turn by a spell or ability
        // an opponent controlled" (Cobra Trap). A destruction replaced by another destination
        // (exile instead) isn't recorded; nor is state-based destruction, which no spell or ability
        // performs (`destroyedBy` is null there).
        val destroyedBy = options.destroyedBy
        if (leavingBattlefield && actualDestZone == Zone.GRAVEYARD && destroyedBy != null && lastKnownSnapshot != null) {
            newState = recordDestruction(newState, controllerId, PermanentDestructionRecord(filterSnapshotOf(lastKnownSnapshot), destroyedBy))
        }

        // 8b2. Track creatures exiled from battlefield for opponent's tracking
        // Used by Vren, the Relentless: "creatures exiled under your opponents' control this turn"
        if (leavingBattlefield && actualDestZone == Zone.EXILE && cardComponent.typeLine.isCreature) {
            newState = recordOpponentCreatureExiled(newState, controllerId)
        }

        newState = updateExileManaValues(
            newState, entityId, leavingBattlefield,
            exiledCard = cardComponent.takeIf { actualDestZone == Zone.EXILE && !options.faceDownExile && !container.has<TokenComponent>() }
        )

        // 8b2b. Track cards put into exile this turn, keyed on the card's owner. Summed across
        // all players this gives the game-wide "cards put into exile this turn" count (Ennis,
        // Debate Moderator). Tokens are excluded — a token briefly placed in exile isn't a card —
        // and exile→exile shuffles don't count as a card being "put into exile".
        if (actualDestZone == Zone.EXILE && fromZone != Zone.EXILE && !container.has<TokenComponent>()) {
            newState = recordCardExiled(newState, ownerId)
        }

        // 8b4. "A permanent was put into your hand from the battlefield this turn" (Barrin,
        // Tolarian Archmage). Keyed on the owner, whose hand it goes to; tokens count — a bounced
        // token is put into its owner's hand before it ceases to exist.
        if (leavingBattlefield && actualDestZone == Zone.HAND) {
            newState = recordPermanentReturnedToHand(newState, ownerId)
        }

        newState = updateDiscardReferences(newState, entityId, oldObject, newObject, actualDestZone, options)

        // 8c. Track cards leaving the graveyard
        if (fromZone == Zone.GRAVEYARD) {
            // Strip the "put into a graveyard this turn" stamp — the card is no longer in a
            // graveyard, so neither predicate may carry over to a later graveyard arrival
            // via a different path.
            newState = newState.updateEntity(entityId) { c ->
                c.without<PutIntoGraveyardThisTurnComponent>()
            }
            newState = newState.updateEntity(ownerId) { playerContainer ->
                val existing = playerContainer.get<CardsLeftGraveyardThisTurnComponent>()
                    ?: CardsLeftGraveyardThisTurnComponent()
                playerContainer.with(existing.copy(
                    count = existing.count + 1,
                    creatures = existing.creatures + if (cardComponent.typeLine.isCreature) 1 else 0,
                ))
            }
        }

        // 8d. Graveyard-arrival turn history (descend, creature cards, every card, library mills,
        // and the per-card "put into a graveyard this turn" stamp) — shared with the stack's own
        // resolve / counter / fizzle moves, which don't route through here.
        if (actualDestZone == Zone.GRAVEYARD) {
            newState = recordGraveyardArrival(
                newState, entityId, ownerId, fromZone,
                arrivingCard = newState.getEntity(entityId)?.get<CardComponent>() ?: cardComponent,
                isToken = container.has<TokenComponent>()
            )
        }

        // 8e. Madness (CR 702.35a) — this move was a discard that the madness replacement diverted
        // into exile. Mark the card so only a *discarded-into-exile* card gets the CR 702.35a cast
        // offer, and publish the madness cost as a fixed alternative mana cost so the ordinary
        // cast-from-exile machinery charges it instead of the printed cost (CR 702.35b). The event
        // is what the trigger detector turns into the cast offer; it is emitted after the
        // ZoneChangeEvent so the exile is already history by the time the trigger is built.
        if (!options.skipZoneChangeRedirect && actualDestZone == Zone.EXILE) {
            val madnessCost = ZoneMovementUtils.madnessDiscardExile(
                state, entityId, container, fromZone, destinationZone,
                predicateEvaluator = predicateEvaluator
            )
            if (madnessCost != null) {
                newState = newState.updateEntity(entityId) { c ->
                    c.with(MadnessExiledComponent(ownerId))
                        .with(PlayWithFixedAlternativeManaCostComponent(ownerId, madnessCost))
                }
                events.add(CardExiledWithMadnessEvent(ownerId, entityId, cardComponent.name))
            }
        }

        newState = releaseWhatDepartedSourcesHeld(newState, entityId.takeIf { leavingBattlefield }, events, transitions)

        // 9. Apply redirect additional effects if any
        if (redirectResult.additionalEffect != null) {
            val (updatedState, extraEvents) = ZoneMovementUtils.applyReplacementAdditionalEffect(
                this, newState, redirectResult.additionalEffect, redirectResult.effectControllerId, entityId,
                sourceId = redirectResult.effectSourceId,
                riderTiming = redirectResult.riderTiming
            )
            newState = updatedState
            events.addAll(extraEvents.map { event ->
                if (event is ZoneChangeEvent) event.copy(transitionCause = ZoneTransitionCause.REPLACEMENT_ADDITIONAL)
                else event
            })
            transitions.addAll(extraEvents.filterIsInstance<ZoneChangeEvent>().map { event ->
                ZoneTransitionOutcome(
                    event.oldObject, event.newObject, event.fromZone, event.toZone,
                    event.requestedDestination, ZoneTransitionCause.REPLACEMENT_ADDITIONAL
                )
            })
        }

        return ZoneTransitionResult(
            state = newState,
            events = events,
            redirectResult = redirectResult,
            actualDestination = actualDestZone,
            transitions = transitions
        )
    }

    // Stages of [move], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
    // compilation (see MethodSizeTest).

    /**
     * Counts a permanent put into a graveyard from the battlefield under its last-known controller:
     * as a permanent (Ashen Reaper), as an artifact if its last-known projected type line says so,
     * so an animated or type-changed one counts (Anzrag's Rampage), and by the kinds of counter it
     * had (Churning Reservoir).
     */
    private fun recordPermanentPutIntoGraveyard(
        state: GameState,
        controllerId: EntityId,
        wasArtifact: Boolean,
        counterKinds: Set<CounterType>,
    ): GameState = state.updateEntity(controllerId) { player ->
        var updated = player.with(PermanentsPutIntoGraveyardFromBattlefieldThisTurnComponent(
            (player.get<PermanentsPutIntoGraveyardFromBattlefieldThisTurnComponent>()?.count ?: 0) + 1
        ))
        if (wasArtifact) {
            updated = updated.with(ArtifactsDiedThisTurnComponent((player.get<ArtifactsDiedThisTurnComponent>()?.count ?: 0) + 1))
        }
        if (counterKinds.isNotEmpty()) {
            val existing = player.get<PermanentsWithCountersPutIntoGraveyardThisTurnComponent>()
                ?: PermanentsWithCountersPutIntoGraveyardThisTurnComponent()
            updated = updated.with(existing.with(counterKinds))
        }
        updated
    }

    private fun recordDestruction(state: GameState, controllerId: EntityId, record: PermanentDestructionRecord): GameState =
        state.updateEntity(controllerId) { player ->
            val existing = player.get<PermanentsDestroyedThisTurnComponent>() ?: PermanentsDestroyedThisTurnComponent()
            player.with(PermanentsDestroyedThisTurnComponent(existing.destructions + record))
        }

    /** Counts a creature exiled from [controllerId]'s side for each of their opponents. */
    private fun recordOpponentCreatureExiled(state: GameState, controllerId: EntityId): GameState =
        state.turnOrder.filter { state.areOpponents(it, controllerId) }.fold(state) { current, opponentId ->
            current.updateEntity(opponentId) { player ->
                val existing = player.get<OpponentCreaturesExiledThisTurnComponent>() ?: OpponentCreaturesExiledThisTurnComponent()
                player.with(OpponentCreaturesExiledThisTurnComponent(existing.count + 1))
            }
        }

    private fun recordCardExiled(state: GameState, playerId: EntityId): GameState =
        state.updateEntity(playerId) { player ->
            val existing = player.get<CardsPutIntoExileThisTurnComponent>() ?: CardsPutIntoExileThisTurnComponent()
            player.with(CardsPutIntoExileThisTurnComponent(existing.count + 1))
        }

    private fun recordPermanentReturnedToHand(state: GameState, playerId: EntityId): GameState =
        state.updateEntity(playerId) { player ->
            val existing = player.get<PermanentsPutIntoHandFromBattlefieldThisTurnComponent>() ?: PermanentsPutIntoHandFromBattlefieldThisTurnComponent()
            player.with(PermanentsPutIntoHandFromBattlefieldThisTurnComponent(existing.count + 1))
        }

    private fun recordCreatureDeath(state: GameState, playerId: EntityId, death: com.wingedsheep.engine.state.components.stack.EntitySnapshot): GameState =
        state.updateEntity(playerId) { player ->
            val existing = player.get<CreatureDeathsThisTurnComponent>() ?: CreatureDeathsThisTurnComponent()
            player.with(CreatureDeathsThisTurnComponent(existing.deaths + death))
        }

    /** Phases in and returns what was held "until [departed] leaves the battlefield", adding to [events] and [transitions]. */
    private fun releaseWhatDepartedSourcesHeld(
        state: GameState,
        departed: EntityId?,
        events: MutableList<EngineGameEvent>,
        transitions: MutableList<ZoneTransitionOutcome>,
    ): GameState {
        val (phasedIn, phaseEvents) = phaseInHeldBy(state, listOfNotNull(departed))
        events.addAll(phaseEvents)
        val returns = ZoneReturnService.returnDepartedSources(this, phasedIn)
        events.addAll(returns.events)
        transitions.addAll(returns.transitions)
        return returns.state
    }

    /** The card types this departure adds to the turn's record, under its controller and its owner. */
    private fun recordDepartedCardTypes(
        state: GameState,
        leftTypes: Set<com.wingedsheep.sdk.core.CardType>,
        controllerId: EntityId,
        ownerId: EntityId,
        destination: Zone,
    ): GameState {
        if (leftTypes.isEmpty()) return state
        if (destination != Zone.GRAVEYARD) return state.updateEntity(ownerId) { player ->
            val existing = player.get<CardTypesReturnedToHandFromBattlefieldThisTurnComponent>()
                ?: CardTypesReturnedToHandFromBattlefieldThisTurnComponent()
            player.with(existing.with(leftTypes))
        }
        return state.updateEntity(controllerId) { player ->
            val existing = player.get<com.wingedsheep.engine.state.components.player.ControlledCardTypesPutIntoGraveyardThisTurnComponent>()
                ?: com.wingedsheep.engine.state.components.player.ControlledCardTypesPutIntoGraveyardThisTurnComponent()
            player.with(existing.with(leftTypes))
        }.updateEntity(ownerId) { player ->
            val existing = player.get<CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent>()
                ?: CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent()
            player.with(existing.with(leftTypes))
        }
    }

    private fun updateExileManaValues(
        state: GameState,
        entityId: EntityId,
        leavingBattlefield: Boolean,
        exiledCard: CardComponent?,
    ): GameState {
        var newState = state
        // Notes belong to this incarnation of the permanent. The exiled card need not stay
        // in exile, and a face-down card has no mana cost to contribute.
        if (leavingBattlefield && entityId in newState.notedExileManaValues) {
            newState = newState.copy(notedExileManaValues = newState.notedExileManaValues - entityId)
        }
        if (exiledCard != null) {
            val manaValue = cardRegistry.getCard(exiledCard.cardDefinitionId)?.cmc ?: exiledCard.manaValue
            for (observer in newState.getBattlefield()) {
                if (manaValue <= (newState.notedExileManaValues[observer] ?: 0)) continue
                val definition = newState.getEntity(observer)?.faceUpCardDefinition(cardRegistry) ?: continue
                val power = definition.creatureStats?.power as? CharacteristicValue.Dynamic ?: continue
                if (power.source != DynamicAmounts.highestExiledManaValueNoted()) continue
                if (newState.projectedState.hasLostAllAbilities(observer)) continue
                newState = newState.copy(notedExileManaValues = newState.notedExileManaValues + (observer to manaValue))
            }
        }
        return newState
    }

    /**
     * The permanent [entityId] as it last existed on the battlefield, read off the state before the
     * move. The +1/+1, -1/-1 and total counter counts are derived from its counter map.
     */
    private fun captureLastKnown(
        state: GameState,
        entityId: EntityId,
        container: ComponentContainer,
        cardComponent: CardComponent,
        oldObject: com.wingedsheep.engine.state.ObjectRef?,
        controllerId: EntityId,
        options: ZoneEntryOptions,
    ): com.wingedsheep.engine.state.components.stack.EntitySnapshot {
        val countersComponent = container.get<CountersComponent>()
        val lastKnownCounters = countersComponent?.counters?.filterValues { it > 0 } ?: emptyMap()
        val projected = state.projectedState
        val lastKnownPower = projected.getPower(entityId)
        val lastKnownToughness = projected.getToughness(entityId)
        // Capture the projected typeLine so leaves-battlefield triggers see types/subtypes
        // granted by continuous effects (e.g., Ygra makes other creatures Food artifacts).
        val lastKnownTypeLine = buildProjectedTypeLine(cardComponent, state, entityId)
        // Capture projected keywords so dies/leaves triggers can check keyword filters
        // (e.g., Jackdaw Savior: "whenever a creature you control with flying dies").
        val lastKnownKeywords = projected.getKeywords(entityId)
        // Capture whether the entity had its abilities stripped at leaving time so the
        // dies / leaves-battlefield look-back drops the abilities it had lost
        // (e.g., Xu-Ifit reanimating Festering Goblin without its "When this dies" trigger).
        val lastKnownLostAllAbilities = projected.hasLostAllAbilities(entityId)
        val lastKnownAttachedTo = options.lastKnownAttachedTo ?: container.get<AttachedToComponent>()?.targetId
        // CR 509 combat pairing, captured before the cross-references are torn down: the
        // creatures blocking this one (its BlockedComponent) and the creatures it was blocking
        // (its BlockingComponent). Read by "destroy all creatures blocking or blocked by it".
        val blockingThis = container.get<BlockedComponent>()?.blockerIds ?: emptyList()
        val blockedByThis = container.get<BlockingComponent>()?.blockedAttackerIds ?: emptyList()
        val lastKnownBlockingOrBlockedByIds = (blockingThis + blockedByThis).distinct()
        // Whether it was still an attacking creature as it left (CR 506.4), captured before
        // cleanupCombatReferences strips the live AttackingComponent — "draw a card if it was
        // attacking" (Garna, Bloodfist of Keld) resolves after the death, so it can only read
        // last known information (CR 608.2h).
        val lastKnownWasAttacking = container.has<AttackingComponent>()
        val lastKnownWasBlocking = container.has<BlockingComponent>()
        // …and *what* it was attacking. CR 802.2a keeps naming a defending player after the
        // creature "is no longer attacking" — the player it *was* attacking before it left
        // combat — so an ability that outlives its own attacking source still has an answer.
        // Mindstab Thrull sacrifices itself before the defending player discards.
        val lastKnownAttackedDefenderId = container.get<AttackingComponent>()?.defenderId
        val lastKnownWasToken = container.has<TokenComponent>()
        // Which permanent minted this one — a token is gone from state by the time a
        // leaves-the-battlefield trigger gates (CR 704.5d), so "when the token leaves the
        // battlefield" (Dance of Many) can only recognise *its own* token from here.
        val lastKnownCreatedBy = container
            .get<com.wingedsheep.engine.state.components.identity.CreatedByComponent>()?.creatorId
        val lastKnownDamageDealtByPlayers =
            container.get<DamageDealtByPlayersThisTurnComponent>()?.perPlayer ?: emptyMap()
        val lastKnownDamageSources =
            container.get<com.wingedsheep.engine.state.components.battlefield.DamagedBySourcesThisTurnComponent>()
                ?.sources ?: emptySet()
        // A card is turned face up as it leaves the battlefield for a graveyard (CR 708.4), and
        // the battlefield entity is gone by trigger-gating time either way, so "whenever a
        // face-down creature you control dies" (Yarus, Roar of the Old Gods) has to read this
        // as last-known information (CR 608.2h).
        val lastKnownWasFaceDown = container
            .has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()

        // Was this permanent equipped / enchanted as it left? The live attachment links are torn
        // down by the exit cleanup below (CR 704.5m/n), so "modified/equipped/enchanted creature
        // leaves the battlefield" triggers must freeze it here as last-known information (CR 608.2h).
        val lastKnownAttachments =
            com.wingedsheep.engine.state.components.stack.attachmentLkiOf(state, entityId)
        val lastKnownAttachmentIds = lastKnownAttachments.map { it.entityId }
        val lastKnownAttachedTypeLines = lastKnownAttachmentIds.mapNotNull { attachId ->
            state.getEntity(attachId)
                ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.typeLine
        }
        val lastKnownWasEquipped = lastKnownAttachedTypeLines.any { it.isEquipment }
        val lastKnownWasEnchanted = lastKnownAttachmentIds.any {
            com.wingedsheep.engine.handlers.predicates.isAura(state, state.projectedState, it)
        }
        // "Modified" counts only Auras its controller controls (CR 700.9), so freeze the live answer
        // rather than rebuilding it from wasEquipped/wasEnchanted, which ignore the Aura's controller.
        val lastKnownWasModified =
            com.wingedsheep.engine.handlers.predicates.isModified(state, state.projectedState, entityId)

        // The host this attachment is leaving after, when that host left first.
        val departedHost = container.get<com.wingedsheep.engine.state.components.battlefield.AttachmentHostLeftComponent>()
            ?.takeIf { it.lastKnownHostId == lastKnownAttachedTo }?.hostSnapshot

        return com.wingedsheep.engine.state.components.stack.EntitySnapshot(
            entityId = entityId,
            objectRef = oldObject,
            name = com.wingedsheep.engine.state.components.stack.lastKnownName(container, state.projectedState, entityId),
            battlefieldEntryTimestamp = container.get<BattlefieldEntryTimestampComponent>()?.timestamp,
            manaValue = com.wingedsheep.engine.state.components.stack.permanentManaValue(state, entityId),
            timesMutated = com.wingedsheep.engine.state.components.stack.timesMutatedOf(state, entityId).takeIf { it > 0 },
            damagedCreatureIds = com.wingedsheep.engine.state.components.stack.creaturesDamagedBy(state, entityId),
            power = lastKnownPower,
            toughness = lastKnownToughness,
            basePower = state.projectedState.getBasePower(entityId),
            baseToughness = state.projectedState.getBaseToughness(entityId),
            colors = state.projectedState.getColors(entityId),
            removedGraveyardAbilitiesAt = state.projectedState.removesGraveyardAbilitiesAt(entityId),
            // Mirror the projected type line's subtypes into the snapshot's own `subtypes`
            // field so it carries the same meaning here as on the `fromProjection` path.
            // Read by `TriggeringEntityWas` ("if it wasn't a Demon" — Infernal Vessel),
            // which must see continuous-effect-granted types, not just printed ones.
            subtypes = lastKnownTypeLine?.subtypes?.mapTo(mutableSetOf()) { it.value } ?: emptySet(),
            supertypes = state.projectedState.getSupertypes(entityId),
            controllerId = controllerId,
            ownerId = cardComponent.ownerId,
            counters = lastKnownCounters,
            keywords = lastKnownKeywords,
            lostAllAbilities = lastKnownLostAllAbilities,
            lostAllAbilitiesTimestamp = state.projectedState.abilitiesStrippedAt(entityId),
            typeLine = lastKnownTypeLine,
            landManaTypes = if (projected.hasType(entityId, "LAND"))
                com.wingedsheep.engine.mechanics.mana.LandManaColorInspector.typesLandCouldProduce(
                    state, projected, entityId, cardRegistry, predicateEvaluator
                ) else null,
            cardDefinitionId = cardComponent.cardDefinitionId,
            numberChoices = com.wingedsheep.engine.state.components.stack.numberChoicesOf(state, entityId),
            textChoices = com.wingedsheep.engine.state.components.stack.textChoicesOf(state, entityId),
            colorChoices = com.wingedsheep.engine.state.components.stack.colorChoicesOf(state, entityId),
            notedCardNames = com.wingedsheep.engine.state.components.stack.notedCardNamesOf(state, entityId),
            copiableCard = container.copiableCardComponent(),
            copiableNumericKeywords = container.copiableNumericKeywords(cardRegistry),
            copiableDoubleFaced = container.copiableDoubleFacedComponent { it },
            textChanges = TextChanges.of(state, entityId),
            attachedTo = lastKnownAttachedTo,
            attachedToRef = lastKnownAttachedTo?.let { departedHost?.objectRef ?: state.objectRef(it) },
            attachedHost = departedHost,
            wasEquipped = lastKnownWasEquipped,
            attachmentIds = lastKnownAttachmentIds,
            attachments = lastKnownAttachments,
            wasEnchanted = lastKnownWasEnchanted,
            wasModified = lastKnownWasModified,
            wasCast = container.has<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>(),
            castBy = container.get<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()?.castBy,
            castUsing = container.get<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()?.castUsing,
            sacrificedToCast = container.get<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()?.sacrificed.orEmpty(),
            wasRingBearer = com.wingedsheep.engine.mechanics.targeting.SourceKindProtection.isRingBearer(state, entityId),
            wasMonstrous = container.has<com.wingedsheep.engine.state.components.battlefield.MonstrousComponent>(),
            castFromZone = com.wingedsheep.engine.state.components.stack.castFromZoneOf(container),
            enteredFromZone = container.get<
                com.wingedsheep.engine.state.components.battlefield.EnteredFromZoneComponent
                >()?.zone,
            blockingOrBlockedByIds = lastKnownBlockingOrBlockedByIds,
            wasAttacking = lastKnownWasAttacking,
            hadToAttack = container.get<AttackingComponent>()?.hadToAttack == true,
            wasGoaded = projected.isCreature(entityId) &&
                com.wingedsheep.engine.mechanics.combat.GoadRules(state, cardRegistry, predicateEvaluator)
                    .isGoaded(entityId),
            wasBlocking = lastKnownWasBlocking,
            wasAttackingOrBlockingAlone = com.wingedsheep.engine.state.components.stack.attackingOrBlockingAlone(state, entityId),
            wasBlockedThisTurn = container.get<com.wingedsheep.engine.state.components.combat.CombatPartnersThisTurnComponent>()?.becameBlocked == true,
            wasTapped = container.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>(),
            attackedDefenderId = lastKnownAttackedDefenderId,
            wasToken = lastKnownWasToken,
            createdBy = lastKnownCreatedBy,
            damageDealtByPlayers = lastKnownDamageDealtByPlayers,
            damageSources = lastKnownDamageSources,
            wasFaceDown = lastKnownWasFaceDown,
            wasTurnedFaceUpThisTurn = container.has<com.wingedsheep.engine.state.components.identity.TurnedFaceUpThisTurnComponent>(),
            wasBlitzed = container.has<com.wingedsheep.engine.state.components.battlefield.BlitzedComponent>(),
            enteredOnTurn = state.turnNumber.takeIf {
                container.has<com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent>()
            },
            chosenCreature = container.chosenCreatureChoice(),
            copyTriggeredAbilities = com.wingedsheep.engine.state.components.stack.captureCopyTriggeredAbilities(state, entityId),
            statusWords = predicateEvaluator.statusWordsOf(state, entityId),
            lookBackGrants = options.lookBackGrants
                ?: LookBackGrants.of(state, entityId, cardRegistry, conditionEvaluator),
        )
    }

    /** A same-zone instruction: at most the card is re-placed within its library. */
    private fun stayInZone(
        state: GameState,
        entityId: EntityId,
        ownerId: EntityId,
        currentZoneKey: ZoneKey,
        destZoneKey: ZoneKey,
        effectiveLibraryPlacement: LibraryPlacement,
        options: ZoneEntryOptions,
        redirectResult: ZoneChangeRedirectResult,
    ): ZoneTransitionResult {
        val actualDestZone = redirectResult.destinationZone
        var retained = state
        val retainedEvents = mutableListOf<EngineGameEvent>()
        if (actualDestZone == Zone.LIBRARY) {
            retained = retained.removeFromZone(currentZoneKey, entityId)
            retained = placeInLibrary(retained, entityId, destZoneKey, effectiveLibraryPlacement)
            if (effectiveLibraryPlacement is LibraryPlacement.Shuffled) {
                retained = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                    .clearLibraryReveals(retained, ownerId)
                retainedEvents.add(com.wingedsheep.engine.core.LibraryShuffledEvent(
                        ownerId, causeControllerId = redirectResult.effectControllerId ?: options.shuffleControllerId
                    ))
            } else {
                retained = retained.keepLibraryTopGrantsSince(state)
                retainedEvents.add(com.wingedsheep.engine.core.LibraryReorderedEvent(ownerId, 1))
            }
            retained = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                .setPlacementKnowledge(
                    retained, listOf(entityId),
                    com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils.placementAudience(
                        fromZone = actualDestZone,
                        publiclyRevealed = options.libraryMovePublic,
                        moverId = options.moverId,
                        allPlayers = retained.turnOrder,
                        knownPosition = effectiveLibraryPlacement !is LibraryPlacement.Shuffled
                    )
                )
        }
        val extra = redirectResult.additionalEffect
        if (extra != null) {
            val (afterExtra, extraEvents) = ZoneMovementUtils.applyReplacementAdditionalEffect(
                this, retained, extra, redirectResult.effectControllerId, entityId,
                sourceId = redirectResult.effectSourceId, riderTiming = redirectResult.riderTiming
            )
            retained = afterExtra
            retainedEvents.addAll(extraEvents.map { event ->
                if (event is ZoneChangeEvent) event.copy(transitionCause = ZoneTransitionCause.REPLACEMENT_ADDITIONAL)
                else event
            })
        }
        return ZoneTransitionResult(
            retained, retainedEvents, redirectResult, actualDestZone,
            retainedEvents.filterIsInstance<ZoneChangeEvent>().map { event ->
                ZoneTransitionOutcome(event.oldObject, event.newObject, event.fromZone, event.toZone,
                    event.requestedDestination, ZoneTransitionCause.REPLACEMENT_ADDITIONAL)
            }
        )
    }

    private fun freezeOntoSpells(
        state: GameState,
        entityId: EntityId,
        lastKnownSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot,
    ): GameState {
        var newState = state
        // Freeze last-known information onto any pending "copy your next spell" rider this
        // permanent created (CR 608.2h / 113.7a). The rider outlives its source — the ability
        // already resolved, so killing the source doesn't remove it — but its `spellFilter` may
        // read the source's own characteristics, e.g. Loki Laufeyson's "mana value less than or
        // equal to Loki's power". Once the source is gone the filter must use the characteristics
        // it last had on the battlefield, not its printed ones.
        //
        // Stamped here, at departure, rather than when the rider was created: the source's power
        // can change in between (Loki arms the rider at 2/1, powers up to 4/3, then dies — the
        // cap is 4, not 2). Only the first departure stamps; a rider whose source already left
        // keeps that snapshot, so a later blink of the same EntityId can't overwrite the
        // last-known state the rider is entitled to read.
        val pending = newState.pendingSpellCopies
        if (pending.any { it.sourceId == entityId && it.lastKnownSourceSnapshot == null }) {
            newState = newState.copy(
                pendingSpellCopies = pending.map { copy ->
                    if (copy.sourceId == entityId && copy.lastKnownSourceSnapshot == null) {
                        copy.copy(lastKnownSourceSnapshot = lastKnownSnapshot)
                    } else copy
                }
            )
        }

        // Freeze last-known information onto every spell on the stack this permanent convoked
        // (CR 702.51c), so "each creature that convoked this spell connives" can still have it
        // connive as the object it was (CR 701.50b — Lethal Scheme). Only the visit that
        // convoked counts: the entry stamp must match the one recorded at the tap, so a
        // convoker that was blinked and then leaves again doesn't overwrite its first exit.
        for (stackItemId in newState.stack) {
            val item = newState.getEntity(stackItemId) ?: continue
            // An attack trigger refers to the creatures that caused it. Preserve this visit's
            // power if one leaves, even if the same card comes back before resolution.
            val ability = item.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>()
            val trigger = ability?.triggerContext
            if (ability != null && trigger != null && trigger.capturedAttackerDefenders?.containsKey(entityId) == true &&
                entityId !in trigger.departedAttackerPower
            ) {
                val powers = trigger.departedAttackerPower + (entityId to (lastKnownSnapshot.power ?: 0))
                newState = newState.updateEntity(stackItemId) { c ->
                    c.with(ability.copy(triggerContext = trigger.copy(departedAttackerPower = powers)))
                }
            }
            val spell = item.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() ?: continue
            if (spell.convokedCreatures[entityId] != (lastKnownSnapshot.battlefieldEntryTimestamp ?: 0L)) continue
            if (entityId in spell.convokedLastKnown) continue
            newState = newState.updateEntity(stackItemId) { c ->
                c.with(spell.copy(convokedLastKnown = spell.convokedLastKnown + (entityId to lastKnownSnapshot)))
            }
        }
        return newState
    }

    private fun stripExileMarkers(state: GameState, entityId: EntityId): GameState {
        var newState = state
        val entityContainer = newState.getEntity(entityId)
        if (entityContainer != null && entityContainer.has<FaceDownComponent>()) {
            newState = newState.updateEntity(entityId) { c -> c.without<FaceDownComponent>() }
        }
        // The "which zone was this exiled from" stamp is only meaningful while the object is
        // actually in exile, so drop it on the way out. One exit reuses the entity id and
        // doesn't come through here — StackResolver's cast-from-exile — and clears it itself.
        // An exile → exile move (CR 406.7) re-stamps it below.
        if (entityContainer != null &&
            entityContainer.has<com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent>()
        ) {
            newState = newState.updateEntity(entityId) { c ->
                c.without<com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent>()
            }
        }
        // A look grant ("you may look at that card for as long as it remains exiled", or a
        // latched "you may look at cards exiled with this") lasts only while the card stays
        // exiled; the entity id is reused, so a later face-down exile must not inherit it
        // (CR 400.7). The non-ZoneTransition exits above (cast from exile, meld)
        // strip it themselves; an exile → exile move is a new object too.
        if (entityContainer != null && entityContainer.has<com.wingedsheep.engine.state.components.identity.MayLookAtInExileComponent>()) {
            newState = newState.updateEntity(entityId) { c -> c.without<com.wingedsheep.engine.state.components.identity.MayLookAtInExileComponent>() }
        }
        // A suspended card that leaves exile by any non-cast path (returned to hand,
        // shuffled in, exiled elsewhere) is no longer suspended (CR 702.62b). The cast
        // path is guarded separately: the countdown's intervening-if needs a time counter
        // and the cast trigger needs the card still exiled, so a leftover marker is inert there.
        if (entityContainer != null &&
            entityContainer.has<com.wingedsheep.engine.state.components.battlefield.SuspendedComponent>()
        ) {
            newState = newState.updateEntity(entityId) { c ->
                c.without<com.wingedsheep.engine.state.components.battlefield.SuspendedComponent>()
            }
        }
        // Likewise a Paradigm card that leaves exile by any non-cast path stops recurring —
        // the marker is what the engine keys on, so drop it.
        if (entityContainer != null &&
            entityContainer.has<com.wingedsheep.engine.state.components.battlefield.ParadigmComponent>()
        ) {
            newState = newState.updateEntity(entityId) { c ->
                c.without<com.wingedsheep.engine.state.components.battlefield.ParadigmComponent>()
            }
        }
        // A foretold card that leaves exile by any non-cast path is no longer foretold
        // (CR 702.143c, CR 400.7): drop the marker and the foretell cost it published, so a later
        // exile-and-cast of the new object neither reads "was foretold" nor pays the foretell cost.
        if (entityContainer != null &&
            entityContainer.has<com.wingedsheep.engine.state.components.identity.ForetoldComponent>()
        ) {
            newState = newState.updateEntity(entityId) { c ->
                c.without<com.wingedsheep.engine.state.components.identity.ForetoldComponent>()
                    .without<PlayWithFixedAlternativeManaCostComponent>()
            }
        }
        // A madness card leaving exile — cast, put into the graveyard by its own trigger, or
        // moved by anything else — is done with madness (CR 702.35a offers the cast once). Drop
        // the marker *and* the fixed madness cost it published: a lingering fixed alternative
        // cost would silently re-price a later flashback-style cast from the graveyard.
        if (entityContainer != null && entityContainer.has<MadnessExiledComponent>()) {
            newState = newState.updateEntity(entityId) { c ->
                c.without<MadnessExiledComponent>()
                    .without<PlayWithFixedAlternativeManaCostComponent>()
            }
        }
        return newState
    }

    /**
     * "You discarded this card this turn" names the discarded object only while it stays that object
     * (CR 400.7). Any later move — out of the graveyard (reanimation, exile, bounce), off the
     * battlefield a replacement diverted the discard onto — makes a new object that was not discarded.
     *
     * The one move that keeps it is the one a resolving madness ability makes when the card wasn't
     * cast (CR 400.7k, 702.35c): effects referencing the discarded card can still find it. Those are the
     * discard record (Shadow of the Grave's ruling) and the abilities waiting to resolve that
     * discarded the card or triggered on the discard, on the stack or delayed.
     *
     * A cast bypasses [moveToZone] and prunes the record in SpellCaster instead.
     */
    private fun updateDiscardReferences(
        state: GameState,
        entityId: EntityId,
        oldObject: ObjectRef?,
        newObject: ObjectRef?,
        destination: Zone,
        options: ZoneEntryOptions,
    ): GameState {
        if (!options.uncastMadness || oldObject == null || newObject == null || destination !in PUBLIC_OBJECT_ZONES) {
            return untrackDiscardedCard(state, entityId)
        }
        var newState = state.copy(delayedTriggers = state.delayedTriggers.map {
            it.copy(objectReferences = it.objectReferences.followingUncastMadness(oldObject, newObject))
        })
        for (stackId in newState.stack) newState = newState.updateEntity(stackId) { ability ->
            val triggered = ability.get<TriggeredAbilityOnStackComponent>()
            val activated = ability.get<ActivatedAbilityOnStackComponent>()
            when {
                triggered != null -> ability.with(triggered.copy(
                    objectReferences = triggered.objectReferences.followingUncastMadness(oldObject, newObject)))
                activated != null -> ability.with(activated.copy(
                    objectReferences = activated.objectReferences.followingUncastMadness(oldObject, newObject)))
                else -> ability
            }
        }
        return newState
    }

    /** Hands the departed permanent's snapshot to every pending trigger and stack ability that reads it. */
    private fun freezeOntoAbilities(
        state: GameState,
        entityId: EntityId,
        lastKnownSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot,
    ): GameState {
        var newState = state
        val departedTimestamp = lastKnownSnapshot.battlefieldEntryTimestamp
        val withDeparture = { pending: com.wingedsheep.engine.event.PendingTrigger ->
            val withTriggering = if (lastKnownSnapshot.objectRef != null && pending.objectReferences.triggering == lastKnownSnapshot.objectRef) {
                pending.copy(triggerContext = pending.triggerContext.copy(
                    triggeringLastKnownSnapshot = lastKnownSnapshot,
                    lastKnownPower = lastKnownSnapshot.power,
                    lastKnownToughness = lastKnownSnapshot.toughness,
                ))
            } else pending
            // The source left before its trigger reached the stack: freeze the visit that
            // triggered it, the same stamp an ability already on the stack gets below.
            if (withTriggering.sourceId == entityId && withTriggering.lastKnownSourceSnapshot == null &&
                withTriggering.sourceBattlefieldTimestamp == departedTimestamp
            ) withTriggering.copy(lastKnownSourceSnapshot = lastKnownSnapshot)
            // Its source attachment already left, and now the host it was attached to does.
            else withTriggering.copy(
                lastKnownSourceSnapshot = withTriggering.lastKnownSourceSnapshot?.withHostDeparture(lastKnownSnapshot),
                triggerContext = withTriggering.triggerContext.withHostDeparture(lastKnownSnapshot),
            )
        }
        newState = newState.copy(
            pendingTriggers = newState.pendingTriggers.map(withDeparture),
            triggersBeingPlaced = newState.triggersBeingPlaced.map(withDeparture),
        )
        for (stackId in newState.stack) {
            val stackEntity = newState.getEntity(stackId) ?: continue
            val activated = stackEntity.get<ActivatedAbilityOnStackComponent>()
            activated?.lastKnownSourceSnapshot?.let { source ->
                val updated = source.withHostDeparture(lastKnownSnapshot)
                if (updated !== source) newState = newState.updateEntity(stackId) {
                    it.with(activated.copy(lastKnownSourceSnapshot = updated))
                }
            }
            if (activated != null && activated.sourceId == entityId &&
                activated.lastKnownSourceSnapshot == null &&
                activated.sourceBattlefieldTimestamp == departedTimestamp
            ) {
                newState = newState.updateEntity(stackId) {
                    it.with(activated.copy(lastKnownSourceSnapshot = lastKnownSnapshot))
                }
            }
            // A permanent tapped to pay this activation's cost is read "as it last existed on
            // the battlefield" once it has gone (CR 608.2h) — Impelled Giant's X is the tapped
            // creature's power at its departure, pumps after the tap included, not the
            // cost-time capture. Only the visit that paid the cost is re-stamped.
            if (activated != null && entityId in activated.tappedPermanents) {
                val current = newState.getEntity(stackId)?.get<ActivatedAbilityOnStackComponent>() ?: activated
                val captured = current.tappedEntitySnapshots.firstOrNull { it.entityId == entityId }
                if (captured == null || captured.battlefieldEntryTimestamp == departedTimestamp) {
                    val restamped = current.tappedEntitySnapshots.filterNot { it.entityId == entityId } + lastKnownSnapshot
                    newState = newState.updateEntity(stackId) {
                        it.with(current.copy(tappedEntitySnapshots = restamped))
                    }
                }
            }
            val triggered = stackEntity.get<TriggeredAbilityOnStackComponent>()
            // A non-targeted triggering permanent may be read when this ability resolves
            // (enlist). Capture its departure, not its characteristics when the cost was paid.
            if (triggered != null && triggered.objectReferences.triggering == lastKnownSnapshot.objectRef &&
                lastKnownSnapshot.objectRef != null
            ) {
                newState = newState.updateEntity(stackId) {
                    it.with(triggered.copy(triggerContext = triggered.triggerContext?.copy(
                        triggeringLastKnownSnapshot = lastKnownSnapshot,
                        lastKnownPower = lastKnownSnapshot.power,
                        lastKnownToughness = lastKnownSnapshot.toughness,
                    )))
                }
            }
            if (triggered != null) {
                val current = newState.getEntity(stackId)?.get<TriggeredAbilityOnStackComponent>() ?: triggered
                val source = current.lastKnownSourceSnapshot?.withHostDeparture(lastKnownSnapshot)
                val trigger = current.triggerContext?.withHostDeparture(lastKnownSnapshot)
                if (source !== current.lastKnownSourceSnapshot || trigger !== current.triggerContext) {
                    newState = newState.updateEntity(stackId) {
                        it.with(current.copy(lastKnownSourceSnapshot = source, triggerContext = trigger))
                    }
                }
            }
            if (triggered != null && triggered.sourceId == entityId &&
                triggered.lastKnownSourceSnapshot == null &&
                triggered.sourceBattlefieldTimestamp == departedTimestamp
            ) {
                newState = newState.updateEntity(stackId) {
                    it.with((it.get<TriggeredAbilityOnStackComponent>() ?: triggered).copy(lastKnownSourceSnapshot = lastKnownSnapshot))
                }
            }
        }
        return newState
    }

    /**
     * Puts [entityId] onto the battlefield, with everything that applies as it enters.
     * [stateBefore] is the state before the move; [events] collects what entering emits.
     */
    private fun enterBattlefield(
        stateBefore: GameState,
        detached: GameState,
        entityId: EntityId,
        cardComponent: CardComponent,
        currentZoneKey: ZoneKey,
        destZoneKey: ZoneKey,
        options: ZoneEntryOptions,
        events: MutableList<EngineGameEvent>,
    ): GameState {
        val fromZone = currentZoneKey.zoneType
        val destControllerId = destZoneKey.ownerId
        var newState = detached
        // Rule 400.7: a card that changes zones becomes a new object with no memory
        // of its previous existence. Floating effects targeting it are stripped on the
        // way out (see step 4); granted triggered/activated abilities have to be
        // dropped here, on re-entry, because the leaves-battlefield trigger detection
        // for the previous incarnation needs to read them via state during the exit
        // event. By the time we reach this point those triggers are already queued on
        // the stack with their own captured ability data, so it is safe to wipe.
        newState = newState.withoutObjectGrants(entityId)
        // A granted "enters as a copy of the chosen creature" (Mystic Reflection) is the
        // last copy effect applied, so it wins over the entrant's own as-enters choice;
        // among several, the one the controller chose to apply last (asked by replay).
        // A face-down entrant is modified too: it copies under its face-down status (CR 708.10).
        val grantedCopy = com.wingedsheep.engine.handlers.effects.copy
            .GrantedEntryCopy.find(newState, entityId, predicateEvaluator, destControllerId)
        var grantedChoice: com.wingedsheep.engine.handlers.effects.copy.EntryCopyChoice? = null
        if (grantedCopy != null) {
            val (choice, decided) = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy
                .decide(newState, grantedCopy, entityId, cardComponent.name, destControllerId, options.entryCopy)
            grantedChoice = choice
            newState = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.spend(decided, grantedCopy)
            if (options.faceDown) newState = com.wingedsheep.engine.handlers.effects.copy.EffectCopyEntry
                .apply(newState, entityId, choice)
        }
        val entryCopyChoice = grantedChoice ?: options.entryCopy
        if (!options.faceDown) {
            entryCopyChoice?.let { choice ->
                // Face tracking belongs to the physical entrant, not the copied definition.
                newState = stampDoubleFacedFrontFace(newState, cardRegistry, entityId)
                newState = com.wingedsheep.engine.handlers.effects.copy.EffectCopyEntry.apply(newState, entityId, choice)
            }
            newState = com.wingedsheep.engine.mechanics.GraveyardText.apply(newState, entityId, destControllerId, cardRegistry)
        }
        newState = newState.addToZone(destZoneKey, entityId)
        if (!options.faceDown) options.entersWith?.takeIf {
            // Judged against the board before this entry: cards entering in the same instruction
            // don't affect each other's gate.
            it.onlyIf == null || EntryCharacteristics.riderApplies(
                EntersWithReplacements.prospectiveEntryView(
                    newState, entityId, options.entryCounterReplacementState ?: stateBefore),
                entityId, destControllerId, it, cardRegistry, predicateEvaluator)
        }?.let {
            newState = com.wingedsheep.engine.handlers.effects.zones.CharacteristicsEntry
                .apply(newState, entityId, destControllerId, it)
        }
        newState = applyBattlefieldEntry(
            newState, entityId, cardComponent, destControllerId,
            options.copy(entryCopy = entryCopyChoice, tapped = options.tapped ||
                (entryCopyChoice?.copiedCard != null && entryCopyChoice.replacement.tappedIfCopied)), fromZone
        )
        if (!options.faceDown) options.asAura?.let { newState = it.apply(newState, entityId, destControllerId) }
        if (!options.faceDown) options.asNonAura?.let { newState = it.apply(newState, entityId, destControllerId) }
        if (!options.faceDown && options.entryChoices.isNotEmpty()) {
            newState = newState.updateEntity(entityId) { c ->
                val recorded = options.entryChoices.entries.fold(c) { acc, (slot, value) -> acc.withCastChoice(slot, value) }
                val modeId = (options.entryChoices[com.wingedsheep.sdk.scripting.ChoiceSlot.MODE]
                    as? com.wingedsheep.engine.state.components.battlefield.ChoiceValue.TextChoice)?.text
                if (modeId == null) recorded
                else com.wingedsheep.engine.state.components.identity.EntryCharacteristicsBaking
                    .bake(recorded, modeId, cardRegistry)
            }
        }
        val entryCounterTotals = options.entryCounters.takeIf { it.isNotEmpty() }?.let {
            mutableMapOf<com.wingedsheep.sdk.core.CounterType, Int>()
        }
        if (!options.faceDown) {
            for (riotMode in options.grantedRiotModes) {
                if (entryCounterTotals != null && riotMode == com.wingedsheep.sdk.dsl.RIOT_MODE_COUNTER) {
                    val kind = com.wingedsheep.sdk.core.CounterType.PLUS_ONE_PLUS_ONE
                    entryCounterTotals[kind] = (entryCounterTotals[kind] ?: 0) + 1
                    continue
                }
                val (riotState, riotEvents) = EntersWithReplacements.applyGrantedRiotBranch(
                    newState, entityId, destControllerId, riotMode, cardComponent.name,
                    predicateEvaluator = predicateEvaluator
                )
                newState = riotState
                events.addAll(riotEvents)
            }
        }
        if (!options.faceDown && options.devoured.isNotEmpty()) {
            newState = newState.updateEntity(entityId) {
                it.with(com.wingedsheep.engine.state.components.battlefield.DevouredComponent(options.devoured))
            }
            val entered = newState.getEntity(entityId)?.get<CardComponent>()
            val devour = entered?.let { cardRegistry.getCard(it.cardDefinitionId) }?.script?.replacementEffects
                ?.filterIsInstance<com.wingedsheep.sdk.scripting.EntersWithDevour>()?.firstOrNull()
            val counters = options.devoured.size * (devour?.multiplier ?: 0)
            if (devour != null && entryCounterTotals != null) {
                entryCounterTotals[devour.counterType] = (entryCounterTotals[devour.counterType] ?: 0) + counters
            } else if (devour != null) {
                val (devourState, devourEvents) = EntersWithReplacements.placeEntryCounters(
                    newState, entityId, devour.counterType, counters, destControllerId, entered.name,
                    predicateEvaluator = predicateEvaluator)
                newState = devourState
                events.addAll(devourEvents)
            }
        }
        options.auraHostId?.let { host ->
            val (attached, attachmentEvents) =
                com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachmentMover.attach(
                    newState, entityId, host, destControllerId)
            newState = attached
            events.addAll(attachmentEvents)
        }
        // Record entry for per-player ETB-by-type tracking (Mechan Shieldmate and similar).
        // This pipeline records via PermanentEntryTracker.record directly rather than
        // BattlefieldEntry.place because the read must happen *after* applyBattlefieldEntry
        // wires the controller — only then does projection see the right controller.
        newState = PermanentEntryTracker.record(newState, destControllerId, entityId, options.simultaneousEntryGroup)
        if (!options.faceDown && options.entryChoices.isNotEmpty()) {
            newState = EntryRiderReplacements.queueOwnChoiceRiders(newState, entityId, destControllerId,
                newState.getEntity(entityId)?.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) })
        }
        // Handle Saga entering the battlefield (Rule 714.3a)
        val (sagaState, sagaEvents) = ZoneMovementUtils.applySagaEntryIfNeeded(newState, entityId, predicateEvaluator, entryCounterTotals)
        newState = sagaState
        events.addAll(sagaEvents)
        // Handle the intrinsic entry counters of a planeswalker (loyalty, CR 306.5b) or a
        // battle (defense, CR 310.4b). The helper skips face-down entries itself — a
        // face-down permanent is a nameless 2/2 creature with no printed loyalty or
        // defense (CR 708.2a).
        val (entryCounterState, entryCounterEvents) = ZoneMovementUtils.applyIntrinsicEntryCountersIfNeeded(
            newState, entityId, destControllerId, cardRegistry,
            predicateEvaluator = predicateEvaluator, counterTotals = entryCounterTotals
        )
        newState = entryCounterState
        events.addAll(entryCounterEvents)
        // Counter placement replaces the complete entry event once per counter kind.
        // Collect supplied and intrinsic/printed counters before applying modifiers, using
        // replacement sources from before this event and prospective entrant characteristics.
        if (options.entryCounters.isNotEmpty()) {
            val prospective by lazy {
                EntersWithReplacements.prospectiveEntryView(
                    newState, entityId, options.entryCounterReplacementState ?: stateBefore)
            }
            for (entry in options.entryCounters) {
                val matches = entry.onlyIf?.let { filter ->
                    predicateEvaluator.matches(prospective, prospective.projectedState, entityId, filter,
                        com.wingedsheep.engine.handlers.PredicateContext(
                            sourceId = options.entryCounterSourceId,
                            controllerId = options.entryCounterEffectControllerId ?: destControllerId))
                } ?: true
                if (matches) entryCounterTotals!![entry.counterType] = (entryCounterTotals[entry.counterType] ?: 0) + entry.count
            }
        }
        val entryCopy = entryCopyChoice?.takeIf { it.copiedCard != null && !options.faceDown }
        entryCopy?.replacement?.whenCopied?.let { effect ->
            entryCopy.copiedEntity?.let { copied ->
                events += com.wingedsheep.engine.handlers.effects.copy.copyChosenEvent(
                    newState, entityId, entryCopy.copiedCard?.name ?: cardComponent.name, destControllerId, copied, effect
                )
            }
        }
        for (rider in entryCopy?.replacement?.entersWithCounters.orEmpty()) {
            val kinds = EntersWithReplacements.copyEntryCounters(
                newState, rider, entityId, entryCopy?.copiedEntity, destControllerId, xValue = null,
                predicateEvaluator = predicateEvaluator)
            for ((kind, count) in kinds) {
                if (entryCounterTotals != null) {
                    entryCounterTotals[kind] = (entryCounterTotals[kind] ?: 0) + count
                } else {
                    val (afterCounters, counterEvents) = EntersWithReplacements.placeEntryCounters(
                        newState, entityId, kind,
                        count, destControllerId, newState.getEntity(entityId)?.get<CardComponent>()?.name ?: "",
                        predicateEvaluator = predicateEvaluator)
                    newState = afterCounters
                    events.addAll(counterEvents)
                }
            }
        }
        if (entryCounterTotals != null) {
            val (afterCounters, counterEvents) = EntersWithReplacements.applyOnEntry(
                newState, entityId, destControllerId, cardRegistry,
                predicateEvaluator = predicateEvaluator, preEntryZone = currentZoneKey,
                suppliedCounters = entryCounterTotals,
                replacementSourceState = options.entryCounterReplacementState ?: stateBefore)
            newState = afterCounters
            events.addAll(counterEvents)
            if (counterEvents.none { it is com.wingedsheep.engine.core.CountersAddedEvent &&
                    it.counterType == com.wingedsheep.sdk.core.CounterType.PLUS_ONE_PLUS_ONE }) {
                for (mode in options.grantedRiotModes.filter { it == com.wingedsheep.sdk.dsl.RIOT_MODE_COUNTER }) {
                    val (hasteState, hasteEvents) = EntersWithReplacements.applyGrantedRiotBranch(
                        newState, entityId, destControllerId, com.wingedsheep.sdk.dsl.RIOT_MODE_HASTE,
                        cardComponent.name, predicateEvaluator)
                    newState = hasteState
                    events.addAll(hasteEvents)
                }
            }
        }
        // "This creature enters prepared" (CR 722.3a) holds however it enters — reanimated,
        // blinked, or put onto the battlefield from hand or library — not only when cast.
        // Read the definition after any entry copy so a clone sees what it copied.
        if (!options.faceDown) {
            val enteringDef = newState.getEntity(entityId)?.get<CardComponent>()
                ?.let { cardRegistry.getCard(it.cardDefinitionId) }
            if (enteringDef != null) {
                newState = com.wingedsheep.engine.mechanics.stack.PreparationLogic
                    .enterPreparedIfKeyworded(newState, entityId, enteringDef, destControllerId)
                // "As this enters, …" (OnEnterRun), however an effect moved it here. A
                // battlefield-to-battlefield redirect isn't an entry.
                if (fromZone != Zone.BATTLEFIELD) {
                    newState = EntryRiderReplacements.queueOnEnterRun(
                        newState, entityId, cardRegistry, predicateEvaluator)
                }
            }
        }
        if (entryCopy?.replacement?.exileCopiedCard == true && entryCopy.copiedEntity != null) {
            val exiled = moveToZone(newState, entryCopy.copiedEntity, Zone.EXILE)
            newState = exiled.state
            events.addAll(exiled.events)
        }
        return newState
    }

    /**
     * [LookBackGrants.frozen] for entities that leave as one simultaneous event but move one call at a
     * time — hand each its entry through [ZoneEntryOptions.lookBackGrants]. Without it every move names
     * its own look-back event, and the trigger detectors read the group as successive instructions (a
     * watcher sacrificed first wouldn't see the others die). [moveToZoneBatch] does this itself.
     */
    fun freezeLookBack(state: GameState, entityIds: Collection<EntityId>): Map<EntityId, LookBackGrants> =
        if (entityIds.size < 2) emptyMap() else LookBackGrants.frozen(state, entityIds, cardRegistry, conditionEvaluator)

    /**
     * Move multiple entities to a zone, as one simultaneous event. For library destinations, defers
     * shuffling until all cards are placed.
     */
    fun moveToZoneBatch(
        state: GameState,
        entityIds: List<EntityId>,
        destinationZone: Zone,
        options: ZoneEntryOptions = ZoneEntryOptions()
    ): ZoneTransitionResult {
        val (entryGroup, stateForMoves) = if (destinationZone == Zone.BATTLEFIELD && entityIds.size > 1) {
            state.newRoutingId()
        } else null to state
        // One event: a departing source still applies and an arriving one does not yet apply.
        val originalBoard = if (entityIds.size > 1) stateForMoves else null
        var currentState = stateForMoves
        val allEvents = mutableListOf<EngineGameEvent>()
        val transitions = mutableListOf<ZoneTransitionOutcome>()
        // One simultaneous event: freeze every look-back grant before the first move.
        val lookBack = LookBackGrants.frozen(state, entityIds, cardRegistry, conditionEvaluator)

        for (entityId in entityIds) {
            // For batch library moves with Shuffled placement, don't shuffle per-card
            val perCardOptions = if (destinationZone == Zone.LIBRARY &&
                options.libraryPlacement is LibraryPlacement.Shuffled
            ) {
                // Place at bottom first, shuffle once at end
                options.copy(libraryPlacement = LibraryPlacement.Bottom)
            } else {
                options
            }

            val result = moveToZone(
                currentState, entityId, destinationZone,
                perCardOptions.copy(
                    lookBackGrants = perCardOptions.lookBackGrants ?: lookBack[entityId] ?: LookBackGrants(),
                    simultaneousEntryGroup = perCardOptions.simultaneousEntryGroup ?: entryGroup,
                    entryCounterReplacementState = perCardOptions.entryCounterReplacementState ?: originalBoard
                )
            )
            currentState = result.state
            allEvents.addAll(result.events)
            transitions.addAll(result.transitions)
        }

        // Final shuffle if needed
        if (destinationZone == Zone.LIBRARY && options.libraryPlacement is LibraryPlacement.Shuffled) {
            // Find the owner from the first entity (all should have same owner for batch)
            val ownerId = entityIds.firstOrNull()?.let {
                state.getEntity(it)?.get<CardComponent>()?.ownerId
            }
            if (ownerId != null) {
                currentState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                    .clearLibraryReveals(currentState, ownerId)
                val libraryZone = ZoneKey(ownerId, Zone.LIBRARY)
                val (library, shuffledState) = currentState.nextRandom { shuffle(currentState.getZone(libraryZone)) }
                currentState = shuffledState.reorderZone(libraryZone, library)
                allEvents.add(com.wingedsheep.engine.core.LibraryShuffledEvent(ownerId, causeControllerId = options.shuffleControllerId))
            }
        }

        return ZoneTransitionResult(state = currentState, events = allEvents, transitions = transitions)
    }

    /**
     * Move a card from a player's hand to their graveyard as a discard.
     *
     * Emits the standard `CardsDiscardedEvent` plus the `ZoneChangeEvent` produced by
     * `moveToZone`, so dies/discard triggers and animations both see the canonical pair.
     */
    fun discardCard(
        state: GameState,
        playerId: EntityId,
        cardId: EntityId,
        causedByControllerId: EntityId? = null
    ): ZoneTransitionResult =
        discardCards(state, playerId, listOf(cardId), causedByControllerId)

    /**
     * Move multiple cards from a player's hand to their graveyard as a single discard.
     *
     * Emits one combined `CardsDiscardedEvent` (so the client renders "You discarded X, Y"
     * as a single log entry) plus one `ZoneChangeEvent` per card from `moveToZone`.
     *
     * The discard event fires whichever zone the cards actually end up in: a card whose own
     * replacement diverts it (Wilt-Leaf Liege onto the battlefield, madness into exile) has still
     * been discarded, and discard triggers still see it.
     *
     * **This is the only discard path.** Routing every site here — costs, cycling, cleanup,
     * effects — is what makes a card-intrinsic discard replacement (CR 702.35a madness, CR 614.12
     * Wilt-Leaf Liege) hold everywhere rather than only where someone remembered to check. Sites
     * that hand-rolled `removeFromZone(hand) + addToZone(graveyard)` silently bypassed both.
     *
     * @param causedByControllerId Controller of the spell or ability causing the discard, via
     *   [markDiscardCause]. Null for the cleanup-step hand-size discard and for cost payments.
     * @param asCyclingCost The cards are being cycled — discarded to pay a cycling cost
     *   (CR 702.29c). Marks the emitted [CardsDiscardedEvent] (the client suppresses the duplicate
     *   log line; `DiscardEvent(cause = NotCycled)` skips it) and stamps
     *   [GameState.pendingCyclingDiscardIds] so a `ZoneChangeCause.NotCycled` replacement lets the
     *   cycled card through.
     */
    fun discardCards(
        state: GameState,
        playerId: EntityId,
        cardIds: List<EntityId>,
        causedByControllerId: EntityId? = null,
        asCyclingCost: Boolean = false
    ): ZoneTransitionResult {
        if (cardIds.isEmpty()) return ZoneTransitionResult(state, emptyList())
        // An opponent's spell or ability can't make a protected player discard (Tamiyo, Collector
        // of Tales) — the discard simply doesn't happen.
        if (com.wingedsheep.engine.mechanics.CompelledActionImmunity.appliesTo(
                state, playerId, causedByControllerId, com.wingedsheep.sdk.scripting.CompelledAction.DISCARD, predicateEvaluator
            )
        ) return ZoneTransitionResult(state, emptyList())
        val cardNames = cardIds.map { state.getEntity(it)?.get<CardComponent>()?.name ?: "Card" }
        var newState = markDiscardCause(state, cardIds, causedByControllerId)
        if (asCyclingCost) {
            newState = newState.copy(pendingCyclingDiscardIds = newState.pendingCyclingDiscardIds + cardIds)
        }
        val moveEvents = mutableListOf<EngineGameEvent>()
        val transitions = mutableListOf<ZoneTransitionOutcome>()
        for (cardId in cardIds) {
            val result = moveToZone(
                state = newState,
                entityId = cardId,
                destinationZone = Zone.GRAVEYARD,
                fromZoneKey = ZoneKey(playerId, Zone.HAND)
            )
            newState = result.state
            moveEvents.addAll(result.events)
            transitions.addAll(result.transitions)
        }
        val priorDiscards = discardsThisTurn(newState, playerId)
        newState = trackDiscard(newState, playerId, cardIds)
        val discardEvent = CardsDiscardedEvent(
            playerId, cardIds, cardNames, asCyclingCost = asCyclingCost, priorDiscardsThisTurn = priorDiscards,
            causeControllerId = causedByControllerId
        )
        return ZoneTransitionResult(newState, listOf(discardEvent) + moveEvents, transitions = transitions)
    }

    // ── Private helpers ──

    /**
     * Apply battlefield entry components to an entity.
     */
    private fun applyBattlefieldEntry(
        state: GameState,
        entityId: EntityId,
        cardComponent: CardComponent,
        controllerId: EntityId,
        options: ZoneEntryOptions,
        fromZone: Zone? = null
    ): GameState {
        val withEntity = state.updateEntity(entityId) { c ->
            var updated = c.with(ControllerComponent(controllerId))

            // Clear stale LinkedExileComponent from previous battlefield visit (Rule 400.7:
            // a permanent that re-enters the battlefield is a new object with no memory of
            // its previous existence, so it should not retain links to previously exiled cards)
            updated = updated.without<LinkedExileComponent>()
            // A Room card keeps its door state for leaves-the-battlefield lookups; the new object
            // has both doors locked (CR 709.5d).
            updated = updated.without<com.wingedsheep.engine.state.components.identity.RoomComponent>()
            updated = updated.without<com.wingedsheep.engine.state.components.battlefield.NotedExileComponent>()

            // Same for CraftedFromExiledComponent (CR 702.167c materials link): the
            // re-entering object is a new object, so it has no recorded materials. The
            // craft-return executor explicitly re-attaches the component immediately after
            // this entry path runs.
            updated = updated.without<CraftedFromExiledComponent>()

            // The crew/saddle record rides off the battlefield as last-known information (an
            // attack trigger can resolve after its Vehicle left); the object entering now is a
            // new one that nothing has crewed yet.
            updated = updated.without<CrewSaddleContributorsComponent>()

            // A permanent entering any way other than resolving as a spell (blink, reanimation,
            // "put onto the battlefield") wasn't cast, so no mana was spent to cast it. The cast
            // record deliberately survives leaving the battlefield (mana-spent triggers may still
            // be on the stack), so drop it on this entry instead; spell resolution stamps a fresh
            // one through PermanentEntry, which doesn't come through here.
            updated = updated.without<com.wingedsheep.engine.state.components.battlefield.CastRecordComponent>()

            // Track that this permanent entered the battlefield this turn
            updated = updated.with(EnteredThisTurnComponent)

            // Track where it entered from (a reanimation, a blink, a library search) for the
            // "if it entered from <zone>" conditions. A resolving spell doesn't come through here;
            // PermanentEntry stamps its cast-origin marker instead.
            if (fromZone != null && fromZone != Zone.STACK && fromZone != Zone.BATTLEFIELD) {
                updated = updated.with(
                    com.wingedsheep.engine.state.components.battlefield.EnteredFromZoneComponent(fromZone)
                )
            }

            // All permanents enter summoning sick (CR 302.6 / 508.1a — the control-continuity
            // check is about the permanent, not whether it was a creature the whole turn).
            // Downstream checks gate on isCreature/{T}-cost so this is a no-op for lands and
            // non-creature artifacts until they become creatures (Crew, animate-land, etc.).
            updated = updated.with(SummoningSicknessComponent)

            // Tapped entry
            if (options.tapped || options.tappedAndAttacking) {
                updated = updated.with(TappedComponent)
            }

            // Tapped and attacking — only for an attacking player: one put onto the battlefield
            // attacking under the control of a player who isn't attacking (an entry redirected by
            // Gather Specimens) enters tapped but is never attacking (CR 506.3b).
            if (options.tappedAndAttacking &&
                com.wingedsheep.engine.mechanics.combat.CombatDefenders.isAttackingPlayer(state, controllerId)
            ) {
                // CR 508.4: it attacks a defending player. Prefer one already defending in this
                // combat, else the first opponent still in the game — never a teammate (Two-Headed
                // Giant) or a player who has left.
                val opponents = state.getOpponents(controllerId)
                val defenders = com.wingedsheep.engine.mechanics.combat.CombatDefenders.defendingPlayers(state)
                val defenderId = opponents.firstOrNull { it in defenders } ?: opponents.firstOrNull()
                if (defenderId != null) {
                    updated = updated.with(AttackingComponent(defenderId, defendingPlayerId = defenderId))
                }
            }

            // Face-down entry (morph / manifest / disguise / cloak)
            if (options.faceDown) {
                updated = updated.with(FaceDownComponent)
                if (options.morphData != null) {
                    updated = updated.with(options.morphData)
                }
                if (options.faceDownMode != null) {
                    updated = updated.with(FaceDownModeComponent(options.faceDownMode, options.entersWith))
                }
            }

            // Register static abilities (continuous effects) and runtime replacement effects.
            // Without this, a permanent placed on the battlefield via moveToZone — leyline
            // starts, reanimation, returns from exile — would carry its CardComponent but
            // never surface its static / replacement payload to the projector or the
            // replacement-application paths. Face-down entries are excluded because face-down
            // permanents have no abilities (CR 708.2). The cast pipeline owns its own call,
            // so this does not double-run for cast spells.
            if (!options.faceDown) {
                updated = staticAbilityHandler.addContinuousEffectComponent(updated)
                updated = staticAbilityHandler.addReplacementEffectComponent(updated)
            }

            updated
        }

        // Rule 712 face tracking for every *non-cast* battlefield entry (reanimation, a fetch that
        // puts the card onto the battlefield, a return from exile). The cast pipeline stamps its own
        // DoubleFacedComponent as the permanent spell resolves; nothing stamped it here, so a
        // double-faced card that arrived by any other route could not be turned over at all. Face-down
        // entries are excluded: a face-down permanent has no characteristics to flip between (CR 708.2).
        // (Playing a land bypasses this whole method, so PlayLandHandler makes the same call itself.)
        val hasEntryCopy = options.entryCopy?.copiedCard != null
        val withDfcEntry = if (!options.faceDown && !hasEntryCopy) {
            stampDoubleFacedFrontFace(withEntity, cardRegistry, entityId)
        } else {
            withEntity
        }

        val withDayboundEntry = if (!options.faceDown && (!hasEntryCopy || cardComponent.isDoubleFaced)) {
            DayNightService.applyDayboundEntry(withDfcEntry, cardRegistry, entityId)
        } else {
            withDfcEntry
        }

        // "Lands you control enter untapped" (The Wandering Minstrel): an EntersUntapped effect on
        // another battlefield permanent overrides a tapped entry from an effect that put this
        // permanent onto the battlefield tapped (ramp/fetch). Checked after the entity is fully
        // placed so its controller/type are visible to the filter. (tappedAndAttacking — combat
        // tokens — is intentionally not overridden; its filter never matches a land anyway.)
        val entersUntapped = EnterUntappedReplacements.entersUntapped(
            withDayboundEntry,
            entityId,
            controllerId,
            predicateEvaluator = predicateEvaluator,
            entryGroup = options.simultaneousEntryGroup
        )
        // The entering card's OWN printed "this permanent enters tapped" clause. The cast path
        // (StackResolver) and the land-play path (PlayLandHandler) read it themselves because
        // neither routes through this method; every *other* card-based entry — reanimation, a
        // return from exile, a search-library move — arrives here, and until this call each of
        // them entered untapped no matter what the card said.
        val selfEntersTapped = !options.faceDown &&
            selfEntersTapped(withDayboundEntry, entityId, controllerId, options.paidToEnter)
        val withTapResolved = when {
            // "Instead it enters tapped and attacking" (PermanentsEnterTapped.attackDefender —
            // Kira Nerys, Firebrand): a tapped-and-attacking entry, so — like options.tappedAndAttacking
            // — an "enters untapped" replacement doesn't undo the tap. A face-down entrant is a 2/2
            // creature and is read as one by the filter.
            !options.tappedAndAttacking &&
                EnterTappedReplacements.entersAttacking(withDayboundEntry, entityId, predicateEvaluator = predicateEvaluator,
                    entryGroup = options.simultaneousEntryGroup) ->
                EnterTappedReplacements.enterTappedAndAttacking(withDayboundEntry, entityId, controllerId)
            // A tapped entry — asked for by the effect (ramp/fetch) or printed on the card itself
            // — overridden by "enters untapped" (The Wandering Minstrel). Two applicable entry
            // replacements leave the order to the permanent's controller (CR 616.1e); the engine
            // always resolves this pair to untapped, matching the cast path and the token path
            // (EnterTappedReplacements.applyCreatedTokenEntryTap).
            (options.tapped || selfEntersTapped) && !options.tappedAndAttacking && entersUntapped ->
                withDayboundEntry.updateEntity(entityId) { it.without<TappedComponent>() }
            // An untapped entry forced tapped by the card's own clause, or by a global
            // "[filter] enter tapped" (Zhao, the Moon Slayer's "Nonbasic lands enter tapped").
            // Gated on !entersUntapped so an "enters untapped" replacement still wins (CR 614).
            !options.tapped && !entersUntapped &&
                (
                    selfEntersTapped ||
                        EnterTappedReplacements.entersTapped(withDayboundEntry, entityId, controllerId, predicateEvaluator = predicateEvaluator,
                            entryGroup = options.simultaneousEntryGroup)
                    ) ->
                withDayboundEntry.updateEntity(entityId) { it.with(TappedComponent) }
            else -> withDayboundEntry
        }

        // Track "a permanent entered the battlefield face down under your control this turn"
        // (Oblivious Bookworm). Per-player count, cleared at the turn boundary by
        // CleanupPhaseManager.
        if (!options.faceDown) return withTapResolved
        return withTapResolved.updateEntity(controllerId) { playerContainer ->
            val existing = playerContainer.get<PermanentEnteredFaceDownThisTurnComponent>()
                ?: PermanentEnteredFaceDownThisTurnComponent()
            playerContainer.with(PermanentEnteredFaceDownThisTurnComponent(existing.count + 1))
        }
    }

    /**
     * Whether the entering permanent's **own** printed "[this permanent] enters tapped" clause
     * applies to this entry — a continuous replacement effect the object carries about itself
     * (CR 614.1d), applied as it enters (CR 614.12: "Such effects may come from the permanent
     * itself if they affect only that permanent").
     *
     * Three printed shapes, and only two of them can be decided from a pure state transition:
     *  - **plain** ("This land enters tapped.") — always applies;
     *  - **`unlessCondition`** ("… unless you control two or more other lands.") — applies when the
     *    condition evaluates **false**, the same polarity the cast path uses in `StackResolver`;
     *  - **`payLifeCost`** (shock lands: "… you may pay 2 life. If you don't, it enters tapped.")
     *    — a *player decision*, and [moveToZone] has nowhere to pause. The effect executors ask it
     *    before the move ([EffectEntryPayments]) and pass the answer as
     *    [ZoneEntryOptions.paidToEnter] ([paidLife]); an entry that was never asked (a duration
     *    return) resolves fail-closed to **tapped**, the outcome of declining.
     *
     * The card definition is re-read from [state] rather than taken from the caller's snapshot so
     * a double-faced card that reverted to its front face on the way in is asked about the face
     * that is actually entering. Face-down entries never reach here — a face-down permanent has
     * no abilities (CR 708.2).
     */
    private fun selfEntersTapped(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        paidLife: Boolean,
    ): Boolean {
        val cardDefinitionId = state.getEntity(entityId)?.get<CardComponent>()?.cardDefinitionId
            ?: return false
        val cardDef = cardRegistry.getCard(cardDefinitionId) ?: return false
        val entersTapped = cardDef.entryReplacements(state, entityId)
            .filterIsInstance<EntersTapped>()
            .firstOrNull()
            ?: return false
        // A land entering under Blood Sun (or Blood Moon) has already lost "enters tapped" as it
        // would exist on the battlefield, so the replacement never applies (CR 614.12).
        if (EntryCharacteristics.wouldLoseAllAbilities(state, entityId, controllerId, cardRegistry, predicateEvaluator)) {
            return false
        }
        if (entersTapped.payLifeCost != null) return !paidLife
        val unlessCondition = entersTapped.unlessCondition ?: return true
        return !conditionEvaluator.evaluate(
            state,
            unlessCondition,
            EffectContext(sourceId = entityId, controllerId = controllerId)
        )
    }

    /**
     * Place a card in the library according to the LibraryPlacement strategy.
     */
    private fun placeInLibrary(
        state: GameState,
        entityId: EntityId,
        libraryZoneKey: ZoneKey,
        placement: LibraryPlacement
    ): GameState {
        val currentLibrary = state.getZone(libraryZoneKey)
        return when (placement) {
            LibraryPlacement.Top -> state.insertIntoZone(libraryZoneKey, entityId, 0)
            LibraryPlacement.Bottom -> state.addToZone(libraryZoneKey, entityId)
            LibraryPlacement.Shuffled -> {
                val inserted = state.addToZone(libraryZoneKey, entityId)
                val (newLibrary, shuffledState) = inserted.nextRandom { shuffle(inserted.getZone(libraryZoneKey)) }
                shuffledState.reorderZone(libraryZoneKey, newLibrary)
            }
            is LibraryPlacement.NthFromTop ->
                state.insertIntoZone(libraryZoneKey, entityId, placement.position.coerceAtMost(currentLibrary.size))
        }
    }

    // ── Cleanup helpers (moved from ZoneMovementUtils) ──

    /**
     * Apply Saga entry setup to an entity entering the battlefield (Rule 714.3a).
     */
    private fun applySagaEntryIfNeeded(
        state: GameState,
        entityId: EntityId
    ): Pair<GameState, List<EngineGameEvent>> {
        return ZoneMovementUtils.applySagaEntryIfNeeded(state, entityId, predicateEvaluator)
    }

    /**
     * Clean up combat references to a leaving entity on other creatures.
     */
    private fun cleanupCombatReferences(state: GameState, entityId: EntityId): GameState {
        return ZoneMovementUtils.cleanupCombatReferences(state, entityId)
    }

    /**
     * Remove floating effects targeting an entity leaving the battlefield (Rule 400.7).
     */
    private fun removeFloatingEffectsTargeting(state: GameState, entityId: EntityId): GameState {
        return ZoneMovementUtils.removeFloatingEffectsTargeting(state, entityId)
    }

    /**
     * Clean up the reverse attachment link on the permanent this entity was attached to.
     */
    private fun cleanupReverseAttachmentLink(state: GameState, entityId: EntityId): GameState {
        return ZoneMovementUtils.cleanupReverseAttachmentLink(state, entityId)
    }

    /**
     * Strip all battlefield-specific components from an entity leaving the battlefield.
     */
    private fun stripBattlefieldComponents(container: ComponentContainer): ComponentContainer {
        return ZoneMovementUtils.stripBattlefieldComponents(container)
    }

    /**
     * Build a TypeLine that reflects the projected types/subtypes for a permanent
     * leaving the battlefield. This lets leaves-battlefield triggers match on types
     * granted by continuous effects (e.g., "whenever a Food is put into a graveyard"
     * firing for creatures Ygra turned into Food artifacts).
     *
     * Falls back to the base typeLine if projection has no entry for the entity.
     *
     * Delegates to the shared
     * [com.wingedsheep.engine.state.components.stack.projectedTypeLine] so the cost-time capture
     * (`ActivateAbilityHandler`'s `lastKnownSourceSnapshot`) freezes exactly the same type line
     * this path does — one implementation, not two that can drift.
     */
    private fun buildProjectedTypeLine(
        cardComponent: CardComponent,
        state: GameState,
        entityId: EntityId
    ): TypeLine = com.wingedsheep.engine.state.components.stack.projectedTypeLine(
        state, entityId, cardComponent.typeLine
    )

    /**
     * Find which zone an entity is currently in.
     */
    private fun findEntityZone(state: GameState, entityId: EntityId): ZoneKey? {
        for ((zoneKey, entities) in state.zones) {
            if (entityId in entities) {
                return zoneKey
            }
        }
        return state.logicalZone(entityId)?.takeIf { it.zoneType == Zone.STACK }
    }

    companion object {

        /**
         * Central "these cards are being discarded because of a spell or ability" hook, mirroring
         * [trackPermanentSacrifice]. Records the causing object's controller in
         * [GameState.pendingDiscardCauseControllers] so the imminent `moveToZone` can offer the cause to
         * zone-change replacements (Wilt-Leaf Liege) without every discard site threading an explicit
         * parameter through the move.
         *
         * Pass null — or skip the call — for discards with no spell/ability cause: the CR 514.1
         * hand-size discard, and discards made to pay a cost.
         */
        /**
         * `ZoneChangeCause.DiscardedByOpponentEffect`'s one test, shared by the replacement
         * (Wilt-Leaf Liege) and trigger (Psychic Purge) readers: a spell or ability caused the
         * discard and its controller is an opponent of the discarding player — never a teammate.
         */
        fun isDiscardCausedByOpponent(
            state: GameState,
            causeControllerId: EntityId?,
            discardingPlayerId: EntityId?
        ): Boolean = causeControllerId != null && discardingPlayerId != null &&
            state.isOpponentOf(causeControllerId, discardingPlayerId)

        /**
         * Whether a discard was caused the way a [ZoneChangeCause] qualifier asks — the one kernel
         * behind the zone-change replacement (`RedirectZoneChange.requiredCause`), the discard
         * trigger (`DiscardEvent.cause`) and the effect-discard destination replacement
         * (`OptionalEffectDiscardDestination.appliesTo.cause`). [causeControllerId] is the controller
         * of the spell or ability that caused the discard (null for costs and the cleanup discard).
         */
        fun discardCauseMatches(
            state: GameState,
            cause: com.wingedsheep.sdk.scripting.ZoneChangeCause,
            causeControllerId: EntityId?,
            discardingPlayerId: EntityId?,
            asCyclingCost: Boolean,
        ): Boolean = when (cause) {
            com.wingedsheep.sdk.scripting.ZoneChangeCause.Any -> true
            com.wingedsheep.sdk.scripting.ZoneChangeCause.DiscardedByOpponentEffect ->
                isDiscardCausedByOpponent(state, causeControllerId, discardingPlayerId)
            com.wingedsheep.sdk.scripting.ZoneChangeCause.NotCycled -> !asCyclingCost
        }

        fun markDiscardCause(
            state: GameState,
            cardIds: List<EntityId>,
            causedByControllerId: EntityId?
        ): GameState {
            if (causedByControllerId == null || cardIds.isEmpty()) return state
            return state.copy(
                pendingDiscardCauseControllers = state.pendingDiscardCauseControllers +
                    cardIds.associateWith { causedByControllerId }
            )
        }

        /**
         * Central per-turn discard bookkeeping, mirroring [trackPermanentSacrifice]. Call this at every
         * discard site (alongside emitting [CardsDiscardedEvent]). Records the discarded cards' entity
         * ids on the discarding player's [CardsDiscardedThisTurnComponent], regardless of the card's
         * final zone (a discard diverted by a replacement still counts). Entity ids are stable across
         * the hand→graveyard move, so the recorded id matches the object now in the graveyard, which is
         * what the Mayhem gate ([com.wingedsheep.engine.mechanics.Mayhem]) reads.
         *
         * `cardIds.size` backs `TurnTracker.CARDS_DISCARDED`; membership backs `YouDiscardedThisCardThisTurn`.
         * Cleared per-player at the start of each turn by `TurnManager`.
         */
        /**
         * [recordGraveyardArrival] for a spell the stack itself just put into its owner's graveyard
         * (resolved, countered or fizzled). A copy of a spell isn't a card (CR 707.10) and is skipped;
         * the state-based sweep removes it. Call it after the cast-mode `end` hooks (bestow,
         * prototype, split), so the card is recorded with its own characteristics.
         */
        fun recordSpellGraveyardArrival(state: GameState, spellId: EntityId, ownerId: EntityId): GameState {
            val container = state.getEntity(spellId) ?: return state
            val copy = container.get<com.wingedsheep.engine.state.components.identity.CopyOfComponent>()
            if (copy != null && copy.originalCardComponent == null) return state
            val card = container.get<CardComponent>() ?: return state
            return recordGraveyardArrival(state, spellId, ownerId, Zone.STACK, card, isToken = false)
        }

        /**
         * Record a card's arrival in its owner's graveyard in the turn-history trackers. Called by
         * [moveToZone] and by the stack's resolve / counter / fizzle moves, which place the card
         * themselves — every "put into a graveyard … this turn" read sees both paths. Tokens are
         * excluded from the card counts (a token isn't a card, CR 111.6); a graveyard → graveyard
         * move isn't an arrival.
         *
         *  - the per-card [PutIntoGraveyardThisTurnComponent] stamp, recording whether the arrival
         *    came from the battlefield (Abyssal Harvester; Samwise / Lobelia, battlefield only).
         *    Overwrites any previous stamp so the most recent origin wins. Its `duringCombat` flag
         *    marks an arrival in the combat phase in progress (Storrev, Devkarin Lich).
         *  - descend (CR 700.11): permanent cards, [PlayerDescendedThisTurnComponent].
         *  - creature cards, [CreatureCardsPutIntoGraveyardThisTurnComponent] (Macabre Reconstruction).
         *  - every card, by id, [CardsPutIntoGraveyardThisTurnComponent] (Crawling Sensation's
         *    first-time gate; its size is "cards put into their graveyard from anywhere", Fraying Sanity).
         *  - the count per origin zone, [CardsPutIntoGraveyardByOriginThisTurnComponent] (Cruel
         *    Calculations reads library, Welcome the Dead hand + library).
         *
         * All keyed on the owner — "your graveyard" is the owner's — and turn history: the card need
         * not still be there.
         */
        fun recordGraveyardArrival(
            state: GameState,
            entityId: EntityId,
            ownerId: EntityId,
            fromZone: Zone,
            arrivingCard: CardComponent,
            isToken: Boolean
        ): GameState {
            if (fromZone == Zone.GRAVEYARD) return state
            var newState = state.updateEntity(entityId) { c ->
                c.with(
                    PutIntoGraveyardThisTurnComponent(
                        fromBattlefield = fromZone == Zone.BATTLEFIELD,
                        fromLibrary = fromZone == Zone.LIBRARY,
                        duringCombat = state.phase == Phase.COMBAT
                    )
                )
            }
            if (isToken) return newState
            fun bump(update: (ComponentContainer) -> ComponentContainer) {
                newState = newState.updateEntity(ownerId, update)
            }
            if (arrivingCard.typeLine.isPermanent) bump { p ->
                p.with(PlayerDescendedThisTurnComponent((p.get<PlayerDescendedThisTurnComponent>()?.count ?: 0) + 1))
            }
            if (arrivingCard.typeLine.isCreature) bump { p ->
                p.with(
                    CreatureCardsPutIntoGraveyardThisTurnComponent(
                        (p.get<CreatureCardsPutIntoGraveyardThisTurnComponent>()?.count ?: 0) + 1
                    )
                )
            }
            bump { p ->
                p.with(
                    CardsPutIntoGraveyardThisTurnComponent(
                        (p.get<CardsPutIntoGraveyardThisTurnComponent>()?.cardIds ?: emptyList()) + entityId
                    )
                )
            }
            bump { p ->
                p.with(
                    (p.get<CardsPutIntoGraveyardByOriginThisTurnComponent>()
                        ?: CardsPutIntoGraveyardByOriginThisTurnComponent()).plus(fromZone)
                )
            }
            return newState
        }

        /**
         * Per-mill bookkeeping, mirroring [trackDiscard]. Call at every mill site (the pipeline's
         * mill move, a mill cost, a damage-to-mill replacement) with the zone changes that move
         * produced and the cards it was told to mill. The cards that actually left a library are
         * the milled ones (CR 701.17c: a replacement may have sent one elsewhere): those that
         * reached a graveyard get their [PutIntoGraveyardThisTurnComponent] flagged `milled`
         * (`StatePredicate.MilledThisTurn`), and all of them make up the returned
         * [CardsMilledEvent] — null when nothing was milled (an empty library, CR 701.17b).
         */
        fun trackMill(
            state: GameState,
            moveEvents: List<EngineGameEvent>,
            milledCandidates: Collection<EntityId>
        ): Pair<GameState, CardsMilledEvent?> {
            val candidates = milledCandidates.toSet()
            val moved = moveEvents.filterIsInstance<ZoneChangeEvent>()
                .filter { it.fromZone == Zone.LIBRARY && it.entityId in candidates }
                .distinctBy { it.entityId }
            if (moved.isEmpty()) return state to null
            var newState = state
            for (event in moved) {
                if (event.toZone != Zone.GRAVEYARD) continue
                newState = newState.updateEntity(event.entityId) { c ->
                    val stamp = c.get<PutIntoGraveyardThisTurnComponent>() ?: return@updateEntity c
                    c.with(stamp.copy(milled = true))
                }
            }
            return newState to CardsMilledEvent(
                cardIds = moved.map { it.entityId },
                ownerIds = moved.map { it.ownerId },
                cardNames = moved.map { it.entityName }
            )
        }

        fun trackDiscard(
            state: GameState,
            playerId: EntityId,
            cardIds: List<EntityId>,
            undefinedCharacteristics: Set<EntityId> = emptySet()
        ): GameState {
            if (cardIds.isEmpty()) return state
            return state.updateEntity(playerId) { container ->
                val prior = container.get<CardsDiscardedThisTurnComponent>() ?: CardsDiscardedThisTurnComponent()
                container.with(
                    prior.copy(
                        cardIds = prior.cardIds + cardIds,
                        count = prior.count + cardIds.size,
                        history = prior.history + cardIds,
                        undefinedCharacteristics = prior.undefinedCharacteristics + undefinedCharacteristics
                    )
                )
            }
        }

        /** The length of [playerId]'s discard history this turn — the `priorDiscardsThisTurn` stamp. */
        fun discardsThisTurn(state: GameState, playerId: EntityId): Int =
            state.getEntity(playerId)?.get<CardsDiscardedThisTurnComponent>()?.history?.size ?: 0

        /**
         * Remove [cardId] from the discarded-this-turn *gate* list (not the monotonic count) on any
         * player who still has it recorded. Called when the card changes zones or is cast (CR 400.7 —
         * the new object was not discarded), so a Mayhem spell can't be recast each time it resolves
         * back and Shadow of the Grave doesn't find it. A no-op if no player has the id recorded.
         */
        fun untrackDiscardedCard(state: GameState, cardId: EntityId): GameState {
            var newState = state
            for (playerId in state.turnOrder) {
                val comp = newState.getEntity(playerId)?.get<CardsDiscardedThisTurnComponent>() ?: continue
                if (cardId !in comp.cardIds) continue
                newState = newState.updateEntity(playerId) { container ->
                    container.with(comp.copy(cardIds = comp.cardIds - cardId))
                }
            }
            return newState
        }

        /**
         * Central per-turn sacrifice bookkeeping. Call this at every sacrifice site (alongside
         * emitting [PermanentsSacrificedEvent], before moving the permanents to the graveyard).
         *
         *  - Increments the turn-scoped [GameState.permanentsSacrificedThisTurn] counter by the
         *    number of permanents sacrificed (feeds [CostReductionSource.PermanentsSacrificedThisTurn]
         *    on The Balrog, Durin's Bane). Not controller-scoped: it counts every sacrifice this turn.
         *  - Appends each permanent, frozen as it stands now, to the controller's
         *    [PermanentsSacrificedThisTurnComponent] — the record behind the filtered
         *    `DynamicAmount.PermanentsSacrificedThisTurn` (Sawblade Skinripper's "one or more
         *    permanents", Suspicious Detonation's "an artifact", Briarbridge Patrol's "three or more
         *    Clues"). The snapshot reads the *projected* characteristics, so a permanent that was a
         *    Food or an artifact only through a continuous effect still counts as one.
         */
        fun trackPermanentSacrifice(state: GameState, permanentIds: List<EntityId>, controllerId: EntityId): GameState {
            if (permanentIds.isEmpty()) return state
            // Frozen before the zone change: a token that ceases to exist, an animated land's
            // Creature type and a granted subtype are all read as they were.
            val snapshots = com.wingedsheep.engine.state.components.stack.captureEntitySnapshots(permanentIds, state.projectedState, state)
                .map { it.copy(wasToken = state.getEntity(it.entityId)?.has<TokenComponent>() == true) }
            return state.copy(
                permanentsSacrificedThisTurn = state.permanentsSacrificedThisTurn + permanentIds.size,
                // Mark these as being sacrificed so the imminent moveToZone stamps wasSacrificed
                // on each ZoneChangeEvent (CR 701.21 — read by Urza's Miter et al.).
                pendingSacrificeIds = state.pendingSacrificeIds + permanentIds,
            ).updateEntity(controllerId) { container ->
                val prior = container.get<PermanentsSacrificedThisTurnComponent>() ?: PermanentsSacrificedThisTurnComponent()
                container.with(prior.copy(sacrificed = prior.sacrificed + snapshots))
            }
        }
    }
}

/**
 * A departed permanent's last-known characteristics, trimmed to what a filter reads — the
 * copy/trigger payload the departure snapshot carries is dropped — for the per-turn records that
 * filtered "this turn" conditions match (`CreatureDeathsThisTurnComponent`,
 * `PermanentsDestroyedThisTurnComponent`). A face-down permanent has no name (CR 708.2a).
 */
private fun filterSnapshotOf(
    lki: com.wingedsheep.engine.state.components.stack.EntitySnapshot
): com.wingedsheep.engine.state.components.stack.EntitySnapshot =
    com.wingedsheep.engine.state.components.stack.EntitySnapshot(
        entityId = lki.entityId,
        power = lki.power,
        toughness = lki.toughness,
        subtypes = lki.subtypes,
        controllerId = lki.controllerId,
        ownerId = lki.ownerId,
        counters = lki.counters,
        keywords = lki.keywords,
        colors = lki.colors,
        typeLine = lki.typeLine,
        cardDefinitionId = lki.cardDefinitionId,
        name = lki.name.takeUnless { lki.wasFaceDown },
        wasModified = lki.wasModified,
        wasToken = lki.wasToken,
        wasFaceDown = lki.wasFaceDown,
    )
