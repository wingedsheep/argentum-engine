package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.handlers.predicates.EnchantRestriction
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachmentMover
import com.wingedsheep.engine.handlers.effects.token.EnteringAttackDefenderChooser
import com.wingedsheep.engine.mechanics.combat.AttackedPermanents
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.handlers.recordGuessOrPile
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.MayLookAtInExileComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.player.PermanentsSacrificedThisTurnComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import kotlin.reflect.KClass

/**
 * Executor for MoveCollectionEffect.
 *
 * Reads cards from a named collection in [EffectContext.storedCollections]
 * and moves them to the specified destination zone.
 *
 * Cards are removed from their current zone (determined by looking at which zone
 * currently contains each card) and placed in the destination.
 */
class MoveCollectionExecutor(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val targetFinder: TargetFinder? = null
) : EffectExecutor<MoveCollectionEffect> {
    private val predicateEvaluator = zones.predicateEvaluator

    private val visibility = com.wingedsheep.engine.view.Visibility(cardRegistry, conditionEvaluator = predicateEvaluator.conditions)

    override val effectType: KClass<MoveCollectionEffect> = MoveCollectionEffect::class

    /** A completed move replaces its tracked result even when none of the candidates moved. */
    private fun MoveCollectionEffect.nothingMoved(state: GameState, events: List<GameEvent> = emptyList()): EffectResult {
        val result = EffectResult.success(state, events)
        val output = storeMovedAs ?: return result
        return result.copy(updatedCollections = mapOf(output to emptyList()))
    }

    override fun execute(
        state: GameState,
        effect: MoveCollectionEffect,
        context: EffectContext
    ): EffectResult {
        var context = context
        val stored = context.pipeline.storedCollections[effect.from]
            ?: return EffectResult.error(state, "No collection named '${effect.from}' in storedCollections")
        val unfiltered = stored.flatMap { context.objectReferences.meldedCards(it, state) ?: listOf(it) }.distinct()
        val allCards = if ((effect.destination as? CardDestination.ToZone)?.zone == Zone.EXILE) {
            unfiltered.filter { com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canBeExiled(state, it, context) }
        } else unfiltered

        // Optional per-card filter: only move cards matching it; the rest stay put. Lets a single
        // gathered pile be split by type across multiple MoveCollection steps.
        val cards = if (effect.filter != null) {
            val predicateContext = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = context.controllerId,
                sourceId = context.sourceId
            )
            allCards.filter { cardId ->
                predicateEvaluator.matches(state, state.projectedState, cardId, effect.filter!!, predicateContext)
            }
        } else {
            allCards
        }
        // "Spells and abilities your opponents control can't cause you to discard cards or sacrifice
        // permanents" (Tamiyo, Collector of Tales; Sigarda, Host of Herons): a protected player's
        // share of the discard stays in their hand, and of the sacrifice on the battlefield. Those
        // cards leave this collection too, so a later "the discarded / sacrificed" step sees only
        // what really moved — as do permanents that can't be sacrificed at all. A discard paid as a
        // cost is the payer's own act and passes through.
        val compelled = when (effect.moveType) {
            MoveType.Discard -> com.wingedsheep.sdk.scripting.CompelledAction.DISCARD.takeUnless { context.discardIsCost }
            MoveType.Sacrifice -> com.wingedsheep.sdk.scripting.CompelledAction.SACRIFICE
            else -> null
        }
        if (compelled != null && cards.isNotEmpty()) {
            val causeControllerId = context.effectControllerId ?: context.controllerId
            val byPlayer = if (compelled == com.wingedsheep.sdk.scripting.CompelledAction.DISCARD) {
                discardsByPlayer(state, cards, context.controllerId)
            } else {
                cards.groupBy { state.projectedState.getController(it) ?: context.controllerId }
            }
            val kept = byPlayer.filter { (playerId, _) ->
                !com.wingedsheep.engine.mechanics.CompelledActionImmunity.appliesTo(
                    state, playerId, causeControllerId, compelled, predicateEvaluator
                )
            }.values.flatten().filterTo(HashSet()) {
                // A permanent that "can't be sacrificed" (Zurgo, Thunder's Decree's Warrior tokens)
                // stays put, and out of the collection, as the targeted sacrifice leaves it.
                compelled != com.wingedsheep.sdk.scripting.CompelledAction.SACRIFICE ||
                    com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canBeSacrificed(state, it, context)
            }
            if (kept.size < cards.size) {
                val rest = stored.filter { it in kept || it !in cards }
                val result = execute(state, effect, context.copy(pipeline = context.pipeline.copy(
                    storedCollections = context.pipeline.storedCollections + (effect.from to rest)
                )))
                return result.copy(updatedCollections = mapOf(effect.from to rest) + result.updatedCollections)
            }
        }

        // Cards a controlled search found (Opposition Agent) are exiled instead of going where the
        // instruction says, and the player who controlled the search may play them. The rest of the
        // collection moves as written, without them — later steps can't see them in exile.
        val searchFound = LibrarySearchControl.foundCards(context.pipeline.storedCollections, cards)
        if (searchFound.isNotEmpty()) return exileSearchFound(state, effect, context, cards, searchFound)

        if (effect.moveType == MoveType.Discard) context = context.copy(discardCollectionName = effect.from)
        val destination = effect.destination
        // How many cards this moves is hidden when hidden cards decided the collection, or when
        // this step's own filter reads cards some player can't see (#3340). Then the order question
        // for cards put on a library is asked for any number of them, none included, since whether
        // it is asked would otherwise tell every player that number.
        // Cards every player can see (revealed on the way, as Vendilion Clique's pick is) make
        // their own count public.
        val countHidden = (HiddenPools.isHidden(context.pipeline.storedCollections, effect.from) ||
            (effect.filter != null && HiddenPools.hiddenOwners(state, allCards, visibility, context.pipeline.storedCollections).isNotEmpty())) &&
            (cards.isEmpty() || HiddenPools.hiddenOwners(state, cards, visibility, context.pipeline.storedCollections).isNotEmpty())
        if (cards.isEmpty()) {
            if (countHidden && destination is CardDestination.ToZone && destination.zone == Zone.LIBRARY &&
                destination.placement != ZonePlacement.Shuffled &&
                (effect.order == CardOrder.ControllerChooses || effect.order == CardOrder.OwnerChooses)
            ) {
                val destPlayerId = resolvePlayer(destination.player, context, state)
                    ?: return effect.nothingMoved(state)
                val chooserId = if (effect.order == CardOrder.OwnerChooses) destPlayerId else context.controllerId
                return pauseForOrderDecision(state, context, emptyList(), Zone.LIBRARY, destPlayerId, destination.placement, chooserId, effect.revealed, effect.storeMovedAs)
            }
            // Nothing to move, but for library shuffles we still shuffle (e.g., ShuffleGraveyardIntoLibrary
            // shuffles even when the graveyard is empty, per the card's rules text).
            if (destination is CardDestination.ToZone &&
                destination.zone == Zone.LIBRARY &&
                destination.placement == ZonePlacement.Shuffled) {
                val destPlayerId = resolvePlayer(destination.player, context, state)
                if (destPlayerId != null) {
                    val destZoneKey = ZoneKey(destPlayerId, Zone.LIBRARY)
                    // Strip reveals before shuffling, as the non-empty path below does
                    val cleared = LibraryRevealUtils.clearLibraryReveals(state, destPlayerId)
                    val (shuffledLibrary, shuffledState) = cleared.nextRandom { shuffle(cleared.getZone(destZoneKey)) }
                    val newState = shuffledState.reorderZone(destZoneKey, shuffledLibrary)
                    return effect.nothingMoved(newState, listOf(LibraryShuffledEvent(destPlayerId, causeControllerId = context.effectControllerId ?: context.controllerId)))
                }
            }
            return effect.nothingMoved(state)
        }
        // Nobody is there to control what would enter: the target player became illegal (CR 608.2b).
        if (destination is CardDestination.ToZone && destination.zone == Zone.BATTLEFIELD &&
            !effect.underOwnersControl && resolvePlayer(destination.player, context, state) == null
        ) return effect.nothingMoved(state)

        if (effect.moveType == MoveType.Discard && (!context.discardIsCost || context.discardCostCausedBy != null) &&
            destination is CardDestination.ToZone && destination.zone == Zone.GRAVEYARD) {
            val playerId = resolvePlayer(destination.player, context, state) ?: context.controllerId
            // A collection spanning several hands ("players discard … the same way", Balance) is
            // one simultaneous discard by each of those players, so each discarder answers their
            // own discard-destination choices.
            for ((discarderId, discarded) in discardsByPlayer(state, cards, playerId)) {
                com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.prepare(
                    state, effect, context, discarded, discarderId, zones
                )?.let { return it }
            }
        }

        if (effect.faceDown == null) {
            var entrants = cards.filter { id ->
                when (destination) {
                    is CardDestination.ToZone -> destination.zone == Zone.BATTLEFIELD
                    is CardDestination.ToZoneExiledFrom -> originZoneOf(state, id, destination.fallback) == Zone.BATTLEFIELD
                }
            }.associateWith { id ->
                val owner = state.getEntity(id)?.get<OwnerComponent>()?.playerId
                    ?: state.getEntity(id)?.get<CardComponent>()?.ownerId ?: context.controllerId
                val wouldBe = if (effect.underOwnersControl) owner else when (destination) {
                    is CardDestination.ToZone -> resolvePlayer(destination.player, context, state) ?: context.controllerId
                    is CardDestination.ToZoneExiledFrom -> context.controllerId
                }
                // "If a creature would enter under an opponent's control, it enters under your
                // control instead" (Gather Specimens) comes before every entry question below, so
                // they're asked of the player it really enters under; the move re-resolves it.
                com.wingedsheep.engine.handlers.effects.EntryControllerRedirects.resolveCard(
                    state, id, wouldBe, cardRegistry, predicateEvaluator,
                    entersWith = effect.entersWith,
                )
            }
            com.wingedsheep.engine.handlers.effects.copy.EffectCopyEntry.prepare(
                state, effect, context, entrants, cardRegistry, predicateEvaluator
            )?.let { return it }
            // Sent elsewhere instead (Containment Priest's exile), judged after any entry copy
            // (CR 616.1c): such a card never enters, so it asks none of the questions below; the
            // move itself applies the redirect. One simultaneous entry, so read off this board.
            entrants = entrants.filterNot { (id, controller) ->
                ZoneMovementUtils.entryRedirected(
                    state, id, state.logicalZone(id)?.zoneType, controller, context.entryCopies[id],
                    cardRegistry, predicateEvaluator, effect.entersWith
                )
            }
            // "If this would enter, you may [pay] instead" (EntersOnlyIfPaid) — asked once each entry
            // copy is settled (CR 614.12), since it decides whether each card enters at all.
            com.wingedsheep.engine.handlers.effects.EffectEntryPayments.prepare(
                state, effect, context, entrants, cardRegistry, predicateEvaluator,
                entersTapped = (destination as? CardDestination.ToZone)?.placement
                    .let { it == ZonePlacement.Tapped || it == ZonePlacement.TappedAndAttacking },
            )?.let { return it }
            if (targetFinder != null) {
                val prepared = com.wingedsheep.engine.handlers.effects.copy.CopyAuraEntry.prepare(
                    state, effect, context, entrants, cardRegistry, targetFinder, predicateEvaluator)
                prepared.pause?.let { return it }
                context = prepared.context
            }
            com.wingedsheep.engine.handlers.effects.EffectEntryChoices.prepare(
                state, effect, context, entrants, cardRegistry, predicateEvaluator
            )?.let { return it }
        }

        // CR 508.4: a bare "tapped and attacking" lets the controller choose each card's defender.
        // Every answer is collected before anything moves, like attacking tokens.
        var chosenDefenders: List<EntityId?>? = null
        if (effect.attackDefender == EnteringAttackDefender.CONTROLLER_CHOOSES &&
            destination is CardDestination.ToZone && destination.zone == Zone.BATTLEFIELD
        ) {
            val attackController = resolvePlayer(destination.player, context, state) ?: context.controllerId
            val attackedPlayer = effect.attackedPlayer?.let { context.resolvePlayerTarget(it, state) }
            chosenDefenders = EnteringAttackDefenderChooser.defenders(
                state, context, attackController, cards.size, restrictTo = attackedPlayer
            )
                ?: return EnteringAttackDefenderChooser.pause(
                    state, effect, context, attackController, count = cards.size,
                    tokenName = state.getEntity(cards[context.entryAttackDefenders.size])
                        ?.get<CardComponent>()?.name ?: "that card",
                    restrictTo = attackedPlayer,
                )
        }

        val attachTo = effect.attachTo
        if (attachTo != null && destination is CardDestination.ToZone && destination.zone == Zone.BATTLEFIELD) {
            return withDepartedPermanents(state, moveAttachmentsAttachedTo(state, context, cards, destination, attachTo, effect), cards)
        }

        var result = when (destination) {
            is CardDestination.ToZone ->
                moveToZone(state, context, cards, destination, effect.order, effect.revealed, effect.moveType, effect.faceDown, effect.noRegenerate, effect.storeMovedAs, effect.underOwnersControl, effect.revealToSelf, fromCollection = effect.from, entryCounterType = effect.addCounterType, countHidden = countHidden, entersWith = effect.entersWith, tappedIf = effect.tappedIf)
            is CardDestination.ToZoneExiledFrom ->
                moveToZonesExiledFrom(state, context, cards, destination, effect)
        }
        if (effect.asPile && result.events.any { it is ZoneChangeEvent && it.entityId in cards }) {
            result = result.copy(state = result.state.recordGuessOrPile(context))
        }
        val milledCandidates = context.pipeline.storedCollections[
            com.wingedsheep.engine.handlers.PipelineState.milledKey(effect.from)
        ].orEmpty()
        if (milledCandidates.isNotEmpty() && result.outcome is Outcome.Done) {
            val (trackedState, milledEvent) = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
                .trackMill(result.state, result.events, milledCandidates)
            if (milledEvent != null) result = result.copy(state = trackedState, events = result.events + milledEvent)
        }
        if (chosenDefenders != null && result.outcome is Outcome.Done) {
            result = result.copy(state = settleChosenDefenders(result.state, cards, chosenDefenders))
        }
        val arrivedCards = (cards + result.events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.meldedPermanent?.entityId in cards }.map { it.entityId }).distinct()
        if (effect.linkToSource && result.outcome is Outcome.Done) {
            result = linkCardsToSource(result, context, arrivedCards)
        }
        if (effect.unlinkFromSource && result.outcome is Outcome.Done) {
            result = unlinkCardsFromSource(result, context, cards)
        }
        val counterType = effect.addCounterType
        if (counterType != null && result.outcome is Outcome.Done) {
            var newState = result.state
            val counterEvents = mutableListOf<GameEvent>()
            for (cardId in arrivedCards) {
                if (newState.getEntity(cardId) == null || cardId in newState.getBattlefield()) continue
                // Only annotate a card that actually arrived in the requested nonbattlefield zone.
                val expectedZone = when (destination) {
                    is CardDestination.ToZone -> destination.zone
                    is CardDestination.ToZoneExiledFrom -> originZoneOf(state, cardId, destination.fallback)
                }
                if (expectedZone == Zone.BATTLEFIELD || newState.zones.none { (key, ids) ->
                        key.zoneType == expectedZone && cardId in ids
                    }) continue
                newState = newState.updateEntity(cardId) { c ->
                    val existing = c.get<CountersComponent>() ?: CountersComponent()
                    c.with(existing.withAdded(counterType, 1))
                }
                counterEvents.add(CountersAddedEvent(cardId, counterType, 1,
                    newState.getEntity(cardId)?.get<CardComponent>()?.name.orEmpty()))
            }
            result = result.copy(state = newState, events = result.events + counterEvents)
        }
        if (effect.faceDown != null && result.outcome is Outcome.Done) {
            var exiled = arrivedCards
            if (effect.order == CardOrder.Random) {
                // "In a face-down pile, and shuffle that pile" (Parallel Thoughts).
                val moved = result
                val pile = arrivedCards.filter { FaceDownPileShuffle.isHiddenFaceDown(moved.state, it) }
                if (pile.size > 1) {
                    val stored = context.pipeline.storedCollections + moved.updatedCollections
                    val shuffled = FaceDownPileShuffle.shuffle(moved.state, pile, stored)
                    result = moved.copy(
                        state = shuffled.state,
                        updatedCollections = moved.updatedCollections + shuffled.rewritten,
                    )
                    exiled = shuffled.pile
                }
            }
            result = grantLooksAtInExile(result, context, exiled, effect)
        }
        val marksBattlefieldEntries = when (destination) {
            is CardDestination.ToZone -> destination.zone == Zone.BATTLEFIELD
            // Per-card destination: markEnteredViaSourceAbility already skips cards that didn't
            // land on the battlefield, so let it inspect the whole set.
            is CardDestination.ToZoneExiledFrom -> true
        }
        if (effect.markEnteredViaSourceAbility && marksBattlefieldEntries && result.outcome is Outcome.Done) {
            result = markEnteredViaSourceAbility(result, context, cards)
        }
        return withDepartedPermanents(state, result, cards)
    }

    private fun exileSearchFound(
        state: GameState,
        effect: MoveCollectionEffect,
        context: EffectContext,
        cards: List<EntityId>,
        found: Map<EntityId, EntityId>,
    ): EffectResult {
        var newState = state
        val events = mutableListOf<GameEvent>()
        for ((owner, owned) in found.keys.groupBy { ownerOf(state, it) ?: context.controllerId }) {
            val exiled = moveCardsToZone(
                newState, context, owned, CardDestination.ToZone(Zone.EXILE), owner, revealed = effect.revealed
            )
            if (exiled.outcome !is Outcome.Done) return exiled
            newState = exiled.state
            events += exiled.events
        }
        for ((controller, granted) in found.entries.groupBy({ it.value }, { it.key })) {
            newState = LibrarySearchControl.grantPlay(newState, granted, controller, context.sourceId)
        }
        // Found cards are gone from every collection, so no later step can see them in exile — not
        // this collection, not an alias of it, not a controlled-search pool.
        val stripped = context.pipeline.storedCollections
            .filterValues { pool -> pool.any { it in found } }
            .mapValues { (_, pool) -> pool.filter { it !in found } }
        val rest = cards.filter { it !in found }
        if (rest.isEmpty()) {
            return EffectResult.success(newState, events).copy(
                updatedCollections = stripped + listOfNotNull(effect.storeMovedAs).associateWith { emptyList() }
            )
        }
        val restResult = execute(
            newState, effect.copy(filter = null),
            context.copy(pipeline = context.pipeline.copy(
                storedCollections = context.pipeline.storedCollections + stripped + (effect.from to rest)
            ))
        )
        return restResult.copy(events = events + restResult.events, updatedCollections = stripped + restResult.updatedCollections)
    }

    private fun ownerOf(state: GameState, cardId: EntityId): EntityId? =
        state.getEntity(cardId)?.get<OwnerComponent>()?.playerId ?: state.getEntity(cardId)?.get<CardComponent>()?.ownerId

    /**
     * Point each card that entered attacking at the defender its controller chose for it (CR 508.4).
     * A card with no legal defender, or that isn't a creature on the battlefield, isn't attacking
     * (CR 506.3b–c).
     */
    private fun settleChosenDefenders(state: GameState, cards: List<EntityId>, defenders: List<EntityId?>): GameState {
        var newState = state
        for ((index, cardId) in cards.withIndex()) {
            if (cardId !in newState.getBattlefield()) continue
            val defender = defenders.getOrNull(index)
            // CR 506.3b: entering under a player who isn't attacking (an entry Gather Specimens
            // redirected), it enters but is never attacking.
            val enteredUnder = newState.projectedState.getController(cardId)
            newState = if (defender == null || !newState.projectedState.isCreature(cardId) ||
                (enteredUnder != null && !CombatDefenders.isAttackingPlayer(newState, enteredUnder))
            ) {
                newState.updateEntity(cardId) { it.without<AttackingComponent>() }
            } else {
                AttackedPermanents.markAttacked(
                    newState.updateEntity(cardId) {
                        it.with(CombatDefenders.attackAt(newState, defender))
                    },
                    defender,
                )
            }
        }
        return newState
    }

    /**
     * Publish the last-known snapshot of every card in [cards] this move took off the battlefield
     * ([EffectResult.updatedDepartedPermanents], CR 608.2h) — the very capture the zone transition
     * stamped on the card ([com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent]
     * and `ZoneChangeEvent.lastKnown`), so a token, an animated land or a stolen permanent is
     * remembered as it last existed there. Applied once to each of [execute]'s moving return paths
     * (the attach-to-host path and the general one), after every branch has run, so the Aura,
     * per-origin-zone and look-in-exile branches don't each have to carry it.
     */
    private fun withDepartedPermanents(before: GameState, result: EffectResult, cards: List<EntityId>): EffectResult {
        val battlefieldBefore = before.getBattlefield()
        val departed = cards.mapNotNull { cardId ->
            if (cardId !in battlefieldBefore || cardId in result.state.getBattlefield()) return@mapNotNull null
            result.state.getEntity(cardId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent>()
                ?.snapshot
        }
        return if (departed.isEmpty()) result else result.copy(updatedDepartedPermanents = departed)
    }

    /**
     * [MoveCollectionEffect.attachTo]: every Aura, Equipment and Fortification card in [cards]
     * enters the battlefield attached to the named host — no enchant choice, the effect specifies
     * it (CR 303.4f). The host may be a player, for an "Enchant player" Aura. Legality is
     * [AttachmentMover.couldAttachCard]'s. An Aura the host can't
     * legally carry, or every Aura when the host has left the battlefield, stays where it is
     * (CR 303.4i); an Equipment or Fortification that can't be attached instead enters unattached
     * (CR 301.5e), with the rest of the collection, which moves through the ordinary path.
     */
    private fun moveAttachmentsAttachedTo(
        state: GameState,
        context: EffectContext,
        cards: List<EntityId>,
        destination: CardDestination.ToZone,
        attachTo: com.wingedsheep.sdk.scripting.targets.EffectTarget,
        effect: MoveCollectionEffect
    ): EffectResult {
        // The host is a permanent, or a player for an "Enchant player" Aura (a Curse put onto the
        // battlefield attached to a player, Curse of Misfortunes). A player who has left the game is
        // no host, just as a permanent that left the battlefield isn't.
        fun hostPresent(s: GameState, id: EntityId) = id in s.getBattlefield() || id in s.activePlayers
        val hostId = context.resolveTarget(attachTo, state)?.takeIf { hostPresent(state, it) }
        val defaultControllerId = resolvePlayer(destination.player, context, state) ?: context.controllerId
        fun controllerOf(cardId: EntityId, card: CardComponent): EntityId = if (effect.underOwnersControl) {
            state.getEntity(cardId)?.get<OwnerComponent>()?.playerId ?: card.ownerId ?: defaultControllerId
        } else defaultControllerId
        fun cardOf(cardId: EntityId): CardComponent? =
            if (context.entryCopies[cardId]?.copiedCard != null) null else state.getEntity(cardId)?.get<CardComponent>()
        // Every card is judged against the battlefield as it was before this one simultaneous
        // entry, not against the attachments that land ahead of it in the loop below. An Aura
        // that couldn't be attached stays in its zone (CR 303.4i); an Equipment or Fortification
        // enters unattached (CR 301.5e, and 301.6 for Fortifications), joining the ordinary move.
        val attachable = cards.filter { cardId ->
            val card = cardOf(cardId) ?: return@filter false
            hostId != null && (card.typeLine.isAura || card.typeLine.isEquipment || card.typeLine.isFortification) &&
                AttachmentMover.couldAttachCard(
                    state, predicateEvaluator, cardRegistry, cardId, card, hostId, controllerOf(cardId, card)
                )
        }
        val attaching = attachable.toSet()
        val others = cards.filter { it !in attaching && cardOf(it)?.typeLine?.isAura != true }.toMutableList()
        var newState = state
        val events = mutableListOf<GameEvent>()
        val moved = mutableListOf<EntityId>()
        if (hostId != null) {
            for (cardId in attachable) {
                val card = newState.getEntity(cardId)?.get<CardComponent>() ?: continue
                val controllerId = controllerOf(cardId, card)
                // The host can leave mid-loop (an earlier entrant's replacement effect); the rest
                // then behave as if it were already gone.
                if (!hostPresent(newState, hostId)) {
                    if (!card.typeLine.isAura) others.add(cardId)
                    continue
                }
                val (afterMove, moveEvents) = moveAuraToBattlefield(newState, cardId, hostId, controllerId, effect.addCounterType, context, state)
                newState = afterMove
                events.addAll(moveEvents)
                if (cardId in newState.getBattlefield()) moved.add(cardId)
            }
        }
        val storeMovedAs = effect.storeMovedAs
        if (others.isEmpty()) {
            val collections = if (storeMovedAs != null) mapOf(storeMovedAs to moved.toList()) else emptyMap()
            return EffectResult.success(newState, events).copy(updatedCollections = collections)
        }
        val rest = moveToZone(
            newState, context, others, destination, effect.order, effect.revealed, effect.moveType,
            effect.faceDown, effect.noRegenerate, storeMovedAs, effect.underOwnersControl, effect.revealToSelf,
            entryCounterType = effect.addCounterType, replacementSourceState = state,
            entersWith = effect.entersWith, tappedIf = effect.tappedIf
        )
        val collections = if (storeMovedAs != null) {
            rest.updatedCollections + (storeMovedAs to (moved + (rest.updatedCollections[storeMovedAs] ?: emptyList())))
        } else rest.updatedCollections
        return rest.copy(events = events + rest.events, updatedCollections = collections)
    }

    /**
     * Stamp the look grants ([MayLookAtInExileComponent]) on every card this move actually landed
     * face down in exile. Two ways a player gets one:
     *
     * - "You may look at that card for as long as it remains exiled"
     *   ([MoveCollectionEffect.lookableInExile]) — the effect's controller.
     * - The effect instructed a player to look at the card and then exiled it face down — that
     *   player may keep looking (CR 406.3). A pile shuffled on the way has new ids, which nobody
     *   looked at.
     *
     * Both halves of the zone guard matter. A card that never reached exile — a move that was
     * replaced, or a collection holding a card already gone — must not carry a grant keyed to a
     * zone it isn't in. And a card that reached exile *face up* needs no grant: it is public
     * information already, so stamping one would only make the component lie about why the card
     * is visible.
     */
    private fun grantLooksAtInExile(
        result: EffectResult,
        context: EffectContext,
        cards: List<EntityId>,
        effect: MoveCollectionEffect,
    ): EffectResult {
        val stored = context.pipeline.storedCollections
        var newState = result.state
        for (cardId in cards) {
            val container = newState.getEntity(cardId) ?: continue
            if (!container.has<FaceDownComponent>()) continue
            val inExile = newState.turnOrder.any { pid -> cardId in newState.getZone(ZoneKey(pid, Zone.EXILE)) }
            if (!inExile) continue
            val lookers = newState.turnOrder.filter { playerId ->
                (effect.lookableInExile && playerId == context.controllerId) ||
                    cardId in stored[PipelineState.lookedAtKey(playerId)].orEmpty()
            }
            if (lookers.isEmpty()) continue
            newState = newState.updateEntity(cardId) { c ->
                val existing = c.get<MayLookAtInExileComponent>()?.playerIds.orEmpty()
                c.with(MayLookAtInExileComponent(existing + lookers))
            }
        }
        return result.copy(state = newState)
    }

    /**
     * Send each card back to the zone recorded on its
     * [com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent] — CR 610.3's
     * "return the object to its previous zone" for an exile-until whose exile half spanned several
     * zones.
     *
     * Cards are grouped by destination zone and each group is handed to the ordinary
     * [moveToZone] path, so aura-target selection, owner routing, library placement, reveals and
     * events all behave exactly as they do for a fixed [CardDestination.ToZone].
     *
     * The per-group [CardDestination.ToZone] is rebuilt with **only** the zone: no `player`, no
     * `placement`. That is load-bearing rather than an oversight — owner routing for a
     * non-battlefield zone comes from the zone transition itself (it routes to the card's owner),
     * and the battlefield case comes from `underOwnersControl` (CR 610.3c). One consequence worth
     * knowing: a card that was exiled from the *middle* of a library comes back at
     * `ZonePlacement.Default`, not at the index it left from. CR 610.3 names only "its previous
     * zone" and fixes no position, so that is legal, but it is not a round trip.
     *
     * **Group order matters.** `moveToZone` can pause for player input, and a pause abandons the
     * groups that haven't run yet. Only two destinations can pause: a library group under
     * [CardOrder.ControllerChooses] (the reorder decision) and a battlefield group containing an
     * Aura (its enchant target, CR 303.4f). Those two are therefore ordered last — every zone that
     * cannot pause runs first. With the shipped `Effects.ReturnLinkedExileToZoneExiledFrom` facade
     * (which uses [CardOrder.Preserve]) only the battlefield group can pause, so nothing is ever
     * stranded; a caller that opts into `ControllerChooses` *and* returns cards to both a library
     * and the battlefield could strand the battlefield group behind the library prompt.
     * TODO: resume the remaining groups from the continuation instead of abandoning them, so that
     *  combination stops being a hazard a caller has to know about.
     *
     * A card whose origin zone wasn't recorded, or was a zone an object can't be returned to
     * (the stack), falls back to [CardDestination.ToZoneExiledFrom.fallback]. A card recorded as
     * exiled *from exile* (CR 406.7) is left exactly where it is — see [originZoneOf].
     */
    private fun moveToZonesExiledFrom(
        state: GameState,
        context: EffectContext,
        cards: List<EntityId>,
        destination: CardDestination.ToZoneExiledFrom,
        effect: MoveCollectionEffect
    ): EffectResult {
        val byZone = cards.groupBy { cardId -> originZoneOf(state, cardId, destination.fallback) }
            // An object exiled from exile (CR 406.7) never changed zones, so "return it to its
            // previous zone" leaves it in exile. Skip the group outright rather than running an
            // exile → exile transition, which would emit a spurious ZoneChangeEvent and strip the
            // face-down / suspend / madness / paradigm markers off a card that went nowhere.
            .filterKeys { it != Zone.EXILE }
        if (byZone.isEmpty()) return effect.nothingMoved(state)
        // Zones that cannot pause first; library then battlefield last (see the doc comment).
        val orderedZones = byZone.keys.sortedBy { zone ->
            when (zone) {
                Zone.LIBRARY -> 1
                Zone.BATTLEFIELD -> 2
                else -> 0
            }
        }

        var runningState = state
        val events = mutableListOf<GameEvent>()
        val collections = mutableMapOf<String, List<EntityId>>()

        for (zone in orderedZones) {
            val group = byZone.getValue(zone)
            val groupResult = moveToZone(
                runningState, context, group,
                CardDestination.ToZone(zone),
                effect.order, effect.revealed, effect.moveType, effect.faceDown,
                effect.noRegenerate, effect.storeMovedAs, effect.underOwnersControl, effect.revealToSelf,
                entryCounterType = effect.addCounterType, entersWith = effect.entersWith
            )
            runningState = groupResult.state
            events.addAll(groupResult.events)
            groupResult.updatedCollections.forEach { (key, ids) ->
                collections[key] = (collections[key] ?: emptyList()) + ids
            }
            if (groupResult.outcome !is Outcome.Done || groupResult.pendingDecision != null) {
                return groupResult.copy(
                    state = runningState,
                    events = events,
                    updatedCollections = collections
                )
            }
        }

        return EffectResult.success(runningState, events).copy(updatedCollections = collections)
    }

    /**
     * The zone [cardId] was exiled from, or [fallback] when nothing usable was recorded.
     *
     * Two recorded values are not returned as-is:
     *  - **`STACK`** takes [fallback]. A spell lifted off the stack and exiled has no stack object
     *    to go back to (CR 400.7 — it would be a new object, and the stack only holds spells and
     *    abilities that were *put* there).
     *  - **`EXILE`** is returned unchanged, and the caller ([moveToZonesExiledFrom]) drops that
     *    group: an object exiled from exile (CR 406.7) "doesn't change zones", so its previous
     *    zone *is* exile and the CR 610.3 return is a no-op.
     *
     * Every other `Zone` member — battlefield, hand, graveyard, library, command, sideboard — is
     * passed straight through, so this is a two-value exclusion list, not an allowlist.
     */
    private fun originZoneOf(state: GameState, cardId: EntityId, fallback: Zone): Zone {
        val recorded = state.getEntity(cardId)
            ?.get<com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent>()
            ?.zone
            ?: return fallback
        return if (recorded == Zone.STACK) fallback else recorded
    }

    /**
     * Stamp each card that just landed on the battlefield with an
     * [com.wingedsheep.engine.state.components.battlefield.EnteredViaAbilityComponent]
     * referencing the resolving ability's source permanent. Used by anti-loop guards
     * like Kodama of the East Tree's "if it wasn't put onto the battlefield with this
     * ability" intervening-if. Cards that ended up off the battlefield (e.g., redirected
     * by a replacement effect) are skipped — the component would not apply to them.
     */
    private fun markEnteredViaSourceAbility(
        result: EffectResult,
        context: EffectContext,
        cards: List<EntityId>
    ): EffectResult {
        val sourceId = context.sourceId ?: return result
        var newState = result.state
        for (cardId in cards) {
            val zone = findCurrentZone(newState, cardId, newState.getEntity(cardId)?.get<CardComponent>()?.ownerId ?: continue)
            if (zone != Zone.BATTLEFIELD) continue
            newState = newState.updateEntity(cardId) { c ->
                c.with(com.wingedsheep.engine.state.components.battlefield.EnteredViaAbilityComponent(sourceId))
            }
        }
        return result.copy(state = newState)
    }

    /**
     * Store the moved card IDs on the source permanent's LinkedExileComponent.
     * Used by Parallel Thoughts and similar cards that need to track exiled cards.
     */
    private fun linkCardsToSource(
        result: EffectResult,
        context: EffectContext,
        cards: List<EntityId>
    ): EffectResult {
        return result.copy(state = com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileLookup
            .link(result.state, context, cards))
    }

    /**
     * Remove the moved card IDs from the source permanent's LinkedExileComponent.
     * Inverse of [linkCardsToSource] — used when taking cards from a linked exile pile.
     */
    private fun unlinkCardsFromSource(
        result: EffectResult,
        context: EffectContext,
        cards: List<EntityId>
    ): EffectResult {
        val sourceId = context.sourceId ?: return result
        var newState = result.state
        val sourceContainer = newState.getEntity(sourceId) ?: return result
        val existingLinked = sourceContainer.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>() ?: return result
        val movedSet = cards.toSet()
        val remaining = existingLinked.exiledIds.filter { it !in movedSet }
        newState = newState.updateEntity(sourceId) { c ->
            c.with(com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent(remaining))
        }
        return result.copy(state = newState)
    }

    private fun moveToZone(
        state: GameState,
        context: EffectContext,
        cards: List<EntityId>,
        destination: CardDestination.ToZone,
        order: CardOrder,
        revealed: Boolean = false,
        moveType: MoveType = MoveType.Default,
        faceDown: FaceDownMode? = null,
        noRegenerate: Boolean = false,
        storeMovedAs: String? = null,
        underOwnersControl: Boolean = false,
        revealToSelf: Boolean = true,
        fromCollection: String? = null,
        entryCounterType: com.wingedsheep.sdk.core.CounterType? = null,
        replacementSourceState: GameState? = null,
        countHidden: Boolean = false,
        entersWith: EntersWithCharacteristics? = null,
        tappedIf: com.wingedsheep.sdk.scripting.GameObjectFilter? = null
    ): EffectResult {
        // Off the battlefield every card goes to its owner's zone, whoever the destination names.
        val destPlayerId = resolvePlayer(destination.player, context, state) ?: context.controllerId

        val destZone = destination.zone

        // ControllerChooses ordering: pause for player to see/reorder cards going to library
        if ((order == CardOrder.ControllerChooses || order == CardOrder.OwnerChooses) && destZone == Zone.LIBRARY) {
            val isBottom = destination.placement == ZonePlacement.Bottom
            val chooserId = if (order == CardOrder.OwnerChooses) destPlayerId else context.controllerId
            // One card has no order to choose. The prompt still runs where it is the player's only
            // *look* at the card ("look at the top card of your library", lookAtTopAndReorder), and
            // is skipped only when a selection in this same pipeline just displayed it to the
            // chooser (scry 1 / surveil 1 keeping it on top), or when it is a permanent still on
            // the battlefield — public until it lands (Aetherspouts putting one attacker on
            // top). Skipping therefore never hides
            // anything the chooser wouldn't otherwise see. Two or more cards are always asked
            // about, even copies of one card: every seat sees whether a question is pending but
            // not which cards are going back, so skipping for copies would tell the other players
            // what the library holds (#3340). When hidden cards decided how many cards go back
            // ([countHidden]), even one card is asked about: skipping at one and asking at two
            // would tell the other players the count.
            val shown = fromCollection?.let {
                context.pipeline.storedCollections[
                    com.wingedsheep.engine.handlers.PipelineState.shownKey(it, chooserId)
                ]
            }.orEmpty()
            val noOrderToChoose = cards.size == 1
            val alreadySeen = cards.isNotEmpty() &&
                cards.all { it in shown || it in state.getBattlefield() }
            if (countHidden || ((!isBottom || cards.size > 1) && !(alreadySeen && noOrderToChoose))) {
                return pauseForOrderDecision(state, context, cards, destZone, destPlayerId, destination.placement, chooserId, revealed, storeMovedAs)
            }
        }

        // Random ordering: shuffle the cards before placing them (player has no knowledge of order)
        val (orderedCards, stateForMove) = if (order == CardOrder.Random) {
            state.nextRandom { shuffle(cards) }
        } else {
            cards to state
        }

        val result = moveCardsToZone(stateForMove, context, orderedCards, destination, destPlayerId, revealed, moveType, faceDown, noRegenerate, storeMovedAs, underOwnersControl, revealToSelf, entryCounterType, replacementSourceState, entersWith, tappedIf)

        // Random library placement: the mover doesn't know where the cards landed, so strip
        // their reveal markers. moveCardsToZone marks moved cards as revealed to the controller
        // (so the UI can show "you know this card"), but random ordering invalidates that.
        //
        // Note: this is intentionally per-card, *not* full-library — unlike ZonePlacement.Shuffled
        // which calls LibraryRevealUtils.clearLibraryReveals() to wipe the whole library. Random
        // bottom-placement only obscures the cards being moved; any other cards in the library
        // whose positions the player legitimately knows (e.g. from a prior Brainstorm) stay revealed.
        if (order == CardOrder.Random && destination.zone == Zone.LIBRARY && result.outcome is Outcome.Done) {
            return result.copy(state = LibraryRevealUtils.clearReveals(result.state, orderedCards))
        }

        return result
    }

    /**
     * Pause execution and present a ReorderLibraryDecision so the player
     * can choose the order of multiple cards going to the top of a library.
     */
    private fun pauseForOrderDecision(
        state: GameState,
        context: EffectContext,
        cards: List<EntityId>,
        destZone: Zone,
        destPlayerId: EntityId,
        placement: ZonePlacement = ZonePlacement.Top,
        playerId: EntityId = context.controllerId,
        revealed: Boolean = false,
        storeMovedAs: String? = null
    ): EffectResult {

        // Build card info map for the UI
        val cardInfoMap = cards.associateWith { cardId ->
            val container = state.getEntity(cardId)
            val cardComponent = container?.get<CardComponent>()
            SearchCardInfo(
                name = cardComponent?.name ?: "Unknown",
                manaCost = cardComponent?.manaCost?.toString() ?: "",
                typeLine = cardComponent?.typeLine?.toString() ?: "",
                imageUri = null
            )
        }

        val sourceName = context.sourceId?.let { sourceId ->
            state.getEntity(sourceId)?.get<CardComponent>()?.name
        }

        val isOwnLibrary = destPlayerId == playerId
        val libraryOwner = if (isOwnLibrary) "your" else "their"
        // Permanents headed for a library (Aetherspouts) aren't "the top cards" yet.
        val fromBattlefield = cards.isNotEmpty() && cards.all { it in state.getBattlefield() }
        val promptText = when {
            fromBattlefield -> {
                val end = if (placement == ZonePlacement.Bottom) "bottom" else "top"
                "Put these permanents on the $end of $libraryOwner library in any order."
            }
            else -> when (placement) {
                ZonePlacement.Bottom -> "Put the revealed cards on the bottom of $libraryOwner library in any order."
                else -> if (cards.size == 1) "Look at the top card of $libraryOwner library."
                    else "Put these ${cards.size} cards on top of $libraryOwner library in any order."
            }
        }

        val decision = { decisionId: String -> ReorderLibraryDecision(
            id = decisionId,
            playerId = playerId,
            prompt = promptText,
            context = DecisionContext(
                sourceId = context.sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            cards = cards,
            cardInfo = cardInfoMap
        ) }

        val continuation = MoveCollectionOrderContinuation(
            playerId = playerId,
            sourceId = context.sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            cards = cards,
            destinationZone = destZone,
            destinationPlayerId = destPlayerId,
            placement = placement,
            revealed = revealed,
            storeMovedAs = storeMovedAs,
            effectContext = context
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }

    /**
     * The move [pauseForOrderDecision] paused, with [orderedCards] now in the order they go in (first
     * on top). It is the same zone move as one nobody had to order: a commander's owner may put it into
     * the command zone instead (CR 903.9b), and a permanent leaves as it was before the event.
     */
    internal fun moveInChosenOrder(
        state: GameState,
        continuation: MoveCollectionOrderContinuation,
        orderedCards: List<EntityId>
    ): EffectResult {
        val paused = continuation.effectContext
            ?: EffectContext(sourceId = continuation.sourceId, controllerId = continuation.playerId)
        // Whoever orders the cards is the one who knows where they went.
        val context = paused.copy(
            controllerId = continuation.playerId,
            effectControllerId = paused.effectControllerId ?: paused.controllerId,
            objectReferences = continuation.objectReferences
        )
        val bottom = continuation.placement == ZonePlacement.Bottom
        val result = moveCardsToZone(
            state, context,
            // Each card is put on top of the one before it.
            if (bottom) orderedCards else orderedCards.asReversed(),
            CardDestination.ToZone(continuation.destinationZone, placement = continuation.placement),
            continuation.destinationPlayerId,
            revealed = continuation.revealed,
            storeMovedAs = continuation.storeMovedAs
        )
        val inChosenOrder = result.updatedCollections.mapValues { (_, moved) -> orderedCards.filter { it in moved } }
        return withDepartedPermanents(state, result.copy(updatedCollections = inChosenOrder), orderedCards)
    }

    /**
     * Actually move the cards to the destination zone. Used both for direct moves
     * and after the player has chosen an order via MoveCollectionOrderContinuation.
     */
    internal fun moveCardsToZone(
        state: GameState,
        context: EffectContext,
        cards: List<EntityId>,
        destination: CardDestination.ToZone,
        destPlayerId: EntityId,
        revealed: Boolean = false,
        moveType: MoveType = MoveType.Default,
        faceDown: FaceDownMode? = null,
        noRegenerate: Boolean = false,
        storeMovedAs: String? = null,
        underOwnersControl: Boolean = false,
        revealToSelf: Boolean = true,
        entryCounterType: com.wingedsheep.sdk.core.CounterType? = null,
        replacementSourceState: GameState? = null,
        entersWith: EntersWithCharacteristics? = null,
        tappedIf: com.wingedsheep.sdk.scripting.GameObjectFilter? = null
    ): EffectResult {
        val destZone = destination.zone
        // The whole batch enters in one event, the Auras placed after their hosts are chosen included.
        val (entryGroup, state) = if (destZone == Zone.BATTLEFIELD && cards.size > 1) state.newRoutingId() else null to state

        // When moving to battlefield, detect auras that need target selection (Rule 303.4f)
        if (destZone == Zone.BATTLEFIELD && targetFinder != null) {
            val auraCards = mutableListOf<EntityId>()
            val nonAuraCards = mutableListOf<EntityId>()

            for (cardId in cards) {
                val container = state.getEntity(cardId)
                val cardComponent = container?.get<CardComponent>()
                if (cardComponent?.isAura == true && cardId !in context.entryAuraHosts && context.entryCopies[cardId]?.copiedCard == null) {
                    auraCards.add(cardId)
                } else {
                    nonAuraCards.add(cardId)
                }
            }

            if (auraCards.isNotEmpty()) {
                // Move non-auras first, then pause for aura target selection
                var newState = state
                val events = mutableListOf<GameEvent>()

                if (nonAuraCards.isNotEmpty()) {
                    val nonAuraResult = moveCardsToZoneInternal(
                        newState, context, nonAuraCards, destination, destPlayerId, revealed, moveType, faceDown, noRegenerate, storeMovedAs, underOwnersControl, revealToSelf, entryCounterType, replacementSourceState, entersWith, entryGroup, tappedIf
                    )
                    newState = nonAuraResult.state
                    events.addAll(nonAuraResult.events)
                }

                // Rule 303.4f: the player putting the Aura onto the battlefield chooses its enchant target.
                // When underOwnersControl=true the Aura returns to its owner, so the owner picks the target.
                val firstAuraId = auraCards.first()
                val actualControllerId = if (underOwnersControl) {
                    val e = newState.getEntity(firstAuraId)
                    e?.get<OwnerComponent>()?.playerId ?: e?.get<CardComponent>()?.ownerId ?: destPlayerId
                } else destPlayerId

                return askAuraTargetForMoveCollection(
                    state = newState,
                    events = events,
                    auraId = firstAuraId,
                    controllerId = actualControllerId,
                    destPlayerId = actualControllerId,
                    remainingAuras = auraCards.drop(1),
                    sourceId = context.sourceId,
                    sourceName = context.sourceId?.let { newState.getEntity(it)?.get<CardComponent>()?.name },
                    underOwnersControl = underOwnersControl,
                    // The whole batch enters simultaneously: none of it can host these Auras.
                    excludedHosts = cards,
                    // "Return them to the battlefield tapped" covers the Auras too (Brought Back).
                    tapped = destination.placement == ZonePlacement.Tapped ||
                        destination.placement == ZonePlacement.TappedAndAttacking,
                    entryGroup = entryGroup
                )
            }
        }

        return moveCardsToZoneInternal(state, context, cards, destination, destPlayerId, revealed, moveType, faceDown, noRegenerate, storeMovedAs, underOwnersControl, revealToSelf, entryCounterType, replacementSourceState, entersWith, entryGroup, tappedIf)
    }

    /**
     * Ask the player to choose a target for an Aura entering the battlefield via MoveCollectionEffect.
     * Per Rule 303.4f, targeting restrictions (hexproof, shroud) do not apply.
     * If no legal target exists, the Aura stays in its current zone (Rule 303.4g).
     *
     * [underOwnersControl] — when true the aura returns under its owner's control; the owner
     * is the one choosing the enchant target and controlling the battlefield zone.
     */
    private fun askAuraTargetForMoveCollection(
        state: GameState,
        events: List<GameEvent>,
        auraId: EntityId,
        controllerId: EntityId,
        destPlayerId: EntityId,
        remainingAuras: List<EntityId>,
        sourceId: EntityId?,
        sourceName: String?,
        underOwnersControl: Boolean = false,
        excludedHosts: List<EntityId> = emptyList(),
        tapped: Boolean = false,
        objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
        entryGroup: String? = null
    ): EffectResult {
        val cardComponent = state.getEntity(auraId)?.get<CardComponent>()
        val auraTarget = cardComponent?.let { EnchantRestriction.requirementOf(state, auraId, it, cardRegistry) }

        if (auraTarget == null) {
            // No aura target defined — skip this aura (leave in current zone)
            return continueAuraProcessingOrFinish(
                state, events, remainingAuras, controllerId, destPlayerId, sourceId, sourceName,
                underOwnersControl, excludedHosts, tapped, objectReferences, entryGroup
            )
        }

        val legalTargets = targetFinder!!.findLegalTargets(
            state = state,
            requirement = auraTarget,
            controllerId = controllerId,
            sourceId = auraId,
            ignoreTargetingRestrictions = true
        ).filter { it !in excludedHosts }

        if (legalTargets.isEmpty()) {
            // No legal targets — Aura stays in current zone per Rule 303.4g
            return continueAuraProcessingOrFinish(
                state, events, remainingAuras, controllerId, destPlayerId, sourceId, sourceName,
                underOwnersControl, excludedHosts, tapped, objectReferences, entryGroup
            )
        }

        val auraName = cardComponent.name
        val requirementInfo = TargetRequirementInfo(
            index = 0,
            description = auraTarget.description,
            minTargets = 1,
            maxTargets = 1
        )
        val decision = { decisionId: String -> ChooseTargetsDecision(
            id = decisionId,
            playerId = controllerId,
            prompt = "Choose what $auraName enchants",
            context = DecisionContext(
                sourceId = auraId,
                sourceName = auraName,
                phase = DecisionPhase.RESOLUTION
            ),
            targetRequirements = listOf(requirementInfo),
            legalTargets = mapOf(0 to legalTargets)
        ) }

        val continuation = MoveCollectionAuraTargetContinuation(
            auraId = auraId,
            controllerId = controllerId,
            destPlayerId = destPlayerId,
            remainingAuras = remainingAuras,
            sourceId = sourceId,
            sourceName = sourceName,
            underOwnersControl = underOwnersControl,
            excludedHosts = excludedHosts,
            tapped = tapped,
            objectReferences = objectReferences,
            entryGroup = entryGroup
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation, events))
    }

    /**
     * Continue processing remaining auras, or finish if no more. An Aura with no legal host stays
     * where it is (CR 303.4g) and the next one is asked about; the resumer re-enters here after
     * each answer.
     */
    internal fun continueAuraProcessingOrFinish(
        state: GameState,
        events: List<GameEvent>,
        remainingAuras: List<EntityId>,
        controllerId: EntityId,
        destPlayerId: EntityId,
        sourceId: EntityId?,
        sourceName: String?,
        underOwnersControl: Boolean = false,
        excludedHosts: List<EntityId> = emptyList(),
        tapped: Boolean = false,
        objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
        entryGroup: String? = null
    ): EffectResult {
        if (remainingAuras.isNotEmpty()) {
            val nextAuraId = remainingAuras.first()
            val actualControllerId = if (underOwnersControl) {
                val e = state.getEntity(nextAuraId)
                e?.get<OwnerComponent>()?.playerId ?: e?.get<CardComponent>()?.ownerId ?: controllerId
            } else controllerId
            return askAuraTargetForMoveCollection(
                state = state,
                events = events,
                auraId = nextAuraId,
                controllerId = actualControllerId,
                destPlayerId = actualControllerId,
                remainingAuras = remainingAuras.drop(1),
                sourceId = sourceId,
                sourceName = sourceName,
                underOwnersControl = underOwnersControl,
                excludedHosts = excludedHosts,
                tapped = tapped,
                objectReferences = objectReferences,
                entryGroup = entryGroup
            )
        }
        return EffectResult.success(state, events)
    }

    /**
     * Move a single aura from its current zone to the battlefield with AttachedToComponent.
     */
    internal fun moveAuraToBattlefield(
        state: GameState,
        auraId: EntityId,
        targetId: EntityId,
        destPlayerId: EntityId,
        entryCounterType: com.wingedsheep.sdk.core.CounterType? = null,
        context: EffectContext? = null,
        replacementSourceState: GameState? = null,
        paidToEnter: Boolean = false,
        tapped: Boolean = false,
        entryGroup: String? = null,
    ): Pair<GameState, List<GameEvent>> {
        val transition = zones.moveToZone(state, auraId, Zone.BATTLEFIELD,
            com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(
                controllerId = destPlayerId, auraHostId = targetId, tapped = tapped, simultaneousEntryGroup = entryGroup,
                entryCounters = listOfNotNull(entryCounterType?.let { com.wingedsheep.engine.handlers.effects.SuppliedEntryCounter(it) }),
                entryCounterReplacementState = replacementSourceState,
                entryChoices = context?.entryChoices?.get(auraId)?.values.orEmpty(),
                grantedRiotModes = context?.entryChoices?.get(auraId)?.riotModes.orEmpty(),
                paidToEnter = paidToEnter || com.wingedsheep.engine.handlers.effects.EffectEntryPayments.paid(context, auraId),
                lookBackGrants = context?.lookBackGrants?.get(auraId)))
        if (transition.actualDestination != Zone.BATTLEFIELD || entryCounterType != null) return transition.state to transition.events
        val (entered, counterEvents) = EntersWithReplacements.applyOnEntry(
            transition.state, auraId, destPlayerId, cardRegistry, predicateEvaluator = predicateEvaluator,
            preEntryZone = state.zones.entries.firstOrNull { auraId in it.value }?.key)
        return entered to (transition.events + counterEvents)
    }

    private fun moveCardsToZoneInternal(
        state: GameState,
        context: EffectContext,
        cards: List<EntityId>,
        destination: CardDestination.ToZone,
        destPlayerId: EntityId,
        revealed: Boolean = false,
        moveType: MoveType = MoveType.Default,
        faceDown: FaceDownMode? = null,
        noRegenerate: Boolean = false,
        storeMovedAs: String? = null,
        underOwnersControl: Boolean = false,
        revealToSelf: Boolean = true,
        entryCounterType: com.wingedsheep.sdk.core.CounterType? = null,
        replacementSourceState: GameState? = null,
        entersWith: EntersWithCharacteristics? = null,
        entryGroup: String? = null,
        tappedIf: com.wingedsheep.sdk.scripting.GameObjectFilter? = null
    ): EffectResult {
        val destZone = destination.zone
        val events = mutableListOf<GameEvent>()
        // Record the resolving spell/ability as the *cause* of a discard before anything moves, so
        // a card's own zone-change replacement can key off it (Wilt-Leaf Liege: "if a spell or
        // ability an opponent controls causes you to discard this card…"). Consumed per card by
        // ZoneTransitionService.moveToZone.
        // Inside a "for each player" loop `controllerId` is the player being iterated — the
        // discarder — so the cause is the effect's real controller, kept in `effectControllerId`.
        // A cost discard has no cause, except one paying an opponent's "unless" demand.
        val discardCauseControllerId = com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.causeControllerOf(context)
        var newState = if (moveType == MoveType.Discard && discardCauseControllerId != null) {
            com.wingedsheep.engine.handlers.effects.ZoneTransitionService
                .markDiscardCause(state, cards, discardCauseControllerId)
        } else {
            state
        }

        // Leaves-the-battlefield abilities look back to before this one simultaneous event
        // (CR 603.10a): freeze each card's look-back grants before the first card moves.
        val lookBack = context.remembering(state, com.wingedsheep.engine.event.LookBackGrants.frozen(
            state, cards, cardRegistry, predicateEvaluator.conditions
        )).lookBackGrants

        val preBatchProjection by lazy { state.projectedState }

        val movedIds = mutableListOf<EntityId>()
        // Track every library that received at least one card so per-card owner routing
        // (e.g., a permanent owned by another player going to its owner's library) shuffles
        // and reveal-marks every affected library, not just the destination's nominal owner.
        val librariesReceivingCards = linkedSetOf<EntityId>()

        // Determine library placement for ZoneTransitionService
        val libraryPlacement = when (destination.placement) {
            ZonePlacement.Top, ZonePlacement.Default -> com.wingedsheep.engine.handlers.effects.LibraryPlacement.Top
            ZonePlacement.Bottom -> com.wingedsheep.engine.handlers.effects.LibraryPlacement.Bottom
            ZonePlacement.Shuffled -> com.wingedsheep.engine.handlers.effects.LibraryPlacement.Bottom // shuffle at end
            else -> com.wingedsheep.engine.handlers.effects.LibraryPlacement.Top
        }

        val chosenOrder = context.discardLibraryOrder.orEmpty()
        val topOrder = chosenOrder.filter { context.discardDestinations[it]?.destination?.placement in listOf(ZonePlacement.Top, ZonePlacement.Default) }
        val libraryOrder = topOrder.asReversed() + chosenOrder.filter { it !in topOrder }
        val movementOrder = if (moveType == MoveType.Discard && libraryOrder.isNotEmpty())
            cards.filter { it !in libraryOrder } + libraryOrder else cards
        val undefinedDiscards = mutableListOf<EntityId>()
        val discardGroups = if (moveType == MoveType.Discard) discardsByPlayer(state, cards, destPlayerId) else emptyMap()
        val discarderOf = discardGroups.flatMap { (playerId, ids) -> ids.map { it to playerId } }.toMap()
        // Cards an effect discard reveals on their way to an alternate destination (Nephalia
        // Academy): one reveal per discarder and source, before anything moves. The discarder chose
        // the card and knows it, so the overlay is for everyone else.
        if (moveType == MoveType.Discard) {
            cards.filter { context.discardDestinations[it]?.reveal == true }
                .groupBy { (discarderOf[it] ?: destPlayerId) to context.discardDestinations[it]?.sourceName }
                .forEach { (key, ids) ->
                    val cardsShown = ids.map { newState.getEntity(it)?.get<CardComponent>() }
                    events.add(CardsRevealedEvent(
                        revealingPlayerId = key.first,
                        cardIds = ids,
                        cardNames = cardsShown.map { it?.name ?: "Card" },
                        imageUris = cardsShown.map { c -> c?.let { cardRegistry.getCard(it.cardDefinitionId)?.metadata?.imageUri } },
                        source = key.second,
                        revealToSelf = false,
                        fromZone = Zone.HAND,
                        toZone = context.discardDestinations[ids.first()]?.destination?.zone,
                    ))
                }
        }
        for (cardId in movementOrder) {
            if (destZone == Zone.BATTLEFIELD && cardId in context.entryAuraHosts &&
                context.entryAuraHosts[cardId] == null) continue
            // Ownership lives on OwnerComponent once a card has been minted into a zone, but a
            // card that has only ever been library content carries it on CardComponent.
            val ownerId = newState.getEntity(cardId)?.get<OwnerComponent>()?.playerId
                ?: newState.getEntity(cardId)?.get<CardComponent>()?.ownerId
                ?: destPlayerId

            // For MoveType.Destroy, check indestructible and regeneration before moving
            if (moveType == MoveType.Destroy) {
                // Already gone this batch — spent as another permanent's umbra armor Aura.
                if (cardId !in newState.getBattlefield()) continue
                // "Destroy all" destroys every permanent at once (CR 701.7), so indestructibility
                // is read off the pre-batch projection: a lord granting indestructible (Knight
                // Exemplar) still protects the rest even when the same wipe destroys the lord.
                // Re-projecting the mutated `newState` would let iteration order decide it.
                if (preBatchProjection.hasKeyword(cardId, Keyword.INDESTRUCTIBLE)) {
                    continue
                }
                // CR 122.1c — a shield counter replaces destruction by an effect, one counter per
                // destruction. A board wipe destroys each permanent as a separate destruction event,
                // so each shielded permanent spends exactly one counter and survives. Ordered ahead
                // of regeneration for the reason given in `ZoneMovementUtils.destroyPermanent`.
                val shielded = consumeShieldCounter(newState, cardId)
                if (shielded != null) {
                    newState = shielded.first
                    events.add(shielded.second)
                    continue
                }
                if (!noRegenerate) {
                    val regenResult = ZoneMovementUtils.applyRegeneration(newState, cardId, zones.predicateEvaluator, state)
                    if (regenResult != null) {
                        newState = regenResult.state
                        events.addAll(regenResult.events)
                        continue
                    }
                }
                // Umbra armor (CR 702.89a). The batch's permanents are destroyed simultaneously, so
                // the shielding Auras are read off the pre-batch `state`: a wipe that also destroys
                // the Aura still saves the creature.
                val umbraAura = ZoneMovementUtils.findUmbraArmorAura(newState, cardId, state)
                if (umbraAura != null) {
                    val umbraResult = ZoneMovementUtils.applyUmbraArmor(zones, newState, cardId, umbraAura, !noRegenerate, state)
                    // An Aura of this batch spent here was destroyed this way too, whichever of the
                    // two the loop reaches first. Compared by what left, not by [umbraAura]: that
                    // Aura may itself be saved by the umbra armor of another one.
                    val before = newState.getBattlefield().toSet()
                    val after = umbraResult.state.getBattlefield().toSet()
                    newState = umbraResult.state
                    movedIds.addAll(cards.filter { it in before && it !in after })
                    events.addAll(umbraResult.events)
                    continue
                }
                // "If <it> would be destroyed, instead …" (Crackling Emergence), read off the
                // pre-batch `state` for the same reason as umbra armor.
                val replacement = ZoneMovementUtils.findDestructionReplacement(state, cardId, zones.predicateEvaluator)
                if (replacement != null) {
                    newState = ZoneMovementUtils.applyDestructionReplacement(newState, cardId, replacement)
                    continue
                }
            }

            // Find current zone for controller override logic
            val fromZone = findCurrentZone(newState, cardId, ownerId)

            // Determine actual destination player based on moveType and zones.
            // A permanent leaving the battlefield always goes to its owner's hand/library/exile/
            // graveyard — never to a "destination player" chosen by the effect — so routing
            // collapses to ownerId for those cases regardless of the destination's nominal player.
            val actualDestPlayerId = when {
                (moveType == MoveType.Sacrifice || moveType == MoveType.Destroy) && destZone == Zone.GRAVEYARD -> ownerId
                destZone == Zone.HAND && fromZone == Zone.BATTLEFIELD -> ownerId
                destZone == Zone.EXILE && fromZone == Zone.BATTLEFIELD -> ownerId
                // CR 400.3: a card bound for a library always goes to its *owner's* library,
                // whatever zone it leaves — so a mixed-owner collection moved from libraries or
                // hands (Warp World's stranded Auras) lands in each owner's own library.
                destZone == Zone.LIBRARY -> ownerId
                // The same rule for graveyards: a mixed-owner discard (Balance's "players discard
                // cards the same way") puts each card into its own owner's graveyard.
                destZone == Zone.GRAVEYARD -> ownerId
                underOwnersControl && destZone == Zone.BATTLEFIELD -> ownerId
                else -> destPlayerId
            }

            // Face-down battlefield entry (morph/manifest/disguise/cloak): derive each card's
            // turn-up data from its identity and the mode. Per-card because manifested and cloaked
            // cards turn up for their own (differing) mana costs. Exile face-down (Hideaway) is
            // just hidden — no turn-up data.
            val isBattlefieldFaceDown = faceDown != null && destZone == Zone.BATTLEFIELD
            val morphData = if (isBattlefieldFaceDown) {
                val cardDefinitionId = newState.getEntity(cardId)?.get<CardComponent>()?.cardDefinitionId
                if (cardDefinitionId != null) {
                    com.wingedsheep.engine.handlers.effects.FaceDownTurnUp.dataFor(
                        cardRegistry.getCard(cardDefinitionId), cardDefinitionId, faceDown
                    )
                } else null
            } else null

            val discardChoice = if (moveType == MoveType.Discard) context.discardDestinations[cardId] else null
            val discardDestination = discardChoice?.destination
            // "You may reveal that card and put it on top of your library" (Nephalia Academy): the
            // card was shown to every player before the batch moved (see the reveal event above).
            val discardRevealed = discardChoice?.reveal == true
            val chosenZone = discardDestination?.zone ?: destZone
            val chosenPlacement = when (discardDestination?.placement) {
                ZonePlacement.Bottom -> com.wingedsheep.engine.handlers.effects.LibraryPlacement.Bottom
                ZonePlacement.Shuffled -> com.wingedsheep.engine.handlers.effects.LibraryPlacement.Shuffled
                else -> libraryPlacement
            }
            val entryOptions = com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(
                controllerId = actualDestPlayerId,
                exiledBy = context.effectControllerId ?: context.controllerId,
                destroyedBy = (context.effectControllerId ?: context.controllerId).takeIf { moveType == MoveType.Destroy },
                simultaneousEntryGroup = entryGroup,
                entryCounters = listOfNotNull(entryCounterType?.takeIf { destZone == Zone.BATTLEFIELD }
                    ?.let { com.wingedsheep.engine.handlers.effects.SuppliedEntryCounter(it) }),
                entryCounterReplacementState = replacementSourceState ?: state,
                entryCopy = context.entryCopies[cardId],
                entryChoices = context.entryChoices[cardId]?.values.orEmpty(),
                grantedRiotModes = context.entryChoices[cardId]?.riotModes.orEmpty(),
                devoured = context.entryChoices[cardId]?.devoured.orEmpty(),
                paidToEnter = com.wingedsheep.engine.handlers.effects.EffectEntryPayments.paid(context, cardId),
                auraHostId = context.entryAuraHosts[cardId],
                entersWith = entersWith?.takeIf { destZone == Zone.BATTLEFIELD },
                libraryPlacement = chosenPlacement,
                tapped = destination.placement == ZonePlacement.Tapped || destination.placement == ZonePlacement.TappedAndAttacking ||
                    (tappedIf != null && predicateEvaluator.matches(
                        newState, newState.projectedState, cardId, tappedIf, com.wingedsheep.engine.handlers.PredicateContext.fromEffectContext(context)
                    )),
                tappedAndAttacking = destination.placement == ZonePlacement.TappedAndAttacking,
                faceDown = isBattlefieldFaceDown,
                morphData = morphData,
                faceDownMode = if (isBattlefieldFaceDown) faceDown else null,
                faceDownExile = faceDown != null && destZone == Zone.EXILE,
                // Who may keep seeing this card once it is in the library. The policy lives in
                // LibraryRevealUtils.placementAudience — this only names the mover and whether the
                // move was public.
                moverId = context.controllerId,
                libraryMovePublic = revealed || discardRevealed,
                // The whole collection moves as one event (CR 603.10a look-back).
                lookBackGrants = lookBack[cardId] ?: com.wingedsheep.engine.event.LookBackGrants()
            )

            // Delegate to ZoneTransitionService for full cleanup + entry
            val fromZoneKey = if (fromZone != null) ZoneKey(ownerId, fromZone) else null
            val transitionResult = zones.moveToZone(
                newState, cardId, chosenZone, entryOptions.copy(moverId = if (moveType == MoveType.Discard) discarderOf[cardId] ?: destPlayerId else context.controllerId), fromZoneKey
            )
            newState = transitionResult.state
            events.addAll(transitionResult.events)
            if (moveType == MoveType.Discard && transitionResult.actualDestination == Zone.LIBRARY && !revealed && !discardRevealed && transitionResult.redirectResult?.reveal != true) {
                undefinedDiscards.add(cardId)
            }

            // A face-down entrant has no printed replacements, but other permanents still see
            // it enter as a colorless creature. Supplied counters already ran the global sweep
            // inside ZoneTransitionService alongside those counters.
            if (transitionResult.actualDestination == Zone.BATTLEFIELD && entryCounterType == null) {
                val (counterState, counterEvents) = if (faceDown == null) {
                    EntersWithReplacements.applyOnEntry(
                        newState, cardId, actualDestPlayerId, cardRegistry,
                        predicateEvaluator = predicateEvaluator, preEntryZone = fromZoneKey,
                        replacementSourceState = replacementSourceState ?: state
                    )
                } else {
                    EntersWithReplacements.applyGlobal(
                        newState, cardId, actualDestPlayerId, cardRegistry,
                        predicateEvaluator = predicateEvaluator, preEntryZone = fromZoneKey,
                        replacementSourceState = replacementSourceState ?: state
                    )
                }
                newState = counterState
                events.addAll(counterEvents)
            }

            // A card barred from entering (Grafdigger's Cage) or sent elsewhere instead never reached
            // the battlefield, so "if you do" and "that creature" must not see it.
            if (destZone != Zone.BATTLEFIELD || transitionResult.actualDestination == Zone.BATTLEFIELD) movedIds.add(cardId)
            movedIds.addAll(transitionResult.events.filterIsInstance<ZoneChangeEvent>()
                .filter { it.meldedPermanent?.entityId == cardId }.map { it.entityId })
            if (destZone == Zone.LIBRARY) {
                librariesReceivingCards.add(actualDestPlayerId)
            }
        }

        if (destZone == Zone.LIBRARY && destination.placement != ZonePlacement.Shuffled) {
            newState = newState.keepLibraryTopGrantsSince(state)
        }

        // Handle shuffled placement — shuffle every affected library once after all cards are placed.
        // Per-card owner routing means a single MoveCollection can deposit cards in multiple libraries
        // (e.g., target opponent shuffles permanents they control but don't own).
        if (destination.placement == ZonePlacement.Shuffled && destZone == Zone.LIBRARY) {
            val toShuffle = if (librariesReceivingCards.isNotEmpty()) librariesReceivingCards else linkedSetOf(destPlayerId)
            for (libraryOwnerId in toShuffle) {
                val destZoneKey = ZoneKey(libraryOwnerId, Zone.LIBRARY)
                // Strip reveals before shuffling — once shuffled, no one knows positions any more
                newState = LibraryRevealUtils.clearLibraryReveals(newState, libraryOwnerId)
                val (shuffledLibrary, shuffledState) = newState.nextRandom { shuffle(newState.getZone(destZoneKey)) }
                newState = shuffledState.reorderZone(destZoneKey, shuffledLibrary)
                events.add(LibraryShuffledEvent(libraryOwnerId, causeControllerId = context.effectControllerId ?: context.controllerId))
            }
        }

        // Emit discard event if configured
        // One event per discarding player: a collection spanning several hands is each of those
        // players discarding their own cards at the same time.
        if (moveType == MoveType.Discard && cards.isNotEmpty()) {
            for ((discarderId, discarded) in discardGroups) {
                val discardNames = discarded.map { state.getEntity(it)?.get<CardComponent>()?.name ?: "Card" }
                val undefined = undefinedDiscards.filter { it in discarded }.toSet()
                val zones = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
                events.add(CardsDiscardedEvent(discarderId, discarded, discardNames,
                    undefinedCharacteristics = undefined,
                    priorDiscardsThisTurn = zones.discardsThisTurn(newState, discarderId),
                    causeControllerId = discardCauseControllerId))
                newState = zones.trackDiscard(newState, discarderId, discarded, undefined)
            }
        }

        // Emit sacrifice event if configured. Track the per-turn sacrifice count + Food
        // sacrifice off the *pre-move* state, where the sacrificed permanents (and their
        // projected subtypes) still exist on the battlefield.
        //
        // A permanent is sacrificed by its controller, so a collection spanning several players'
        // permanents — "each player … sacrifices the rest" resolved as one simultaneous move
        // (Balance) — is one sacrifice event per controller, read off the pre-move projection.
        if (moveType == MoveType.Sacrifice && cards.isNotEmpty()) {
            val byController = cards.groupBy { cardId ->
                context.remembered(state, cardId)?.controllerId
                    ?: state.projectedState.getController(cardId) ?: context.controllerId
            }
            var tracked = state
            val sacrificeEvents = mutableListOf<GameEvent>()
            for ((sacrificerId, sacrificed) in byController) {
                val sacrificeNames = sacrificed.map { cardId ->
                    state.getEntity(cardId)?.get<CardComponent>()?.name ?: "Unknown"
                }
                tracked = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
                    .trackPermanentSacrifice(tracked, sacrificed, sacrificerId) { context.remembered(state, it) }
                // trackPermanentSacrifice records each sacrificed permanent on the controller's
                // PermanentsSacrificedThisTurnComponent. That record lives on the controller entity
                // (which the move above leaves untouched), so carry it over — otherwise "if you
                // sacrificed a Food / three Clues this turn" never sees a sacrifice made through this path.
                tracked.getEntity(sacrificerId)?.get<PermanentsSacrificedThisTurnComponent>()?.let { record ->
                    newState = newState.updateEntity(sacrificerId) { it.with(record) }
                }
                sacrificeEvents.add(PermanentsSacrificedEvent(sacrificerId, sacrificed, sacrificeNames))
            }
            newState = newState.copy(
                permanentsSacrificedThisTurn = tracked.permanentsSacrificedThisTurn,
            )
            events.addAll(0, sacrificeEvents)
        }

        // Emit reveal event if configured
        if (revealed && cards.isNotEmpty()) {
            val cardNames = cards.map { cardId ->
                newState.getEntity(cardId)?.get<CardComponent>()?.name ?: "Unknown"
            }
            val imageUris = cards.map { cardId ->
                newState.getEntity(cardId)?.get<CardComponent>()?.imageUri
            }
            val sourceName = context.sourceId?.let { sourceId ->
                newState.getEntity(sourceId)?.get<CardComponent>()?.name
            }
            // Look up each card's pre-move zone from the *original* state so the client can
            // distinguish a zone-transition reveal (Cultivate puts a basic land onto the
            // battlefield) from a hidden-zone reveal (Behold reveals a card in hand). Without
            // these zones the client treats the reveal as in-place and flashes a "Beheld"
            // pulse on whatever permanent the card became — wrong for tutor-and-play effects.
            val sourceZones = cards.mapNotNull { cardId ->
                val ownerId = state.getEntity(cardId)?.get<OwnerComponent>()?.playerId
                if (ownerId != null) findCurrentZone(state, cardId, ownerId) else null
            }
            val sharedFromZone = sourceZones.distinct().singleOrNull()
            events.add(
                CardsRevealedEvent(
                    revealingPlayerId = context.controllerId,
                    cardIds = cards,
                    cardNames = cardNames,
                    imageUris = imageUris,
                    source = sourceName,
                    cardOwnerIds = LibraryRevealUtils.revealedCardOwners(state, cards, context.controllerId),
                    revealToSelf = revealToSelf,
                    fromZone = sharedFromZone,
                    toZone = destZone,
                )
            )
        }

        val updatedCollections = if (storeMovedAs != null) {
            mapOf(storeMovedAs to movedIds.toList())
        } else {
            emptyMap()
        }

        // Capture LKI snapshots of permanents sacrificed by this *effect* (Rule 608.2h) so a
        // following pipeline/composite sibling can read the sacrificed permanent's P/T as it last
        // existed — e.g. The Gitrog, Ravenous Ride: "draw X cards … where X is the sacrificed
        // creature's power." Snapshots are taken from the pre-move projected state since the
        // permanents have already left the battlefield by now. Mirrors the cost-sacrifice path. What
        // an earlier part of the same event took is still remembered for the rest of it.
        val sacrificedSnapshots = if (moveType == MoveType.Sacrifice && cards.isNotEmpty()) {
            predicateEvaluator.lastKnownInformation(state, cards).map { context.remembered(state, it.entityId) ?: it }
        } else {
            emptyList()
        }

        return EffectResult.success(newState, events).copy(
            updatedCollections = updatedCollections + if (moveType == MoveType.Discard)
                com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.recordUnknown(
                    context, undefinedDiscards.toList(), context.discardCollectionName, storeMovedAs)
                else emptyMap(),
            updatedSacrificedPermanents = sacrificedSnapshots,
        )
    }

    /**
     * Split a discard by the player discarding each card — its owner, whose hand it is in — so a
     * collection spanning several hands is each of those players discarding at once. A card with
     * no recorded owner falls back to [nominalPlayerId], the effect's "that player".
     */
    private fun discardsByPlayer(
        state: GameState,
        cards: List<EntityId>,
        nominalPlayerId: EntityId
    ): Map<EntityId, List<EntityId>> = cards.groupBy { cardId ->
        state.getEntity(cardId)?.get<OwnerComponent>()?.playerId
            ?: state.getEntity(cardId)?.get<CardComponent>()?.ownerId
            ?: nominalPlayerId
    }

    /**
     * Find which zone a card currently lives in.
     */
    private fun findCurrentZone(state: GameState, cardId: EntityId, ownerId: EntityId): Zone? {
        for (zone in Zone.entries) {
            val zoneKey = ZoneKey(ownerId, zone)
            if (cardId in state.getZone(zoneKey)) {
                return zone
            }
        }
        return null
    }

    private fun resolvePlayer(player: Player, context: EffectContext, state: GameState): EntityId? =
        TargetResolutionUtils.resolvePlayerRef(player, context, state)
}
