package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachmentMover
import com.wingedsheep.engine.handlers.effects.library.LibrarySearchCasts
import com.wingedsheep.engine.handlers.effects.library.CascadeExecutor
import com.wingedsheep.engine.handlers.effects.library.ChooseOnePerCategoryExecutor
import com.wingedsheep.engine.handlers.effects.library.ChoosePileRouting
import com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
import com.wingedsheep.engine.handlers.effects.library.CastAnyNumberFromCollectionWithoutPayingCostExecutor
import com.wingedsheep.engine.handlers.effects.library.CastFromCollectionWithoutPayingCostExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CastAnyNumberFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.PlayFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

class LibraryAndZoneContinuationResumer(
    private val services: com.wingedsheep.engine.core.EngineServices,
    private val targetFinder: TargetFinder
) : ContinuationResumerModule, AutoResumerModule {

    private val castSpellHandler: CastSpellHandler get() = services.castSpellHandler
    private val effectRunner: com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter
        get() = services.effectExecutorRegistry.programs

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(GraveyardOrderContinuation::class, ::resumeGraveyardOrder),
        resumer(PlanarBottomOrderContinuation::class, ::resumePlanarBottomOrder),
        resumer(ReturnFromGraveyardContinuation::class, ::resumeReturnFromGraveyard),
        resumer(MoveCollectionOrderContinuation::class, ::resumeMoveCollectionOrder),
        resumer(PutOnBottomOfLibraryContinuation::class, ::resumePutOnBottomOfLibrary),
        resumer(PutFromHandContinuation::class, ::resumePutFromHand),
        resumer(SelectFromCollectionContinuation::class, ::resumeSelectFromCollection),
        resumer(ChooseOnePerCategoryContinuation::class, ::resumeChooseOnePerCategory),
        resumer(ChoosePileContinuation::class, ::resumeChoosePile),
        resumer(SelectTargetPipelineContinuation::class, ::resumeSelectTargetPipeline),
        resumer(MoveCollectionAuraTargetContinuation::class, ::resumeMoveCollectionAuraTarget),
        resumer(PutOntoBattlefieldAttachedToChosenContinuation::class, ::resumePutOntoBattlefieldAttachedToChosen),
        resumer(AttachToChosenHostContinuation::class, ::resumeAttachToChosenHost),
        resumer(PutOnTopOrBottomContinuation::class, ::resumePutOnTopOrBottom),
        resumer(CounterToLibraryPositionContinuation::class, ::resumeCounterToLibraryPosition),
        resumer(CascadeMayCastContinuation::class, ::resumeCascadeMayCast),
        resumer(CascadePutOntoBattlefieldContinuation::class, ::resumeCascadePutOntoBattlefield),
        resumer(DiscoverMayCastContinuation::class, ::resumeDiscoverMayCast),
        resumer(CastFromCollectionTargetsContinuation::class, ::resumeCastFromCollectionTargets),
        resumer(com.wingedsheep.engine.core.CastFromCollectionAnnounceXContinuation::class, ::resumeCastFromCollectionAnnounceX),
        resumer(CastFromCollectionHalfContinuation::class, ::resumeCastFromCollectionHalf),
        resumer(CastWhileSearchingContinuation::class, ::resumeCastWhileSearching),
        resumer(CastAnyNumberFromCollectionContinuation::class, ::resumeCastAnyNumberFromCollection)
    )

    override fun autoResumers(): List<AutoResumer<*>> = listOf(
        autoResumer(FinishFreeCastContinuation::class) { state, frame, events, checkForMore ->
            val cast = frame.cast
            if (cast.cardId in state.stack) checkForMore(publishCast(state, cast), events)
            else failCastFromCollection(state, cast) { next, more -> checkForMore(next, events + more) }
        }
    )

    /** Hand the card just cast to the frame beneath, so an "if you do" (Kaervek) sees it was. */
    private fun publishCast(state: GameState, cast: CastFromCollectionTargetsContinuation): GameState =
        exposeCollectionsToNextFrame(state, cast.storeCastTo?.let { mapOf(it to listOf(cast.cardId)) }.orEmpty())

    fun resumePlanarBottomOrder(state: GameState, continuation: PlanarBottomOrderContinuation,
        response: DecisionResponse, checkForMore: CheckForMore): ExecutionResult {
        if (response !is OrderedResponse || response.orderedObjects.size != continuation.cards.size ||
            response.orderedObjects.toSet() != continuation.cards.keys)
            return ExecutionResult.error(state, "Order each planar card exactly once")
        val names = response.orderedObjects.map(continuation.cards::getValue)
        return checkForMore(
            com.wingedsheep.engine.mechanics.variants.VariantDeckService.orderBottom(state, names), emptyList()
        )
    }

    fun resumeGraveyardOrder(state: GameState, continuation: GraveyardOrderContinuation,
        response: DecisionResponse, checkForMore: CheckForMore): ExecutionResult {
        if (response !is OrderedResponse || response.orderedObjects.size != continuation.cards.size ||
            response.orderedObjects.toSet() != continuation.cards.toSet())
            return ExecutionResult.error(state, "Order each graveyard card exactly once")
        var reordered = com.wingedsheep.engine.mechanics.GraveyardOrdering.reorder(
            state, continuation.ownerId, continuation.cards, response.orderedObjects)
        if (continuation.remaining.isNotEmpty()) return com.wingedsheep.engine.mechanics.GraveyardOrdering.ask(
            reordered, continuation.remaining, continuation.events + GraveyardOrderedEvent(continuation.ownerId, response.orderedObjects), continuation.collections, continuation.numbers, continuation.chosenValues, continuation.subtypeGroups, continuation.sacrificed, continuation.sourceId, continuation.departed)
        reordered = exposeCollectionsToNextFrame(reordered, continuation.collections, continuation.numbers,
            continuation.chosenValues, continuation.subtypeGroups, continuation.sacrificed, continuation.departed)
        return checkForMore(reordered, continuation.events + GraveyardOrderedEvent(continuation.ownerId, response.orderedObjects))
    }

    fun resumeReturnFromGraveyard(
        state: GameState,
        continuation: ReturnFromGraveyardContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for graveyard search")
        }

        val playerId = continuation.playerId
        val selectedCards = response.selectedCards

        // Empty selection — no card returned
        if (selectedCards.isEmpty()) {
            return checkForMore(state, emptyList())
        }

        val cardId = selectedCards.first()
        val graveyardZone = ZoneKey(playerId, Zone.GRAVEYARD)

        // Validate card is still in graveyard
        if (cardId !in state.getZone(graveyardZone)) {
            return checkForMore(state, emptyList())
        }

        val destZone = when (continuation.destination) {
            SearchDestination.HAND -> Zone.HAND
            SearchDestination.BATTLEFIELD -> Zone.BATTLEFIELD
            else -> return ExecutionResult.error(state, "Unsupported destination: ${continuation.destination}")
        }

        // Delegate zone movement to ZoneTransitionService for full cleanup + entry setup
        val transitionResult = services.zones.moveToZone(
            state, cardId, destZone,
            com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(controllerId = playerId),
            ZoneKey(playerId, Zone.GRAVEYARD)
        )

        return checkForMore(transitionResult.state, transitionResult.events)
    }

    /**
     * Resume after player ordered cards for a MoveCollection with ControllerChooses order.
     *
     * The response contains the card IDs in the new order (first = new top of library).
     * We remove the cards from their current zones and place them on top in the chosen order.
     */
    fun resumeMoveCollectionOrder(
        state: GameState,
        continuation: MoveCollectionOrderContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OrderedResponse) {
            return ExecutionResult.error(state, "Expected ordered response for MoveCollection order")
        }

        val orderedCards = response.orderedObjects
        val destPlayerId = continuation.destinationPlayerId
        val libraryZone = ZoneKey(destPlayerId, Zone.LIBRARY)

        var newState = state
        val events = mutableListOf<GameEvent>()
        // Where each card came from, read before it is moved: it decides who keeps knowing it.
        val origins = orderedCards.associateWith { state.logicalZone(it)?.zoneType }

        // Source storage can be any owner's zone or the stack. A stolen permanent's
        // battlefield bucket is not necessarily its owner's bucket.
        for (cardId in orderedCards) {
            val currentZone = newState.zones.entries.firstOrNull { cardId in it.value }?.key
            if (currentZone != null) newState = newState.removeFromZone(currentZone, cardId)
            if (cardId in newState.stack) newState = com.wingedsheep.engine.mechanics.CastCharacteristics.end(newState.removeFromStack(cardId), cardId)
        }

        // Positional entry distinguishes real arrivals from same-library ordering.
        val insertionIndex = if (continuation.placement == ZonePlacement.Bottom)
            newState.getZone(libraryZone).size else 0
        for ((offset, cardId) in orderedCards.withIndex()) {
            val oldObject = newState.objectRef(cardId)
            val origin = newState.logicalZone(cardId)
            newState = newState.insertIntoZone(libraryZone, cardId, insertionIndex + offset)
            if (origin != null && origin != libraryZone) {
                events.add(ZoneChangeEvent(
                    entityId = cardId,
                    entityName = newState.getEntity(cardId)?.get<CardComponent>()?.name ?: "Unknown",
                    fromZone = origin.zoneType,
                    toZone = Zone.LIBRARY,
                    ownerId = newState.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: destPlayerId,
                    oldObject = oldObject,
                    newObject = newState.objectRef(cardId)
                ))
            }
        }

        newState = newState.keepLibraryTopGrantsSince(state)

        // These cards bypass ZoneTransitionService, so this is where their library audience is
        // *replaced* — the same placementAudience answer every other library entry gets. Without
        // it a card known to the table in hand stays known on top of the library, and a hidden
        // card loses even its mover's knowledge. The chooser saw every card and placed it.
        for (cardId in orderedCards) {
            newState = LibraryRevealUtils.setPlacementKnowledge(
                newState, listOf(cardId),
                LibraryRevealUtils.placementAudience(
                    fromZone = origins[cardId],
                    publiclyRevealed = continuation.revealed,
                    moverId = continuation.playerId,
                    allPlayers = newState.turnOrder,
                    knownPosition = true,
                )
            )
        }

        events.add(
            LibraryReorderedEvent(
                playerId = continuation.playerId,
                cardCount = orderedCards.size,
                source = continuation.sourceName
            )
        )

        // A tracked move ("put them on the bottom; if you did, …") publishes what it moved, the
        // same as the move that never paused for the order.
        continuation.storeMovedAs?.let {
            newState = exposeCollectionsToNextFrame(newState, mapOf(it to orderedCards))
        }

        return checkForMore(newState, events)
    }

    /**
     * Resume after player ordered cards to put on the bottom of their library.
     *
     * Same as resumeReorderLibrary but places cards on the BOTTOM of the library
     * instead of the top. Used for effects like Erratic Explosion.
     */
    fun resumePutOnBottomOfLibrary(
        state: GameState,
        continuation: PutOnBottomOfLibraryContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OrderedResponse) {
            return ExecutionResult.error(state, "Expected ordered response for library bottom reorder")
        }

        val playerId = continuation.playerId
        val orderedCards = response.orderedObjects
        val libraryZone = ZoneKey(playerId, Zone.LIBRARY)

        // These are the same library objects, possibly detached by an older saved continuation.
        // Reinsert through the shared entry helper so the retained logical visit is preserved.
        var newState = state
        for (cardId in orderedCards) newState = newState.removeFromZone(libraryZone, cardId)
        for (cardId in orderedCards) newState = newState.addToZone(libraryZone, cardId)

        val events = listOf(
            LibraryReorderedEvent(
                playerId = playerId,
                cardCount = orderedCards.size,
                source = continuation.sourceName
            )
        )

        return checkForMore(newState, events)
    }

    fun resumePutFromHand(
        state: GameState,
        continuation: PutFromHandContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for put-from-hand")
        }

        // Player selected 0 cards — declined
        if (response.selectedCards.isEmpty()) {
            return checkForMore(state, emptyList())
        }

        val cardId = response.selectedCards.first()
        val playerId = continuation.playerId
        val handZone = ZoneKey(playerId, Zone.HAND)

        // Verify card is still in hand
        if (cardId !in state.getZone(handZone)) {
            return checkForMore(state, emptyList())
        }

        // Delegate zone movement to ZoneTransitionService for full entry setup (including Saga entry)
        val transitionResult = services.zones.moveToZone(
            state, cardId, Zone.BATTLEFIELD,
            com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(
                controllerId = playerId,
                tapped = continuation.entersTapped
            ),
            ZoneKey(playerId, Zone.HAND)
        )

        return checkForMore(transitionResult.state, transitionResult.events)
    }

    /**
     * Resume after a player chose a target for an Aura entering via MoveCollectionEffect.
     * Moves the aura from current zone to battlefield with AttachedToComponent.
     */
    fun resumeMoveCollectionAuraTarget(
        state: GameState,
        continuation: MoveCollectionAuraTargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected targets response for aura target selection")
        }

        val targetIds = response.selectedTargets[0] ?: emptyList()
        if (targetIds.isEmpty()) {
            return ExecutionResult.error(state, "No target selected for aura")
        }

        val targetId = targetIds.first()
        if (targetId in continuation.excludedHosts) {
            return ExecutionResult.error(state, "An Aura can't enchant an object entering the battlefield with it")
        }
        val auraId = continuation.auraId
        val destPlayerId = continuation.destPlayerId

        // Use MoveCollectionExecutor's helper to move aura to battlefield with attachment
        val executor = com.wingedsheep.engine.handlers.effects.library.MoveCollectionExecutor(
            services.zones,
            cardRegistry = services.cardRegistry,
            targetFinder = services.targetFinder
        )
        val (newState, moveEvents) = executor.moveAuraToBattlefield(
            state, auraId, targetId, destPlayerId, tapped = continuation.tapped, entryGroup = continuation.entryGroup
        )

        // The next Aura (if any) is asked about by the same code that asked about this one: an
        // Aura with no legal host stays where it is (CR 303.4g) rather than following this one.
        val next = executor.continueAuraProcessingOrFinish(
            state = newState,
            events = moveEvents,
            remainingAuras = continuation.remainingAuras,
            controllerId = continuation.controllerId,
            destPlayerId = destPlayerId,
            sourceId = continuation.sourceId,
            sourceName = continuation.sourceName,
            underOwnersControl = continuation.underOwnersControl,
            excludedHosts = continuation.excludedHosts,
            tapped = continuation.tapped,
            objectReferences = continuation.objectReferences,
            entryGroup = continuation.entryGroup
        )
        if (next.outcome is Outcome.Paused) return next.toExecutionResult()
        return checkForMore(next.state, next.events.toList())
    }

    /**
     * Resume after the controller chooses a host for a card put onto the battlefield attached to
     * a chosen permanent (One Last Job mode 3). Moves the Aura/Equipment to the battlefield under
     * the controller's control and attaches it to the chosen host, reusing the permanent-agnostic
     * [com.wingedsheep.engine.handlers.effects.library.MoveCollectionExecutor.moveAuraToBattlefield].
     */
    fun resumePutOntoBattlefieldAttachedToChosen(
        state: GameState,
        continuation: PutOntoBattlefieldAttachedToChosenContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected targets response for attach-host selection")
        }

        val hostIds = response.selectedTargets[0] ?: emptyList()
        if (hostIds.isEmpty()) {
            // No host chosen — leave the card where it is (mode does nothing).
            return checkForMore(state, emptyList())
        }
        val hostId = hostIds.first()

        // Host must still be on the battlefield.
        if (!state.getBattlefield().contains(hostId)) {
            return checkForMore(state, emptyList())
        }

        val executor = com.wingedsheep.engine.handlers.effects.library.MoveCollectionExecutor(
            services.zones,
            cardRegistry = services.cardRegistry,
            targetFinder = services.targetFinder
        )
        val (newState, events) = executor.moveAuraToBattlefield(
            state, continuation.cardId, hostId, continuation.controllerId,
            paidToEnter = continuation.paidToEnter,
        )

        return checkForMore(newState, events)
    }

    /**
     * Resume after the controller chooses the new host for an Aura/Equipment already on the
     * battlefield (AttachToChosenHostEffect). Re-checks legality, then moves it.
     */
    fun resumeAttachToChosenHost(
        state: GameState,
        continuation: AttachToChosenHostContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected targets response for attach-host selection")
        }
        val hostId = response.selectedTargets[0]?.firstOrNull()
            ?: return checkForMore(state, emptyList())
        val attachments = continuation.attachmentIds.filter { it in state.getBattlefield() }
        if (attachments.isEmpty() || attachments.any {
                !AttachmentMover.canAttach(state, services.predicateEvaluator, services.cardRegistry, it, hostId)
            }
        ) {
            return checkForMore(state, emptyList())
        }
        var newState = state
        val events = mutableListOf<GameEvent>()
        for (attachmentId in attachments) {
            val (next, moved) = AttachmentMover.attach(newState, attachmentId, hostId, continuation.controllerId)
            newState = next
            events += moved
        }
        return checkForMore(newState, events)
    }

    private fun resumeSpellSelection(
        state: GameState,
        continuation: SelectFromCollectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val selected = continuation.selectedSpellCard ?: (response as? CardsSelectedResponse)?.selectedCards?.singleOrNull()
        if (selected == null) {
            if (response !is CardsSelectedResponse || response.selectedCards.isNotEmpty())
                return ExecutionResult.error(state, "Choose at most one spell")
            val collections = mutableMapOf(continuation.storeSelected to emptyList<EntityId>())
            continuation.storeRemainder?.let { collections[it] = continuation.allCards }
            return checkForMore(exposeCollectionsToNextFrame(state, collections), emptyList())
        }
        val faces = continuation.spellFaces?.get(selected)
            ?: return ExecutionResult.error(state, "That card has no matching spell face")
        val chosenFace = if (continuation.selectedSpellCard != null) {
            val index = (response as? OptionChosenResponse)?.optionIndex
                ?: return ExecutionResult.error(state, "Expected a spell face choice")
            faces.getOrNull(index) ?: return ExecutionResult.error(state, "Invalid spell face")
        } else if (faces.size == 1) faces.single() else {
            if (state.getEntity(selected)?.get<com.wingedsheep.engine.state.components.identity.CardComponent>() == null)
                return ExecutionResult.error(state, "Selected card is missing")
            return state.suspendForDecision(
                com.wingedsheep.engine.handlers.effects.library.SelectFromCollectionExecutor.spellFaceQuestion(
                    state, services.cardRegistry, continuation.playerId, continuation.sourceId,
                    continuation.sourceName, selected, faces,
                ),
                continuation.copy(selectedSpellCard = selected)
            )
        }
        val collections = mutableMapOf(continuation.storeSelected to listOf(selected))
        continuation.storeRemainder?.let { collections[it] = continuation.allCards - selected }
        return checkForMore(exposeCollectionsToNextFrame(
            state, collections,
            numbers = mapOf(com.wingedsheep.engine.handlers.PipelineState.spellFaceKey(continuation.storeSelected) to chosenFace)
        ), emptyList())
    }

    fun resumeSelectFromCollection(
        state: GameState,
        continuation: SelectFromCollectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (continuation.spellFaces != null) {
            return resumeSpellSelection(state, continuation, response, checkForMore)
        }
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for SelectFromCollection")
        }

        // Apply any selection restrictions server-side. Iterate the player's
        // response order so earlier picks win when a restriction rejects a later
        // one; rejected cards fall through into the remainder collection.
        val acceptedSet: Set<EntityId> = if (continuation.restrictions.isEmpty()) {
            response.selectedCards.toSet()
        } else {
            val kept = mutableSetOf<EntityId>()
            // OnePerCardType: each kept card claims *one* of its types, so a multi-type card
            // doesn't lock out every type it has — keep a card while the kept set still matches.
            val keptTypeSets = mutableListOf<Set<String>>()
            val claimedColors = mutableSetOf<com.wingedsheep.sdk.core.Color>()
            val claimedNames = mutableSetOf<String>()
            val claimedLandTypes = mutableSetOf<com.wingedsheep.sdk.core.Subtype>()
            val claimedPowers = mutableSetOf<Int>()
            val claimedManaValues = mutableSetOf<Int>()
            fun manaValueOf(cardId: EntityId): Int? =
                com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.value(
                    state, cardId, com.wingedsheep.sdk.scripting.values.CardNumericProperty.MANA_VALUE
                )
            var runningManaValue = 0
            var runningPower = 0
            fun powerOf(cardId: EntityId): Int? =
                com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.value(
                    state, cardId, com.wingedsheep.sdk.scripting.values.CardNumericProperty.POWER
                )
            // Basic land subtypes a card has (Plains/Island/Swamp/Mountain/Forest), for OnePerBasicLandType.
            fun basicLandTypesOf(cardId: EntityId): Set<com.wingedsheep.sdk.core.Subtype> =
                state.getEntity(cardId)
                    ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                    ?.typeLine?.subtypes
                    ?.filter { it.value in com.wingedsheep.sdk.core.Subtype.ALL_BASIC_LAND_TYPES }
                    ?.toSet() ?: emptySet()
            for (cardId in response.selectedCards) {
                val acceptsAllRestrictions = continuation.restrictions.all { restriction ->
                    when (restriction) {
                        is SelectionRestriction.OnePerCardType ->
                            com.wingedsheep.engine.mechanics.targeting.OnePerCardType.canAssignDistinct(
                                keptTypeSets + listOf(
                                    com.wingedsheep.engine.mechanics.targeting.OnePerCardType.cardTypesOf(state, cardId)
                                )
                            )
                        is SelectionRestriction.OnePerColor -> {
                            val cardColors = state.projectedState.colorSetOf(cardId)
                            // Colourless cards are not constrained by this restriction.
                            cardColors.isEmpty() || cardColors.none { it in claimedColors }
                        }
                        is SelectionRestriction.OnePerCardName -> {
                            val cardName = state.getEntity(cardId)
                                ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                                ?.name
                            cardName == null || cardName !in claimedNames
                        }
                        is SelectionRestriction.TotalManaValueAtMost -> {
                            val mv = state.getEntity(cardId)
                                ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                                ?.manaValue ?: 0
                            runningManaValue + mv <= restriction.max
                        }
                        is SelectionRestriction.TotalPowerAtMost -> {
                            runningPower + (powerOf(cardId) ?: 0) <= restriction.max
                        }
                        is SelectionRestriction.OnePerBasicLandType -> {
                            val types = basicLandTypesOf(cardId)
                            // A typeless land can't be kept; a typed land needs all its types free.
                            types.isNotEmpty() && types.none { it in claimedLandTypes }
                        }
                        is SelectionRestriction.OnePerPower -> {
                            val power = powerOf(cardId)
                            power != null && power !in claimedPowers
                        }
                        is SelectionRestriction.OnePerManaValue -> {
                            val mv = manaValueOf(cardId)
                            mv != null && mv !in claimedManaValues
                        }
                        is SelectionRestriction.DistinctCardTypesAtLeast,
                        is SelectionRestriction.TotalPowerAtLeast,
                        is SelectionRestriction.ReducedMinimumIfMatches -> true
                        is SelectionRestriction.MaxAffordablePayment ->
                            // A pure count cap, already folded into the decision's maxSelections
                            // at decision-build time and enforced by response validation; game
                            // state can't change while the decision is pending, so there is
                            // nothing to re-check per card here.
                            true
                    }
                }
                if (acceptsAllRestrictions) {
                    kept += cardId
                    // Update restriction bookkeeping for subsequent picks.
                    for (restriction in continuation.restrictions) {
                        when (restriction) {
                            is SelectionRestriction.OnePerCardType -> {
                                keptTypeSets += com.wingedsheep.engine.mechanics.targeting.OnePerCardType.cardTypesOf(state, cardId)
                            }
                            is SelectionRestriction.OnePerColor -> {
                                claimedColors += state.projectedState.colorSetOf(cardId)
                            }
                            is SelectionRestriction.OnePerCardName -> {
                                val cardName = state.getEntity(cardId)
                                    ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                                    ?.name
                                if (cardName != null) claimedNames += cardName
                            }
                            is SelectionRestriction.TotalManaValueAtMost -> {
                                runningManaValue += state.getEntity(cardId)
                                    ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
                                    ?.manaValue ?: 0
                            }
                            is SelectionRestriction.TotalPowerAtMost -> {
                                runningPower += powerOf(cardId) ?: 0
                            }
                            is SelectionRestriction.OnePerBasicLandType -> {
                                claimedLandTypes += basicLandTypesOf(cardId)
                            }
                            is SelectionRestriction.OnePerPower -> {
                                powerOf(cardId)?.let { claimedPowers += it }
                            }
                            is SelectionRestriction.OnePerManaValue -> {
                                manaValueOf(cardId)?.let { claimedManaValues += it }
                            }
                            is SelectionRestriction.DistinctCardTypesAtLeast,
                            is SelectionRestriction.TotalPowerAtLeast,
                            is SelectionRestriction.ReducedMinimumIfMatches -> {
                                // Response validation enforces the conditional minimum.
                            }
                            is SelectionRestriction.MaxAffordablePayment -> {
                                // Count cap — no per-card bookkeeping (see the accept check above).
                            }
                        }
                    }
                }
            }
            kept
        }

        val selected = continuation.allCards.filter { it in acceptedSet }
        val remainder = continuation.allCards.filter { it !in acceptedSet }

        // Build the updated collections
        val updatedCollections = mutableMapOf(continuation.storeSelected to selected)
        // The chooser just saw these cards, so a later move that would pause only to show them
        // again — a single card back on top, with no order to pick — can skip it (scry 1 /
        // surveil 1 keeping it on top). Two or more cards are always asked about (#3340).
        fun publishShown(collection: String, cards: List<EntityId>) {
            val shown = continuation.shownCards?.let { s -> cards.filter { it in s } }.orEmpty()
            if (shown.isNotEmpty()) {
                updatedCollections[com.wingedsheep.engine.handlers.PipelineState.shownKey(collection, continuation.playerId)] = shown
            }
        }
        publishShown(continuation.storeSelected, selected)
        if (continuation.storeRemainder != null) {
            updatedCollections[continuation.storeRemainder] = remainder
            publishShown(continuation.storeRemainder, remainder)
        }
        updatedCollections += com.wingedsheep.engine.handlers.effects.library.HiddenPools.marks(
            listOfNotNull(continuation.storeSelected, continuation.storeRemainder),
            continuation.hiddenPoolDeciders,
            continuation.storedCollections
        )
        // A controlled search (Opposition Agent) found only what was picked.
        continuation.sourceCollection?.let { from ->
            updatedCollections += com.wingedsheep.engine.handlers.effects.library.LibrarySearchControl.narrowPool(
                continuation.storedCollections, from, continuation.allCards, selected, continuation.storeRemainder
            )
        }

        // Inject updated collections into the consumer frame beneath (if any)
        val newState = exposeCollectionsToNextFrame(state,
            com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.propagateUnknown(updatedCollections, continuation.storedCollections, continuation.sourceCollection))

        return checkForMore(newState, emptyList())
    }

    /**
     * Resume after one chooser answered one category of a
     * [com.wingedsheep.sdk.scripting.effects.ChooseOnePerCategoryEffect] ("chooses a permanent they
     * control of each permanent type"): record the pick and re-enter the collect loop, which either
     * asks the next question or — once every chooser is done — publishes the picks so the
     * downstream "…the rest" steps can act on them.
     */
    fun resumeChooseOnePerCategory(
        state: GameState,
        continuation: ChooseOnePerCategoryContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for ChooseOnePerCategory")
        }

        val result = ChooseOnePerCategoryExecutor(predicateEvaluator = services.predicateEvaluator).collectPicks(
            state = state,
            effect = continuation.effect,
            storedCollections = continuation.storedCollections,
            pendingPlayers = continuation.pendingPlayers,
            startCategory = continuation.categoryIndex + 1,
            picks = continuation.picks + response.selectedCards,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences
        )

        if (result.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(result.state, result.events)
        }

        // Republish the pipeline's collections alongside the picks so the consumer frame sees both
        // the original pool and the kept set.
        val merged = continuation.storedCollections + result.updatedCollections
        return checkForMore(exposeCollectionsToNextFrame(result.state, merged), result.events)
    }

    /**
     * Resume after the chooser picked one of the pre-existing piles via
     * [com.wingedsheep.sdk.scripting.effects.ChoosePileEffect]. Routes the pile at
     * [OptionChosenResponse.optionIndex] to [storeChosenAs], and every other pile,
     * merged, to [storeOtherAs], on the next [EffectProgram].
     */
    fun resumeChoosePile(
        state: GameState,
        continuation: ChoosePileContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for ChoosePile")
        }
        if (response.optionIndex !in continuation.pileIds.indices) {
            return ExecutionResult.error(
                state,
                "Invalid pile index for ChoosePile: ${response.optionIndex}"
            )
        }

        val updatedCollections = continuation.storedCollections + ChoosePileRouting.route(
            continuation.pileIds, response.optionIndex, continuation.storeChosenAs, continuation.storeOtherAs
        )

        val newState = exposeCollectionsToNextFrame(state, updatedCollections)

        return checkForMore(newState, emptyList())
    }

    /**
     * Resume after a player selected a target during a pipeline effect (SelectTargetEffect).
     *
     * Extracts the selected target IDs from the [TargetsResponse], stores them under
     * [SelectTargetPipelineContinuation.storeAs], and injects the updated collections
     * into the next [EffectProgram] on the stack.
     */
    fun resumeSelectTargetPipeline(
        state: GameState,
        continuation: SelectTargetPipelineContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (continuation.damageSources.isNotEmpty()) {
            val source = when (response) {
                is CardsSelectedResponse -> continuation.damageSources.singleOrNull {
                    it.reference.entityId == response.selectedCards.singleOrNull()
                }
                is OptionChosenResponse -> continuation.damageSources.getOrNull(response.optionIndex)
                else -> null
            } ?: return ExecutionResult.error(state, "Expected a legal damage source choice")
            val slot = continuation.storeAs
            val generation = com.wingedsheep.engine.handlers.effects.combat.damageSourceGenerationKey(slot)
            val next = exposeCollectionsToNextFrame(
                state, continuation.storedCollections + (slot to listOf(source.reference.entityId)),
                chosenValues = mapOf(generation to source.reference.generation.toString())
            )
            return checkForMore(next, emptyList())
        }
        if (response !is TargetsResponse) {
            return ExecutionResult.error(state, "Expected targets response for SelectTargetPipeline")
        }

        val selectedTargetIds = response.selectedTargets[0] ?: emptyList()

        // Build the updated collections
        val updatedCollections = continuation.storedCollections.toMutableMap()
        updatedCollections[continuation.storeAs] = selectedTargetIds

        // Inject updated collections into the consumer frame beneath (if any)
        val newState = exposeCollectionsToNextFrame(state, updatedCollections)

        return checkForMore(newState, emptyList())
    }

    /**
     * Resume after a card's owner chose top or bottom of their library.
     * Moves the card to the chosen position via ZoneTransitionService, or — if the
     * target is a spell on the stack — removes the spell (it isn't countered) and places it directly
     * onto the chosen end of the owner's library.
     */
    fun resumePutOnTopOrBottom(
        state: GameState,
        continuation: PutOnTopOrBottomContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for top/bottom of library")
        }

        if (response.optionIndex !in continuation.options.indices) {
            return ExecutionResult.error(state, "Invalid option index: ${response.optionIndex}")
        }

        val chosenPosition = continuation.positions.getOrNull(response.optionIndex)
            ?: run {
                // Backwards-compatible fallback: continuations serialised before
                // `positions` was added carry only option strings.
                when (continuation.options[response.optionIndex]) {
                    "Top of library" -> com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition.Top
                    "Second from top of library" -> com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition.SecondFromTop
                    "Bottom of library" -> com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition.Bottom
                    else -> return ExecutionResult.error(state, "Unknown library position option")
                }
            }

        val placement = when (chosenPosition) {
            com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition.Top ->
                com.wingedsheep.engine.handlers.effects.LibraryPlacement.Top
            com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition.SecondFromTop ->
                com.wingedsheep.engine.handlers.effects.LibraryPlacement.NthFromTop(1)
            com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition.Bottom ->
                com.wingedsheep.engine.handlers.effects.LibraryPlacement.Bottom
        }

        val cardId = continuation.cardId

        // Case 1: target is a spell on the stack — remove from stack and place in library.
        if (cardId in state.stack) {
            return resumePutSpellOnTopOrBottom(state, cardId, continuation.ownerId, placement, checkForMore)
        }

        // Case 2: target is in a zone (battlefield or elsewhere) — use ZoneTransitionService.
        val currentZone = state.zones.entries.firstOrNull { (_, entities) -> cardId in entities }?.key
            ?: return checkForMore(state, emptyList()) // Card no longer exists in any zone

        val transitionResult = services.zones.moveToZone(
            state, cardId, Zone.LIBRARY,
            com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(
                controllerId = continuation.ownerId,
                libraryPlacement = placement
            ),
            currentZone
        )

        // The card was visible to everyone before the move (battlefield or stack) and the owner's
        // choice of position was public, so all players know where it ended up. Mark it revealed
        // to every player so each library viewer shows the card face-up at its new slot.
        val finalState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
            .markRevealed(transitionResult.state, listOf(cardId), transitionResult.state.turnOrder.toSet())

        return checkForMore(finalState, transitionResult.events)
    }

    /**
     * Resume after a counter's controller chose top or bottom for Hinder-style
     * [com.wingedsheep.sdk.scripting.effects.CounterDestination.Library]: counter the spell into
     * that end of its owner's library. If the spell left the stack in the meantime there is
     * nothing to counter.
     */
    fun resumeCounterToLibraryPosition(
        state: GameState,
        continuation: CounterToLibraryPositionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for counter-to-library position")
        }
        val position = continuation.positions.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid option index: ${response.optionIndex}")
        if (continuation.spellId !in state.stack) return checkForMore(state, emptyList())
        val result = services.spellCounterer.counterSpellToLibrary(
            state, continuation.spellId, position, continuation.countererId, continuation.sourceId
        )
        val published = continuation.storeCounteredAs?.let { key ->
            exposeCollectionsToNextFrame(
                result.newState,
                mapOf(key to com.wingedsheep.engine.handlers.effects.stack.counteredThisWay(result.events, continuation.spellId))
            )
        } ?: result.newState
        return checkForMore(published, result.events)
    }

    /**
     * Handle the stack case for [PutOnTopOrBottomContinuation]: counter the spell
     * (remove from stack + strip stack components) and insert it into the owner's
     * library at the chosen end. Can't-be-countered spells still follow the effect
     * per the general MTG rules — putting a spell into its owner's library is not
     * countering it in the technical sense, so we always move it.
     */
    private fun resumePutSpellOnTopOrBottom(
        state: GameState,
        spellId: EntityId,
        ownerId: EntityId,
        placement: com.wingedsheep.engine.handlers.effects.LibraryPlacement,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val spellContainer = state.getEntity(spellId)
            ?: return checkForMore(state, emptyList())
        val spellName = spellContainer.get<CardComponent>()?.name ?: "Unknown"

        // A flashback / aftermath / jump-start spell is exiled instead (CR 702.34a). The executor
        // already skips the position prompt for one; this keeps the resumed move honest too.
        val (asked, exitZone) = com.wingedsheep.engine.mechanics.stack.StackExitRider
            .exitZone(state, spellId, spellContainer, Zone.LIBRARY)
        if (exitZone != Zone.LIBRARY) {
            val (moved, event) = com.wingedsheep.engine.mechanics.stack.StackExitRider
                .moveOffStack(asked, spellId, ownerId, exitZone) ?: return checkForMore(state, emptyList())
            return checkForMore(moved, listOf(event))
        }

        var newState = com.wingedsheep.engine.mechanics.CastCharacteristics.end(asked.removeFromStack(spellId), spellId)
        newState = newState.updateEntity(spellId) { c ->
            c.without<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()
                .without<com.wingedsheep.engine.state.components.identity.TextReplacementComponent>()
                .without<com.wingedsheep.engine.state.components.stack.TargetsComponent>()
        }

        val libZoneKey = ZoneKey(ownerId, Zone.LIBRARY)
        val currentLibrary = newState.getZone(libZoneKey)
        val insertIndex = when (placement) {
            com.wingedsheep.engine.handlers.effects.LibraryPlacement.Top -> 0
            is com.wingedsheep.engine.handlers.effects.LibraryPlacement.NthFromTop -> placement.position
            else -> currentLibrary.size
        }
        newState = newState.insertIntoZone(libZoneKey, spellId, insertIndex)

        // Both players watched the spell get placed at this position — mark it revealed to all
        // so each side's library viewer shows it face-up at the new slot.
        newState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
            .markRevealed(newState, listOf(spellId), newState.turnOrder.toSet())

        // Not a counter: "the owner of target spell puts it on … their library" (Sudden Setback,
        // Swat Away) moves the spell, so no SpellCounteredEvent — and Guile's counter replacement
        // (ExileCounteredSpellInstead) rightly never sees it.
        val events = listOf(
            ZoneChangeEvent(
                entityId = spellId,
                entityName = spellName,
                fromZone = Zone.STACK,
                toZone = Zone.LIBRARY,
                oldObject = state.objectRef(spellId),
                newObject = newState.objectRef(spellId),
                ownerId = ownerId
            )
        )
        return checkForMore(newState, events)
    }

    /**
     * Resume cascade resolution after the controller picks (or declines) a card for an "as you
     * cascade, you may put a land card from among the exiled cards onto the battlefield tapped"
     * rider (Averna, the Chaos Bloom). The pick enters under their control — not a land play, so
     * land plays and timing don't matter — and the cascade continues with the next rider, then
     * the cast offer (or the bottoming, when there's nothing to cast).
     */
    fun resumeCascadePutOntoBattlefield(
        state: GameState,
        continuation: CascadePutOntoBattlefieldContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse || response.selectedCards.size > 1) {
            return ExecutionResult.error(state, "Choose at most one card to put onto the battlefield")
        }
        val playerId = continuation.playerId
        val exileKey = ZoneKey(playerId, Zone.EXILE)
        val picked = response.selectedCards.firstOrNull()
        if (picked != null && (picked !in continuation.exiledCards || picked !in state.getZone(exileKey))) {
            return ExecutionResult.error(state, "That card isn't one of the cards exiled by cascade")
        }

        var current = state
        val events = mutableListOf<GameEvent>()
        if (picked != null) {
            val moved = services.zones.moveToZone(
                state, picked, Zone.BATTLEFIELD,
                com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(
                    controllerId = playerId,
                    tapped = continuation.rider.ability.tapped
                ),
                exileKey
            )
            current = moved.state
            events.addAll(moved.events)
        }

        val rest = CascadeExecutor.continueCascade(
            zones = services.zones,
            castForbidden = { s, p, card -> castSpellHandler.resolutionCastProhibition(s, CastSpell(p, card)) != null },
            decisionHandler = com.wingedsheep.engine.handlers.DecisionHandler(),
            state = current,
            playerId = playerId,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            exiledCards = continuation.exiledCards.filter { it != picked },
            cascadeCardId = continuation.cascadeCardId,
            riders = continuation.remainingRiders,
            maxManaValue = continuation.maxManaValue,
        )
        if (rest.outcome is Outcome.Paused) return ExecutionResult.propagatePause(rest.state, events + rest.events)
        return checkForMore(rest.state, events + rest.events)
    }

    /**
     * Resume cascade resolution (CR 702.85a) after the controller answers
     * "cast this card without paying its mana cost?".
     *
     * On **No** every exiled card — including the would-be cascade card — is
     * shuffled onto the bottom of the controller's library.
     *
     * On **Yes** the other exiled cards (the lands and any other non-hit cards
     * skipped past during the walk) are bottomed first. The cascade card is
     * granted [MayPlayPermission] + [PlayWithoutPayingCostComponent] so the
     * synthesized cast resolves to a free cast, then [CastSpellHandler] is
     * invoked directly to put the spell on the stack. If the cast pauses for
     * targets / X / modes, that pause is bubbled up unchanged — the leftover
     * bottoming has already happened, so the cascade resolution is effectively
     * complete. If the cast errors (no legal targets, etc.) the cascade card
     * is bottomed too, since it ultimately wasn't cast.
     */
    fun resumeCascadeMayCast(
        state: GameState,
        continuation: CascadeMayCastContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (continuation.halves == null && response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for cascade may-cast")
        }

        if (continuation.halves == null && response is YesNoResponse && !response.choice) {
            var newState = state
            val events = CascadeExecutor.bottomRandomize(
                services.zones,
                state = state,
                playerId = continuation.playerId,
                cards = continuation.exiledCards
            ) { newState = it }
            return checkForMore(newState, events)
        }

        val half = when (val pick = splitHalfToCast(
            state, continuation.playerId, continuation.sourceId, continuation.cascadeCardId, continuation.halves, response, continuation.maxManaValue
        ) { continuation.copy(halves = it) }) {
            is SplitHalfPick.Answered -> return pick.result
            is SplitHalfPick.Ready -> pick
        }

        // Yes — bottom the other exiled cards now, then attempt the free cast.
        val others = continuation.exiledCards.filter { it != continuation.cascadeCardId }
        var afterBottom = state
        val bottomEvents = CascadeExecutor.bottomRandomize(
            services.zones,
            state = state,
            playerId = continuation.playerId,
            cards = others
        ) { afterBottom = it }

        // A non-modal targeted spell can't carry targets through the synthesized CastSpell —
        // surface the ChooseTargetsDecision first, exactly as
        // CastFromCollectionWithoutPayingCostExecutor does. If a required slot has no legal
        // targets the cast can't initiate (CR 601.2c) and the cascade card is bottomed. Checked
        // *before* granting so the bottomed card carries no lingering free-cast grant.
        // A cast prohibition (Drannith Magistrate) forbids the cast outright; it takes the same
        // can't-initiate branch, so the card is bottomed without a free-cast grant.
        val castAction = CastSpell(continuation.playerId, continuation.cascadeCardId, faceIndex = half.faceIndex, askCostLeg = true)
        val targetPrep = if (!half.castable || castSpellHandler.resolutionCastProhibition(afterBottom, castAction) != null) {
            CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NoLegalTargets
        } else CastFromCollectionWithoutPayingCostExecutor.prepareTargetSelection(
            state = afterBottom,
            cardId = continuation.cascadeCardId,
            casterId = continuation.playerId,
            cardRegistry = services.cardRegistry,
            targetFinder = targetFinder,
            faceIndex = half.faceIndex,
            castTransformed = half.transformed,
        )
        if (targetPrep is CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NoLegalTargets) {
            var finalState = afterBottom
            val tailEvents = CascadeExecutor.bottomRandomize(
                services.zones,
                state = afterBottom,
                playerId = continuation.playerId,
                cards = listOf(continuation.cascadeCardId)
            ) { finalState = it }
            return checkForMore(finalState, bottomEvents + tailEvents)
        }

        // Grant free-cast permission so the synthesized cast pays nothing.
        val (permId, stateWithGrant) = CastFromCollectionWithoutPayingCostExecutor.grantFreeCast(
            state = afterBottom,
            cardId = continuation.cascadeCardId,
            controllerId = continuation.playerId,
            sourceId = continuation.sourceId,
            faceIndex = half.faceIndex,
            castTransformed = half.transformed,
        )

        // An error here is an X nobody can pay: the cast fails like one the handler refuses.
        val asked = if (targetPrep is CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NeedsTargets) {
            val targetsContinuation = targetPrep.continuation.copy(
                grantedPermissionId = permId,
                onCastFailure = FreeCastFallback.BOTTOM_OF_LIBRARY,
            )
            CastFromCollectionWithoutPayingCostExecutor.askXThenTargets(
                stateWithGrant, castAction, castSpellHandler, targetPrep.question, targetsContinuation,
                castTransformed = half.transformed, events = bottomEvents,
            )
        } else null
        if (asked != null && asked.error == null) return asked

        // Hand priority to the cascade controller for the synthesized cast. The cast
        // happens *during* cascade resolution (CR 702.85a) rather than on a normal
        // priority window, so we override the priorityPlayerId for this single call.
        val stateForCast = stateWithGrant.copy(priorityPlayerId = continuation.playerId)
        val castResult = asked ?: castSpellHandler.execute(stateForCast, castAction)

        if (castResult.error != null) {
            // Cast couldn't initiate (no legal targets, etc.) — revoke the unused free-cast
            // grant; the cascade card wasn't cast, so it joins the leftovers on the bottom
            // of the library.
            val revoked = CastFromCollectionWithoutPayingCostExecutor.revokeFreeCast(
                stateWithGrant, continuation.cascadeCardId, permId
            )
            var finalState = revoked
            val tailEvents = CascadeExecutor.bottomRandomize(
                services.zones,
                state = revoked,
                playerId = continuation.playerId,
                cards = listOf(continuation.cascadeCardId)
            ) { finalState = it }
            return checkForMore(finalState, bottomEvents + tailEvents)
        }

        if (castResult.pendingDecision != null) {
            // The cast paused (for target / X / mode selection). The leftover
            // bottoming is already done; let the cast's own continuations finish
            // the cast on resume, and bottom this card too if it isn't cast after all.
            return ExecutionResult.propagatePause(
                castResult.state.withFreeCastFinish(stateForCast, CastFromCollectionTargetsContinuation(
                    cardId = continuation.cascadeCardId, casterId = continuation.playerId,
                    grantedPermissionId = permId, onCastFailure = FreeCastFallback.BOTTOM_OF_LIBRARY,
                )),
                bottomEvents + castResult.events
            )
        }

        return checkForMore(castResult.state, bottomEvents + castResult.events)
    }

    /**
     * Resume after the controller answers "cast the discovered card for free, or put it into
     * your hand?" during a [com.wingedsheep.sdk.scripting.effects.DiscoverEffect] (CR 701.57a).
     *
     * In both branches the *other* exiled cards are bottom-randomized first. Then:
     *  - **Cast** (yes): the discovered card is granted a free cast (like [CascadeExecutor]) and
     *    synthesized through the normal cast machinery, so target / X / mode prompts surface and the
     *    cast's "whenever you cast a spell (from exile)" triggers are detected once, by the settle
     *    boundary. If the cast can't
     *    initiate — no legal target, etc. — the card falls back to the controller's hand, per
     *    "If you don't cast it, put that card into your hand."
     *  - **Hand** (no): the discovered card is moved straight to the controller's hand.
     *
     * Any [DiscoverMayCastContinuation.thenEffect] then resolves last, with the discovered card
     * published to [DiscoverMayCastContinuation.storeDiscoveredAs] so it can be read (Hit the
     * Mother Lode's "…create Treasure tokens equal to the difference"). In the cast branch it is
     * queued as an [EffectProgram] so it runs after the cast even if the cast pauses.
     */
    fun resumeDiscoverMayCast(
        state: GameState,
        continuation: DiscoverMayCastContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (continuation.halves == null && response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for discover may-cast")
        }
        val declined = continuation.halves == null && response is YesNoResponse && !response.choice

        val discovered = continuation.discoveredCardId
        val half = if (declined) SplitHalfPick.Ready(null) else when (val pick = splitHalfToCast(
            state, continuation.playerId, continuation.sourceId, discovered, continuation.halves, response, continuation.maxManaValue
        ) { continuation.copy(halves = it) }) {
            is SplitHalfPick.Answered -> return pick.result
            is SplitHalfPick.Ready -> pick
        }
        val others = continuation.exiledCards.filter { it != discovered }

        // Bottom-randomize every other exiled card first (CR 701.57a).
        var afterBottom = state
        val bottomEvents = CascadeExecutor.bottomRandomize(
            services.zones,
            state = state,
            playerId = continuation.playerId,
            cards = others
        ) { afterBottom = it }

        val discoveredCollections = continuation.storeDiscoveredAs
            ?.let { mapOf(it to listOf(discovered)) }
            ?: emptyMap()

        if (declined) {
            // Put the discovered card into the controller's hand, then run the follow-up.
            val moveResult = ZoneMovementUtils.moveCardToZone(services.zones, afterBottom, discovered, Zone.HAND)
            var afterHand = afterBottom
            val leadingEvents = bottomEvents.toMutableList()
            if (moveResult.outcome is Outcome.Done) {
                afterHand = moveResult.state
                leadingEvents.addAll(moveResult.events)
            }
            return runDiscoverThenEffect(
                afterHand, continuation, discoveredCollections, leadingEvents, checkForMore
            )
        }

        // A non-modal targeted spell (Zombify) can't carry targets through the synthesized
        // CastSpell — surface the ChooseTargetsDecision first, exactly as
        // CastFromCollectionWithoutPayingCostExecutor does. If a required slot has no legal
        // targets the cast can't initiate (CR 601.2c) and the card goes to hand instead. Checked
        // *before* granting so the card reaches hand without a lingering free-cast grant.
        // A cast prohibition (Drannith Magistrate) forbids the cast outright; it takes the same
        // can't-initiate branch, so the card is put into hand without a free-cast grant.
        val castAction = CastSpell(continuation.playerId, discovered, faceIndex = half.faceIndex, askCostLeg = true)
        val targetPrep = if (!half.castable || castSpellHandler.resolutionCastProhibition(afterBottom, castAction) != null) {
            CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NoLegalTargets
        } else CastFromCollectionWithoutPayingCostExecutor.prepareTargetSelection(
            state = afterBottom,
            cardId = discovered,
            casterId = continuation.playerId,
            cardRegistry = services.cardRegistry,
            targetFinder = targetFinder,
            faceIndex = half.faceIndex,
            castTransformed = half.transformed,
        )
        if (targetPrep is CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NoLegalTargets) {
            val moveResult = ZoneMovementUtils.moveCardToZone(services.zones, afterBottom, discovered, Zone.HAND)
            var afterHand = afterBottom
            val handEvents = bottomEvents.toMutableList()
            if (moveResult.outcome is Outcome.Done) {
                afterHand = moveResult.state
                handEvents.addAll(moveResult.events)
            }
            return runDiscoverThenEffect(afterHand, continuation, discoveredCollections, handEvents, checkForMore)
        }

        // Cast branch: grant a free cast and synthesize it through the normal cast machinery —
        // mirroring CascadeExecutor's may-cast rather than the CastFromCollection effect, so the
        // cast's "whenever you cast a spell (from exile)" triggers are stacked exactly once
        // (Quintorius Kand).
        val (permId, granted) = CastFromCollectionWithoutPayingCostExecutor.grantFreeCast(
            state = afterBottom,
            cardId = discovered,
            controllerId = continuation.playerId,
            sourceId = continuation.sourceId,
            faceIndex = half.faceIndex,
            castTransformed = half.transformed,
        )

        // The follow-up [thenEffect] is queued as an EffectProgram so it resolves after the cast
        // even if the cast pauses for targets / X.
        var stateForCast = granted
        if (continuation.thenEffect != null) {
            val thenCtx = EffectContext(
                resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
                sourceId = continuation.sourceId,
                objectReferences = continuation.objectReferences,
                controllerId = continuation.playerId,
                pipeline = PipelineState.EMPTY.copy(storedCollections = discoveredCollections)
            )
            stateForCast = stateForCast.pushContinuation(
                EffectProgram.queued(
                    listOf(continuation.thenEffect), thenCtx,
                    origin = (continuation.programOrigin ?: com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.DiscoverEffect::class)),
                )
            )
        }

        // An error here is an X nobody can pay: the cast fails like one the handler refuses.
        val asked = if (targetPrep is CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NeedsTargets) {
            val targetsContinuation = targetPrep.continuation.copy(
                grantedPermissionId = permId,
                onCastFailure = FreeCastFallback.HAND,
            )
            CastFromCollectionWithoutPayingCostExecutor.askXThenTargets(
                stateForCast, castAction, castSpellHandler, targetPrep.question, targetsContinuation,
                castTransformed = half.transformed, events = bottomEvents,
            )
        } else null
        if (asked != null && asked.error == null) return asked

        val stateReady = stateForCast.copy(priorityPlayerId = continuation.playerId)
        val castResult = asked ?: castSpellHandler.execute(stateReady, castAction)

        if (castResult.error != null) {
            // The cast couldn't initiate — pop the pre-pushed follow-up, revoke the unused
            // free-cast grant, put the discovered card into hand ("If you don't cast it, put
            // that card into your hand"), then run the follow-up (Hit the Mother Lode still
            // makes its Treasures — a card was discovered).
            val withoutThen = CastFromCollectionWithoutPayingCostExecutor.revokeFreeCast(
                if (continuation.thenEffect != null) stateForCast.popContinuation().second else stateForCast,
                discovered,
                permId,
            )
            val moveResult = ZoneMovementUtils.moveCardToZone(services.zones, withoutThen, discovered, Zone.HAND)
            var afterHand = withoutThen
            val handEvents = bottomEvents.toMutableList()
            if (moveResult.outcome is Outcome.Done) {
                afterHand = moveResult.state
                handEvents.addAll(moveResult.events)
            }
            return runDiscoverThenEffect(afterHand, continuation, discoveredCollections, handEvents, checkForMore)
        }

        if (castResult.pendingDecision != null) {
            // The cast paused (targets / X); the pre-pushed follow-up runs when it resumes, after the
            // card goes to hand if it isn't cast after all.
            return ExecutionResult.propagatePause(
                castResult.state.withFreeCastFinish(stateReady, CastFromCollectionTargetsContinuation(
                    cardId = discovered, casterId = continuation.playerId,
                    grantedPermissionId = permId, onCastFailure = FreeCastFallback.HAND,
                )),
                bottomEvents + castResult.events
            )
        }

        // Cast succeeded synchronously; checkForMore drains the pre-pushed follow-up continuation
        // (the card's thenEffect plus the DiscoveredEvent emit tail).
        return checkForMore(castResult.state, bottomEvents + castResult.events)
    }

    private sealed interface SplitHalfPick {
        /** The question was asked, or its answer was invalid. */
        data class Answered(val result: ExecutionResult) : SplitHalfPick

        /** [face] is a face key, or null for a card that is only one spell; not [castable] when no face can be cast. */
        data class Ready(private val face: Int?, val castable: Boolean = true) : SplitHalfPick {
            val faceIndex: Int? get() = face?.takeIf { it >= 0 }
            val transformed: Boolean get() = face == -2
        }
    }

    /**
     * Which spell of [cardId] cascade or discover casts — a half of a split card, an Adventure, a modal back
     * face: reads the answer when [offered] ones are pending, otherwise asks for one if several could be
     * cast. [awaiting] builds the continuation that comes back here with what it offered.
     */
    private fun splitHalfToCast(
        state: GameState,
        playerId: EntityId,
        sourceId: EntityId?,
        cardId: EntityId,
        offered: List<Int>?,
        response: DecisionResponse,
        maxManaValue: Int?,
        awaiting: (List<Int>) -> AnswerContinuation,
    ): SplitHalfPick {
        if (offered != null) {
            val half = (response as? OptionChosenResponse)?.let { offered.getOrNull(it.optionIndex) }
                ?: return SplitHalfPick.Answered(ExecutionResult.error(state, "Expected a choice of which spell to cast"))
            return SplitHalfPick.Ready(half)
        }
        val halves = CastFromCollectionWithoutPayingCostExecutor.castableFaces(
            state, playerId, cardId, castSpellHandler, services.cardRegistry, targetFinder, maxManaValue
        ) ?: return SplitHalfPick.Ready(null)
        if (halves.size <= 1) return SplitHalfPick.Ready(halves.singleOrNull(), castable = halves.isNotEmpty())
        val sourceName = sourceId?.let { state.getEntity(it) }
            ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.name
        return SplitHalfPick.Answered(state.suspendForDecision(
            com.wingedsheep.engine.handlers.effects.library.SelectFromCollectionExecutor.spellFaceQuestion(
                state, services.cardRegistry, playerId, sourceId, sourceName, cardId, halves
            ),
            awaiting(halves),
        ))
    }

    /** Resume [CastFromCollectionHalfContinuation]: run the cast again as the chosen half. */
    fun resumeCastFromCollectionHalf(
        state: GameState,
        continuation: CastFromCollectionHalfContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val half = (response as? OptionChosenResponse)?.let { continuation.halves.getOrNull(it.optionIndex) }
            ?: return ExecutionResult.error(state, "Expected a choice of which spell to cast")
        val context = continuation.effectContext
        val faceKey = PipelineState.spellFaceKey(continuation.effect.from)
        // A program hands on only the keys it adds, and the free-cast loop seeds the one this cast is
        // recorded under. Left in, the record would be lost and the spell counted as not cast.
        val castKey = continuation.effect.storeCastTo
        val pipeline = context.pipeline
        val result = effectRunner.runBuilt(
            state, listOf(continuation.effect),
            context.copy(pipeline = pipeline.copy(
                storedNumbers = pipeline.storedNumbers + (faceKey to half),
                storedCollections = if (castKey == null) pipeline.storedCollections else pipeline.storedCollections - castKey,
            ))
        )
        if (result.outcome is Outcome.Paused) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events.toList())
    }

    /** Run a discover [DiscoverMayCastContinuation.thenEffect] (if any) with the discovered card published. */
    private fun runDiscoverThenEffect(
        state: GameState,
        continuation: DiscoverMayCastContinuation,
        discoveredCollections: Map<String, List<EntityId>>,
        leadingEvents: List<com.wingedsheep.engine.core.GameEvent>,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val thenEffect = continuation.thenEffect
            ?: return checkForMore(state, leadingEvents)
        val ctx = EffectContext(
            resolvingTriggeredAbility = continuation.resolvingTriggeredAbility,
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.playerId,
            pipeline = PipelineState.EMPTY.copy(storedCollections = discoveredCollections)
        )
        val result = effectRunner.runBuilt(state, listOf(thenEffect),
            ctx.copy(programOrigin = (continuation.programOrigin ?: com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(com.wingedsheep.sdk.scripting.effects.DiscoverEffect::class))))
        if (result.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(result.state, leadingEvents + result.events)
        }
        return checkForMore(result.stateWithOutputsHandedOn(), leadingEvents + result.events)
    }


    /**
     * Resume after the controller picks targets for a free synthesized cast triggered by
     * [com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect].
     *
     * Flattens the per-requirement target picks into a `List<ChosenTarget>` (via
     * [entityIdToChosenTarget]), invokes the normal cast pipeline, and bubbles any further
     * pause (X selection, modal-target prompts on a card that turned out to be modal, etc.)
     * through unchanged.
     */
    fun resumeCastFromCollectionTargets(
        state: GameState,
        continuation: CastFromCollectionTargetsContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is TargetsResponse) {
            return ExecutionResult.error(
                state,
                "Expected targets response for free-cast target selection"
            )
        }

        val chosenTargets = response.selectedTargets.entries
            .sortedBy { it.key }
            .flatMap { (_, ids) -> ids.map { entityIdToChosenTarget(state, it) } }
        // The response is keyed by requirement, so it knows each group's size; inference
        // can't always recover it (two optional groups with overlapping filters).
        val groupCounts = response.selectedTargets.keys.maxOrNull()
            ?.let { last -> (0..last).map { response.selectedTargets[it]?.size ?: 0 } }
        // Refused, not failed: the caster is still choosing and can pick again.
        castSpellHandler.requiredTargetError(state, continuation.cast(chosenTargets, groupCounts))
            ?.let { return ExecutionResult.error(state, it) }
        return castFromCollectionWithTargets(state, continuation, chosenTargets, groupCounts, checkForMore)
    }

    /**
     * Resume after the caster announces X (CR 601.2b) for a synthesized cast whose targets come
     * next (601.2c): the target question is built with that X — a count that reads it
     * (Avacyn's Judgment's madness cap) is only knowable now — and the cast carries it, so the cast
     * handler doesn't ask again. An X that leaves nothing to choose casts untargeted.
     */
    fun resumeCastFromCollectionAnnounceX(
        state: GameState,
        continuation: com.wingedsheep.engine.core.CastFromCollectionAnnounceXContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val x = (response as? com.wingedsheep.engine.core.NumberChosenResponse)?.number?.coerceAtLeast(0)
            ?: return ExecutionResult.error(state, "Expected a number for X")
        val pending = continuation.pending.copy(xValue = x)
        castSpellHandler.announcedXError(state, continuation.pending.cast(), x)?.let { return ExecutionResult.error(state, it) }
        val prep = CastFromCollectionWithoutPayingCostExecutor.prepareTargetSelection(
            state = state,
            cardId = pending.cardId,
            casterId = pending.casterId,
            cardRegistry = services.cardRegistry,
            targetFinder = targetFinder,
            storeCastTo = pending.storeCastTo,
            castTransformed = continuation.castTransformed,
            faceIndex = pending.faceIndex,
            castFused = pending.castFused,
            xValue = x,
        )
        return when (prep) {
            is CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NeedsTargets ->
                state.withPriority(pending.casterId).suspendForDecision(prep.question, pending)
            // X asks for more targets than there are (CR 601.2c): the cast can't be made.
            CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NoLegalTargets ->
                failCastFromCollection(state, pending, checkForMore)
            CastFromCollectionWithoutPayingCostExecutor.TargetPrep.NotNeeded ->
                castFromCollectionWithTargets(state, pending, emptyList(), null, checkForMore)
        }
    }

    /** The cast this frame is choosing targets for, as announced so far. */
    private fun CastFromCollectionTargetsContinuation.cast(
        targets: List<com.wingedsheep.engine.state.components.stack.ChosenTarget> = emptyList(),
        groupCounts: List<Int>? = null,
    ) = CastSpell(
        casterId, cardId, targets, faceIndex = faceIndex,
        castFused = castFused,
        useAlternativeCost = alternativeCostType != null,
        alternativeCostType = alternativeCostType,
        xValue = xValue,
        targetGroupCounts = groupCounts,
        askCostLeg = true,
    )

    /** Cast [continuation]'s card with [chosenTargets], or fall it back to its owning flow's zone if the cast can't initiate. */
    private fun castFromCollectionWithTargets(
        state: GameState,
        continuation: CastFromCollectionTargetsContinuation,
        chosenTargets: List<com.wingedsheep.engine.state.components.stack.ChosenTarget>,
        groupCounts: List<Int>?,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val stateForCast = state.copy(priorityPlayerId = continuation.casterId)
        val castResult = castSpellHandler.execute(
            stateForCast,
            continuation.cast(chosenTargets, groupCounts),
        )

        if (castResult.error != null) return failCastFromCollection(state, continuation, checkForMore)

        // A cast that pauses again (X, kicker, a mode) is published, or undone, once it is settled.
        if (castResult.pendingDecision != null) {
            return ExecutionResult.propagatePause(
                castResult.state.withFreeCastFinish(stateForCast, continuation), castResult.events
            )
        }
        return checkForMore(publishCast(castResult.state, continuation), castResult.events)
    }

    /**
     * The cast couldn't initiate (targets became illegal between selection and resolution, or an
     * announced X asks for more targets than exist). Revoke the unused free-cast grant and send
     * the card to the owning flow's fallback zone (discover → hand, cascade → bottom of library)
     * so it isn't stranded in exile; checkForMore keeps the rest of the trigger's resolution (e.g.
     * a discover follow-up frame) alive.
     */
    private fun failCastFromCollection(
        state: GameState,
        continuation: CastFromCollectionTargetsContinuation,
        checkForMore: CheckForMore
    ): ExecutionResult {
        var cleaned = CastFromCollectionWithoutPayingCostExecutor.revokeFreeCast(
            state, continuation.cardId, continuation.grantedPermissionId,
            stampedAlternativeManaCost = continuation.stampedAlternativeManaCost,
        )
        val fallbackEvents = mutableListOf<GameEvent>()
        when (continuation.onCastFailure) {
            FreeCastFallback.LEAVE -> {}
            FreeCastFallback.HAND -> {
                val moveResult = ZoneMovementUtils.moveCardToZone(services.zones, cleaned, continuation.cardId, Zone.HAND)
                if (moveResult.outcome is Outcome.Done) {
                    cleaned = moveResult.state
                    fallbackEvents.addAll(moveResult.events)
                }
            }
            FreeCastFallback.BOTTOM_OF_LIBRARY -> {
                fallbackEvents.addAll(
                    CascadeExecutor.bottomRandomize(
                        services.zones,
                        state = cleaned,
                        playerId = continuation.casterId,
                        cards = listOf(continuation.cardId)
                    ) { cleaned = it }
                )
            }
        }
        return checkForMore(cleaned, fallbackEvents)
    }

    /** Cast the picked card, with the search waiting beneath, or go on with the search. */
    fun resumeCastWhileSearching(
        state: GameState,
        continuation: CastWhileSearchingContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected a card to cast while searching")
        }
        val (gather, context, searcher, options, control) = continuation
        val chosen = response.selectedCards.firstOrNull()
        if (chosen == null || chosen !in options) {
            val result = services.effectExecutorRegistry.execute(
                LibrarySearchCasts.release(state, control), gather, LibrarySearchCasts.doneCasting(context, searcher)
            )
            if (result.outcome !is Outcome.Done) return result.toExecutionResult()
            return checkForMore(result.stateWithOutputsHandedOn(), result.events)
        }
        val waiting = state.pushContinuation(
            ResumeSearchAfterCastContinuation(gather, context, searcher, chosen, control)
        )
        val result = services.effectExecutorRegistry.execute(
            waiting, LibrarySearchCasts.CAST_ONE, LibrarySearchCasts.castContext(context, searcher, chosen)
        )
        if (result.outcome !is Outcome.Done) return result.toExecutionResult()
        return checkForMore(result.state, result.events)
    }

    /**
     * Resume a [CastAnyNumberFromCollectionContinuation] — one iteration of the
     * "cast any number of them for free" loop.
     *
     * The controller picked 0..1 cards from the still-castable set:
     *  - **0** → done; uncast cards stay in exile (no later-in-turn permission was granted).
     *  - **1** → cast it for free, then loop over the rest. Both steps run through
     *    [effectRunner]: it casts the single chosen card via
     *    [CastFromCollectionWithoutPayingCostEffect] (which handles target / X / mode pauses
     *    exactly as Cascade and Shiko do — and, going through `CastSpellHandler.execute`
     *    directly, ignores card-type timing) and then re-runs
     *    [CastAnyNumberFromCollectionWithoutPayingCostEffect] over the remaining cards. The
     *    program frame pre-pushed beneath the cast makes a paused cast auto-resume into the
     *    next loop iteration.
     *
     * The chosen card is keyed under a private collection name and the loop collection is
     * trimmed to the remainder, so each iteration's bookkeeping is self-contained.
     */
    fun resumeCastAnyNumberFromCollection(
        state: GameState,
        continuation: CastAnyNumberFromCollectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for free-cast loop")
        }

        val ctx = continuation.effectContext
        val collection = ctx.pipeline.storedCollections[continuation.from].orEmpty()
        val chosenId = response.selectedCards.firstOrNull()

        // Declined, or a stale / no-longer-offered pick: end the loop. Uncast cards remain
        // wherever they are; the "cast this way" record is handed to the step after the loop.
        if (chosenId == null || chosenId !in collection) {
            val recorded = continuation.storeCastTo?.let { key ->
                val castSoFar = CastAnyNumberFromCollectionWithoutPayingCostExecutor.castSoFarKey(key)
                mapOf(key to ctx.pipeline.storedCollections[castSoFar].orEmpty())
            }.orEmpty()
            return checkForMore(exposeCollectionsToNextFrame(state, recorded), emptyList())
        }

        val singleKey = "${continuation.from}\$next"
        val remaining = collection - chosenId
        val loopContext = ctx.copy(
            pipeline = ctx.pipeline.copy(
                storedCollections = ctx.pipeline.storedCollections +
                    (singleKey to listOf(chosenId)) +
                    (continuation.from to remaining)
            )
        )

        // Re-enter with the offered limits. Only the single-spell step knows if a cast started.
        val next = CastAnyNumberFromCollectionWithoutPayingCostEffect(
            from = continuation.from,
            payManaCost = continuation.payManaCost,
            maxCasts = continuation.maxCasts,
            maxTotalManaValue = continuation.maxTotalManaValue,
            playLands = continuation.playLands,
            insteadOfGraveyard = continuation.insteadOfGraveyard,
            storeCastTo = continuation.storeCastTo,
            fromLibrary = continuation.fromLibrary,
        )
        val playsLand = next.playLands &&
            CastAnyNumberFromCollectionWithoutPayingCostExecutor.isLand(state, chosenId)
        val play = if (playsLand) {
            PlayFromCollectionWithoutPayingCostEffect(from = singleKey)
        } else {
            CastFromCollectionWithoutPayingCostEffect(
                from = singleKey,
                payManaCost = next.payManaCost,
                insteadOfGraveyard = next.insteadOfGraveyard,
                storeCastTo = CastAnyNumberFromCollectionWithoutPayingCostExecutor.lastCastKey(next),
            )
        }
        val effects = listOf(play, next)
        val result = effectRunner.runBuilt(state, effects, loopContext)
        if (result.outcome is Outcome.Paused) return result.toExecutionResult()
        return checkForMore(result.stateWithOutputsHandedOn(), result.events.toList())
    }
}
