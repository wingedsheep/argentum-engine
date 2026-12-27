package com.wingedsheep.engine.mechanics.cost.spell

import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.mechanics.cost.SharedCreatureTypeTapCost
import com.wingedsheep.engine.mechanics.cost.CounterRemovalPool
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.engine.core.AdditionalCostSelectionKind
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.core.PlayerActionTakenEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.tap
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.sdk.scripting.util.quantify
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver
import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.handlers.costs.GraveyardTotalExileResolver
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent
import com.wingedsheep.engine.state.components.stack.captureCardSnapshots
import com.wingedsheep.engine.state.components.stack.captureEntitySnapshots
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TapReason
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/*
 * Kinds for the shared cost atoms ([CostAtom]) when an [AdditionalCost.Atom] carries them as a
 * spell's additional cost. The same atoms are paid in other contexts (activated abilities, "unless
 * you pay") by `CostHandler` and `CostPaymentService`; these objects are only the casting-context
 * half.
 */

/** The phrase an additional-cost atom leads its clause with ("Sacrifice a Goblin"). */
private val CostAtom.leadingDescription: String get() = description.replaceFirstChar { it.uppercase() }

/** The caster's hand minus the spell being cast, narrowed to [filter]. */
internal fun handCandidates(env: SpellCostEnumeration, filter: GameObjectFilter): List<EntityId> =
    handCandidates(env.state, env.playerId, env.castCardId, filter, env.predicateEvaluator)

/** The payer's hand cards matching [filter], never [castCardId] — it is on the stack as its costs are paid (CR 601.2a). */
internal fun handCandidates(
    state: GameState,
    playerId: EntityId,
    castCardId: EntityId?,
    filter: GameObjectFilter,
    predicateEvaluator: PredicateEvaluator,
): List<EntityId> {
    val handCards = state.getZone(ZoneKey(playerId, Zone.HAND)).filter { it != castCardId }
    if (filter == GameObjectFilter.Any) return handCards
    val predicateContext = PredicateContext(controllerId = playerId, sourceId = castCardId)
    return handCards.filter {
        predicateEvaluator.matches(state, state.projectedState, it, filter, predicateContext)
    }
}

/**
 * Moves each of [cardIds] from the payer's [fromZone] to their exile, stamping the origin zone the
 * way `ZoneTransitionService` does so a later "return it to its previous zone" knows where it was.
 */
internal fun exileFromOwnZone(ledger: SpellCostLedger, cardIds: List<EntityId>, fromZone: Zone) {
    for (cardId in cardIds) {
        val card = ledger.state.getEntity(cardId)?.get<CardComponent>() ?: continue
        if (fromZone == Zone.BATTLEFIELD) {
            // Leaving the battlefield is a full zone transition (CR 400.7): counters and Auras
            // fall off and a copy reverts, exactly as for any other exile of a permanent.
            val transition = ledger.zones.moveToZone(ledger.state, cardId, Zone.EXILE)
            ledger.state = transition.state
            ledger.events.addAll(transition.events)
            continue
        }
        val sourceZone = ZoneKey(ledger.playerId, fromZone)
        val exileZone = ZoneKey(ledger.playerId, Zone.EXILE)

        var state = ledger.state.removeFromZone(sourceZone, cardId)
        val oldObjectRef = state.objectRef(cardId)
        state = state.addToZone(exileZone, cardId)
        state = state.updateEntity(cardId) { c -> c.with(ExiledFromZoneComponent(fromZone)) }
        ledger.state = state

        ledger.events.add(ZoneChangeEvent(
            entityId = cardId,
            entityName = card.name,
            fromZone = fromZone,
            toZone = Zone.EXILE,
            ownerId = ledger.playerId,
            oldObject = oldObjectRef,
            newObject = state.objectRef(cardId)
        ))
    }
}

/** "Sacrifice a creature" (Natural Order). */
internal object SacrificeCostKind : SpellCostKind<CostAtom.Sacrifice> {
    // A land being sacrificed can be tapped for this spell's mana first (CR 601.2g), which automatic
    // payment needs when the caster has no lands to spare (Tectonic Split).
    override fun payAfterMana(cost: CostAtom.Sacrifice) = CardPredicate.IsLand in cost.filter.cardPredicates

    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.Sacrifice, costHandler: CostHandler) =
        costHandler.findSacrificeCostCandidates(state, payerId, cost.filter).size >= cost.count

    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.Sacrifice, offer: SpellCostOffer): Boolean {
        val validSacTargets = candidates(env, cost)
        offer.sacrificeTargets.addAll(validSacTargets)
        return validSacTargets.size >= cost.count
    }

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.Sacrifice) =
        env.costUtils.findSacrificeTargets(env.state, env.playerId, cost)

    override fun selectionCount(cost: CostAtom.Sacrifice) = cost.selectionCount

    override fun draws(cost: CostAtom.Sacrifice): List<Draw> = listOf(mapOf(PaymentChannel.SACRIFICED to cost.count))

    // "Sacrifice an artifact or creature with mana value X" (Nahiri's Sacrifice): X is the mana value
    // of something the caster could sacrifice, and nothing between two of those.
    override fun announceableX(announcement: SpellCostAnnouncement, cost: CostAtom.Sacrifice): AnnounceableX? {
        if (!TargetEnumerationUtils.filterUsesManaValueEqualsX(cost.filter)) return null
        val state = announcement.env.state
        val values = candidates(announcement.env, cost).mapNotNull { state.getEntity(it)?.get<CardComponent>()?.manaValue }.toSet()
        return AnnounceableX.of(values.filterTo(HashSet()) { matching(announcement.env, cost, it).size >= cost.count })
    }

    // Each value is an offer of its own (`CastSpellEnumerator.expandSacrificeDefinedX`).
    override fun offersX(cost: CostAtom.Sacrifice, manaHasX: Boolean) = false

    private fun matching(env: SpellCostEnumeration, cost: CostAtom.Sacrifice, x: Int): List<EntityId> {
        val context = PredicateContext(controllerId = env.playerId, xValue = x)
        return candidates(env, cost).filter {
            env.predicateEvaluator.matches(env.state, env.state.projectedState, it, cost.filter, context)
        }
    }

    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.Sacrifice) = SpellCostSelection(
        AdditionalCostSelectionKind.SACRIFICE, cost.count,
        announcement.unspent(matching(announcement.env, cost, announcement.action.xValue ?: 0)),
        SpellCostSelection.prompt(cost.count, "sacrifice"),
    )

    override fun present(env: SpellCostEnumeration, cost: CostAtom.Sacrifice, candidates: List<EntityId>) =
        "Sacrifice" to AdditionalCostData(
            description = cost.leadingDescription,
            costType = "SacrificePermanent",
            validSacrificeTargets = candidates,
            sacrificeCount = cost.count,
        )

    override fun selectionSupplied(cost: CostAtom.Sacrifice, payment: AdditionalCostPayment) =
        payment.sacrificedPermanents.isNotEmpty()

    override fun validate(check: SpellCostCheck, cost: CostAtom.Sacrifice): String? {
        val state = check.state
        val projected = state.projectedState
        val sacrificed = check.payment?.sacrificedPermanents ?: emptyList()
        val filterDesc = cost.filter.description
        if (sacrificed.size != cost.count) {
            return "You must sacrifice exactly ${cost.count} $filterDesc to cast this spell"
        }
        for (permId in sacrificed) {
            val permContainer = state.getEntity(permId)
                ?: return "Sacrificed permanent not found: $permId"
            val permCard = permContainer.get<CardComponent>()
                ?: return "Sacrificed entity is not a card: $permId"
            if (projected.getController(permId) != check.playerId) {
                return "You can only sacrifice permanents you control"
            }
            if (permId !in state.getBattlefield()) {
                return "Sacrificed permanent is not on the battlefield: $permId"
            }
            // Use unified filter with projected state. An additional cost with an X has that X
            // announced with the spell (CR 107.3a; unannounced is 0), so "sacrifice an artifact or
            // creature with mana value X" (Nahiri's Sacrifice) only accepts a permanent of the X
            // the spell carries to resolution.
            val context = PredicateContext(controllerId = check.playerId, xValue = check.action.xValue ?: 0)
            if (!check.predicateEvaluator.matches(state, projected, permId, cost.filter, context)) {
                return "${permCard.name} doesn't match the required filter: $filterDesc"
            }
            if (!SacrificeCostLegality.canSacrificeForCost(state, permId)) {
                return "${permCard.name} can't be sacrificed to cast this spell"
            }
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.Sacrifice): String? {
        // Snapshot projected subtypes and P/T before zone change
        // (Rule 113.7a / 608.2h — "as it last existed on the battlefield")
        val sacrificed = ledger.payment.sacrificedPermanents
        ledger.sacrificedSnapshots.addAll(ledger.zones.predicateEvaluator.lastKnownInformation(ledger.state, sacrificed))
        ledger.sacrificeEach(sacrificed)
        return null
    }
}

/** "Sacrifice all creatures you control" (Soulblast) — every matching permanent, nothing chosen. */
internal object SacrificeAllCostKind : SpellCostKind<CostAtom.SacrificeAll> {
    override fun payAfterMana(cost: CostAtom.SacrificeAll) = true

    // Controlling none of them sacrifices nothing, so this is payable (CR 118.3) — unless one of
    // them is a permanent no cost may sacrifice.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.SacrificeAll, costHandler: CostHandler) =
        costHandler.sacrificeAllCandidates(state, cost, payerId).all { SacrificeCostLegality.canSacrificeForCost(state, it) }

    // The cast enumeration and the cast validator ask the same question as canPay, so the spell is
    // neither offered nor accepted while one of the permanents it would take can't be sacrificed.
    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.SacrificeAll, offer: SpellCostOffer) =
        env.costUtils.canPaySacrificeAll(env.state, env.playerId, cost)

    override fun validate(check: SpellCostCheck, cost: CostAtom.SacrificeAll): String? =
        if (canPay(check.state, check.playerId, cost, check.costHandler)) null
        else "A permanent this spell would sacrifice can't be sacrificed to cast it"

    // The caster picks nothing, so the client submits no payment for it.
    override fun paysUnprompted(cost: CostAtom.SacrificeAll) = true

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.SacrificeAll): String? {
        val all = ledger.costHandler.sacrificeAllCandidates(ledger.state, cost, ledger.playerId)
        // Snapshot before any of them leaves (CR 608.2h) — "the sacrificed creatures' total power".
        ledger.sacrificedSnapshots.addAll(ledger.zones.predicateEvaluator.lastKnownInformation(ledger.state, all))
        ledger.sacrificeEach(all)
        return null
    }
}

/** The [DISCARDED][PaymentChannel.DISCARDED] draw of a random discard: a share of its own, always empty. */
internal val RANDOM_DISCARD_DRAWS: List<Draw> = listOf(mapOf(PaymentChannel.DISCARDED to 0))

/** The cards a random discard draws from: the payer's hand cards matching [filter], never the spell itself (CR 601.2a). */
private fun randomDiscardPool(
    state: GameState, playerId: EntityId, spellId: EntityId, filter: GameObjectFilter, handler: CostHandler
) = handler.findMatchingCardsUnified(state, state.getZone(ZoneKey(playerId, Zone.HAND)) - spellId, filter, playerId)

/** Rejects a discard of [count] cards at random that can't be paid in full, or whose cards the caster named (CR 701.9b). */
internal fun validateRandomDiscard(check: SpellCostCheck, count: Int, filter: GameObjectFilter): String? = when {
    !check.payment?.discardedCards.isNullOrEmpty() -> "Cards discarded at random can't be chosen"
    randomDiscardPool(check.state, check.playerId, check.action.cardId, filter, check.costHandler).size < count ->
        "Not enough cards to discard at random"
    else -> null
}

/**
 * Discards [count] cards matching [filter] at random as a cost. The replayable RNG only advances
 * here, at payment, over the hand that earlier costs and mana abilities have left (CR 601.2h).
 */
internal fun payRandomDiscard(ledger: SpellCostLedger, count: Int, filter: GameObjectFilter): String? {
    val pool = randomDiscardPool(ledger.state, ledger.playerId, ledger.action.cardId, filter, ledger.costHandler)
    if (pool.size < count) return "Not enough cards to discard at random"
    if (count == 0) return null
    val (shuffled, advanced) = ledger.state.nextRandom { shuffle(pool) }
    ledger.state = advanced
    discardAsCost(ledger, shuffled.take(count))
    ledger.events.add(PlayerActionTakenEvent(ledger.playerId, "Discarded at random", randomChoice = true))
    return null
}

/**
 * Discards [cardIds] as a cost through the shared discard path, so a card-intrinsic discard
 * replacement (madness, CR 702.35a) and discard triggers see them.
 */
internal fun discardAsCost(ledger: SpellCostLedger, cardIds: List<EntityId>) {
    ledger.discardedAsCostCards.addAll(cardIds)
    val discardResult = ledger.zones.discardCards(ledger.state, ledger.playerId, cardIds)
    ledger.state = discardResult.state
    ledger.events.addAll(discardResult.events)
}

/** Choosing [count] cards to discard. Several costs can each discard: what the earlier ones took is no option. */
internal fun discardSelection(announcement: SpellCostAnnouncement, count: Int, filter: GameObjectFilter) = SpellCostSelection(
    AdditionalCostSelectionKind.DISCARD, count,
    announcement.unspent(handCandidates(announcement.env, filter)),
    SpellCostSelection.prompt(count, "discard"),
    hiddenPoolSize = announcement.unspent(announcement.env.state.getHand(announcement.env.playerId)).size,
)

/** "Discard a card" (Force of Will), or "discard a card at random" (Sonic Burst). */
internal object DiscardCostKind : SpellCostKind<CostAtom.Discard> {
    // A same-name discard (Sphinx of the Chimes) is wired for activated-ability costs only; no
    // printed spell asks for it, so it is unpayable here rather than paid without the constraint.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.Discard, costHandler: CostHandler) =
        !cost.sameName && !cost.distinctNames &&
            costHandler.findMatchingCardsUnified(state, state.getZone(ZoneKey(payerId, Zone.HAND)), cost.filter, payerId)
                .size >= cost.count

    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.Discard, offer: SpellCostOffer): Boolean {
        if (cost.sameName || cost.distinctNames) return false
        val validDiscards = candidates(env, cost)
        if (cost.random) return validDiscards.size >= cost.count
        offer.discardTargets = validDiscards
        offer.discardCount = cost.count
        return validDiscards.size >= cost.count
    }

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.Discard) = handCandidates(env, cost.filter)

    override fun selectionCount(cost: CostAtom.Discard) = cost.selectionCount

    override fun paysUnprompted(cost: CostAtom.Discard) = cost.random

    // Costs with random elements are paid after every other cost, mana included (CR 601.2h).
    override fun payAfterMana(cost: CostAtom.Discard) = cost.random

    // A random discard selects nothing, yet still needs the cards.
    override fun canPayFrom(env: SpellCostEnumeration, cost: CostAtom.Discard, candidates: List<EntityId>) =
        candidates.size >= cost.count

    override fun draws(cost: CostAtom.Discard): List<Draw> =
        if (cost.random) RANDOM_DISCARD_DRAWS else listOf(mapOf(PaymentChannel.DISCARDED to cost.count))

    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.Discard) =
        if (cost.random) null else discardSelection(announcement, cost.count, cost.filter)

    override fun present(env: SpellCostEnumeration, cost: CostAtom.Discard, candidates: List<EntityId>) =
        if (cost.random) null else "Discard" to AdditionalCostData(
            description = cost.leadingDescription,
            costType = "DiscardCard",
            validDiscardTargets = candidates,
            discardCount = cost.count,
        )

    override fun selectionSupplied(cost: CostAtom.Discard, payment: AdditionalCostPayment) =
        !cost.random && payment.discardedCards.isNotEmpty()

    override fun validate(check: SpellCostCheck, cost: CostAtom.Discard): String? {
        if (cost.random) return validateRandomDiscard(check, cost.count, cost.filter)
        val state = check.state
        val discarded = check.payment?.discardedCards ?: emptyList()
        if (discarded.size != cost.count) {
            return "You must discard ${cost.count} card(s) to cast this spell"
        }
        val handCards = state.getZone(ZoneKey(check.playerId, Zone.HAND))
        val context = PredicateContext(controllerId = check.playerId, sourceId = check.action.cardId)
        for (cardId in discarded) {
            if (cardId !in handCards) {
                return "Card to discard is not in your hand"
            }
            if (cardId == check.action.cardId) {
                return "Cannot discard the spell being cast"
            }
            if (cost.filter != GameObjectFilter.Any &&
                !check.predicateEvaluator.matches(state, state.projectedState, cardId, cost.filter, context)
            ) {
                val cardName = state.getEntity(cardId)?.get<CardComponent>()?.name ?: "Card"
                return "$cardName doesn't match the required filter: ${cost.filter.description}"
            }
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.Discard): String? {
        if (cost.random) return payRandomDiscard(ledger, cost.count, cost.filter)
        discardAsCost(ledger, ledger.payment.discardedCards)
        return null
    }
}

/** "Discard your hand." The payer selects nothing — every card goes. */
internal object DiscardHandCostKind : SpellCostKind<CostAtom.DiscardHand> {
    override fun payAfterMana(cost: CostAtom.DiscardHand) = true

    // An empty hand discards nothing, so this is always payable (CR 118.3).
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.DiscardHand, costHandler: CostHandler) = true

    // Every card goes, so the caster picks nothing and the client submits no payment for it.
    override fun paysUnprompted(cost: CostAtom.DiscardHand) = true

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.DiscardHand): String? {
        // Every card at once, through the same shared discard path as the counted variant, so
        // madness (CR 702.35a) applies to each of them.
        // CR 601.2a: the spell has already left the hand even though the engine records the
        // stack object after payment. It cannot discard itself or trigger discard abilities.
        val hand = ledger.state.getZone(ZoneKey(ledger.playerId, Zone.HAND)) - ledger.action.cardId
        if (hand.isNotEmpty()) {
            ledger.discardedAsCostCards.addAll(hand)
            val discardResult = ledger.zones.discardCards(ledger.state, ledger.playerId, hand)
            ledger.state = discardResult.state
            ledger.events.addAll(discardResult.events)
        }
        return null
    }
}

/** "Exile a creature card from your graveyard" — exile [CostAtom.ExileFrom.count] cards from a zone. */
internal object ExileFromCostKind : SpellCostKind<CostAtom.ExileFrom> {
    // The card being cast is on the stack by the time its costs are paid (CR 601.2a before 601.2h),
    // so it is never part of its own exile pool — which is exactly what escape's "exile five
    // *other* cards from your graveyard" says. `canPay` has no cast in hand and can't exclude it.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.ExileFrom, costHandler: CostHandler): Boolean {
        val perZone = costHandler.exileCandidatesByOwner(state, cost, payerId, sourceId = null).values.map { it.size }
        return if (cost.singleZone) perZone.any { it >= cost.count } else perZone.sum() >= cost.count
    }

    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.ExileFrom, offer: SpellCostOffer): Boolean {
        val validExileTargets = env.costUtils.findExileTargets(
            env.state, env.playerId, cost,
            excludeSelfId = env.castCardId,
        )
        offer.exileTargets = validExileTargets
        offer.exileMinCount = cost.count
        return validExileTargets.size >= cost.count
    }

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.ExileFrom) =
        env.costUtils.findExileTargets(env.state, env.playerId, cost, excludeSelfId = env.castCardId)

    override fun selectionCount(cost: CostAtom.ExileFrom) = cost.selectionCount

    override fun draws(cost: CostAtom.ExileFrom): List<Draw> = listOf(mapOf(PaymentChannel.EXILED to cost.count))

    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.ExileFrom) = SpellCostSelection(
        AdditionalCostSelectionKind.EXILE, cost.count,
        announcement.unspent(candidates(announcement.env, cost)).filter { id ->
            !TargetEnumerationUtils.filterUsesManaValueEqualsX(cost.filter) ||
                announcement.env.state.getEntity(id)?.get<CardComponent>()?.manaValue == (announcement.action.xValue ?: 0)
        },
        SpellCostSelection.prompt(cost.count, if (cost.exiles) "exile" else "put into its owner's graveyard"),
        hiddenPoolSize = if (!cost.zone.isHidden) null
            else announcement.unspent(announcement.env.state.getZone(ZoneKey(announcement.env.playerId, cost.zone))).size,
    )

    // Exile costs identify their source zone so the client opens the matching picker instead of
    // assuming every exile payment comes from the graveyard.
    override fun present(env: SpellCostEnumeration, cost: CostAtom.ExileFrom, candidates: List<EntityId>): Pair<String, AdditionalCostData>? {
        val (label, costType) = when {
            // The processor cost: a pick among exiled cards. The client routes a candidate by the
            // zone it is actually in, so the graveyard-cost picker opens on the Exile pile.
            !cost.exiles && cost.zone == Zone.EXILE -> "Put from exile into graveyard" to "ExileFromGraveyard"
            cost.zone == Zone.GRAVEYARD -> "Exile from graveyard" to "ExileFromGraveyard"
            cost.zone == Zone.HAND -> "Exile from hand" to "ExileFromHand"
            else -> return null
        }
        return label to AdditionalCostData(
            description = cost.leadingDescription,
            costType = costType,
            validExileTargets = candidates,
            exileMinCount = cost.count,
            exileMaxCount = cost.count,
        )
    }

    override fun selectionSupplied(cost: CostAtom.ExileFrom, payment: AdditionalCostPayment) =
        payment.exiledCards.isNotEmpty()

    override fun validate(check: SpellCostCheck, cost: CostAtom.ExileFrom): String? {
        val state = check.state
        val exiled = check.payment?.exiledCards ?: emptyList()
        val zoneDesc = cost.zone.name.lowercase()
        if (exiled.size != cost.count) {
            return "You must choose ${cost.count} ${cost.filter.description}(s) to ${cost.description}"
        }
        // The pool follows the atom's own flags — a processor cost's cards sit in the opponents'
        // exile, never the payer's — and a GameAction is client-supplied, so membership is checked.
        val owners = if (cost.anyPlayersZone) state.turnOrder else listOf(check.playerId)
        val zonesByOwner = owners.map { state.getZone(ZoneKey(it, cost.zone)) }
        val zoneCards = zonesByOwner.flatten().toSet()
        if (cost.singleZone && zonesByOwner.none { cards -> exiled.all { it in cards } }) {
            return "All ${cost.count} cards must come from a single $zoneDesc"
        }
        val context = PredicateContext(controllerId = check.playerId, xValue = check.action.xValue ?: 0)
        if (cost.topOnly) {
            // Each graveyard is oldest first. Filter first, then take the top matching cards.
            val required = zonesByOwner.single().asReversed().asSequence()
                .filter { it != check.action.cardId && check.predicateEvaluator.matches(state, state.projectedState, it, cost.filter, context) }
                .take(cost.count).toSet()
            if (exiled.toSet() != required) return "You must ${cost.description}"
        }
        for (cardId in exiled) {
            if (cardId == check.action.cardId) {
                return "A spell can't exile itself to pay its own cost"
            }
            if (cardId !in zoneCards) {
                return if (cost.anyPlayersZone) "Chosen card is not in a legal $zoneDesc" else "Card to exile is not in your $zoneDesc"
            }
            if (!check.predicateEvaluator.matches(state, state.projectedState, cardId, cost.filter, context)) {
                val cardName = state.getEntity(cardId)?.get<CardComponent>()?.name ?: "Card"
                return "$cardName doesn't match the required filter: ${cost.filter.description}"
            }
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.ExileFrom): String? {
        val exiledCards = ledger.payment.exiledCards
        if (!cost.exiles) {
            // The processor cost: each card goes to its owner's graveyard through the ordinary
            // zone transition (a graveyard replacement still applies). Nothing was exiled, so
            // nothing is recorded as exiled-as-cost.
            for (cardId in exiledCards) {
                val transition = ledger.zones.moveToZone(ledger.state, cardId, cost.destination)
                ledger.state = transition.state
                ledger.events.addAll(transition.events)
            }
            ledger.putIntoGraveyardAsCostSnapshots.addAll(captureCardSnapshots(ledger.state, exiledCards))
            return null
        }
        ledger.exiledAsCostCards.addAll(exiledCards)
        // Rule 113.7a — freeze what a permanent last was while it is still on the battlefield; a
        // token won't be readable at all by resolution.
        if (cost.zone == Zone.BATTLEFIELD) {
            ledger.exiledAsCostSnapshots.addAll(captureEntitySnapshots(exiledCards, ledger.state))
        }
        exileFromOwnZone(ledger, exiledCards, cost.zone)
        if (cost.linkToSource && exiledCards.isNotEmpty()) {
            ledger.state = ledger.state.updateEntity(ledger.action.cardId) { c ->
                val existing = c.get<LinkedExileComponent>()?.exiledIds.orEmpty()
                c.with(LinkedExileComponent(exiledIds = existing + exiledCards))
            }
        }
        ledger.exiledCardCount = exiledCards.size
        return null
    }
}

/**
 * Collect evidence N as a *mandatory* cast cost (CR 701.59a, Urgent Necropsy). A *sum* gate, so the
 * count of cards is irrelevant; [CollectEvidenceResolver] owns the legality rule so enumeration,
 * validation and payment can't drift.
 */
internal object CollectEvidenceCostKind : SpellCostKind<CostAtom.CollectEvidence> {
    // CR 701.59b — an optional collect-evidence cast cost that can't be reached simply isn't
    // offered as a second cast action.
    //
    // A *target-derived* threshold has no price yet: this check runs before the caster announces
    // targets (CR 601.2c), and the cost isn't determined until 601.2f. It therefore withholds
    // judgement rather than guessing — the cast is offered, and an unreachable one is caught when
    // the submitted targets are validated, which is exactly the 601.2e/733 rewind the printed
    // ruling describes.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.CollectEvidence, costHandler: CostHandler) =
        CostAtomAmounts.dependsOnTargets(cost.amount) ||
            CollectEvidenceResolver.canCollect(state, payerId, CostAtomAmounts.evaluate(state, cost.amount), predicateEvaluator = costHandler.predicateEvaluator)

    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.CollectEvidence, offer: SpellCostOffer): Boolean {
        offer.collectEvidenceCost = cost
        // CR 701.59b fails closed on a threshold that is already known: a graveyard that can't
        // reach it means the spell can't be cast at all. A *target-derived* threshold isn't known
        // yet — targets are announced at CR 601.2c and the cost isn't determined until 601.2f — so
        // the cast is offered and an unreachable choice of targets is rejected at validation, which
        // is the 601.2e rewind the printed ruling describes.
        return CostAtomAmounts.dependsOnTargets(cost.amount) ||
            CollectEvidenceResolver.canCollect(
                env.state, env.playerId,
                CostAtomAmounts.evaluate(env.state, cost.amount),
                excludeCardId = env.castCardId,
                predicateEvaluator = env.predicateEvaluator
            )
    }

    // The sum-gated graveyard costs: the pool is the whole graveyard and the binding constraint is
    // a summed measure, not a count — so `selectionCount` can't express it and `canPayFrom`
    // consults the resolver instead of counting candidates.
    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.CollectEvidence) =
        CollectEvidenceResolver.candidates(env.state, env.playerId, excludeCardId = env.castCardId, predicateEvaluator = env.predicateEvaluator).cards

    override fun selectionCount(cost: CostAtom.CollectEvidence) = cost.selectionCount

    override fun draws(cost: CostAtom.CollectEvidence): List<Draw> = listOf(mapOf(PaymentChannel.EXILED to null))

    override fun canPayFrom(env: SpellCostEnumeration, cost: CostAtom.CollectEvidence, candidates: List<EntityId>) =
        CollectEvidenceResolver.canCollect(
            env.state, env.playerId,
            CostAtomAmounts.evaluate(env.state, cost.amount),
            excludeCardId = env.castCardId,
            predicateEvaluator = env.predicateEvaluator
        )

    override fun announceableX(announcement: SpellCostAnnouncement, cost: CostAtom.CollectEvidence): AnnounceableX? {
        if (cost.amount != DynamicAmount.XValue) return null
        val pool = CollectEvidenceResolver.candidates(
            announcement.env.state, announcement.env.playerId, excludeCardId = announcement.env.castCardId,
            predicateEvaluator = announcement.env.predicateEvaluator,
        )
        return AnnounceableX(0..pool.totalManaValue)
    }

    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.CollectEvidence): SpellCostSelection? {
        val state = announcement.env.state
        val required = CostAtomAmounts.evaluate(state, cost.amount, announcement.action.xValue, announcement.action.targets)
        if (required <= 0) return null
        val pool = announcement.unspent(candidates(announcement.env, cost))
        return SpellCostSelection(
            AdditionalCostSelectionKind.EXILE, 1, pool.size, pool,
            "Choose cards to exile to collect evidence $required", minTotalManaValue = required,
        )
    }

    // Collect evidence names its amount, because the amount *is* the choice — "Collect evidence
    // 10" reads the way the card is printed where a bare "Collect evidence" would not (CR 701.59).
    override fun present(env: SpellCostEnumeration, cost: CostAtom.CollectEvidence, candidates: List<EntityId>): Pair<String, AdditionalCostData>? {
        val info = CollectEvidenceResolver.costInfo(
            env.state, env.playerId,
            CostAtomAmounts.evaluate(env.state, cost.amount),
            excludeCardId = env.castCardId,
            predicateEvaluator = env.predicateEvaluator,
        ) ?: return null
        // This rail is an *alternative* cast cost (Conspiracy Unraveler), enumerated before any
        // target is announced, so a target-derived threshold would price at 0 here. Nothing prints
        // one on this rail; the atom's own description is used so that if something ever does, the
        // label reads "Collect evidence X" rather than a fabricated number.
        return cost.leadingDescription to info
    }

    override fun selectionSupplied(cost: CostAtom.CollectEvidence, payment: AdditionalCostPayment) =
        payment.exiledCards.isNotEmpty()

    // A GameAction is client-supplied: never trust the submitted selection.
    override fun validate(check: SpellCostCheck, cost: CostAtom.CollectEvidence): String? {
        val exiled = check.payment?.exiledCards ?: emptyList()
        // CR 601.2f — the threshold is determined here, from the targets announced at 601.2c, and
        // then locked in. Urgent Necropsy's ruling spells the consequence out: if the graveyard
        // can't reach it, the caster can't choose to collect evidence at all, so this rejection
        // *is* the 601.2e illegal-cast rewind rather than a discount.
        val required = CostAtomAmounts.evaluate(check.state, cost.amount, check.action.xValue, check.action.targets)
        if (!CollectEvidenceResolver.isLegalSelection(check.state, check.playerId, required, exiled, excludeCardId = check.action.cardId, predicateEvaluator = check.predicateEvaluator)) {
            return "You must exile cards with total mana value $required or " +
                "greater from your graveyard to collect evidence $required"
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.CollectEvidence): String? {
        val collected = CollectEvidenceResolver.collect(
            ledger.zones,
            state = ledger.state,
            playerId = ledger.playerId,
            // Priced from the same targets validate read, so the payment can't drift from the
            // check that allowed it.
            amount = CostAtomAmounts.evaluate(ledger.state, cost.amount, ledger.action.xValue, ledger.action.targets),
            chosenCards = ledger.payment.exiledCards,
            sourceName = ledger.cardDefinitionName ?: "Collect evidence",
        )
        if (collected is CollectEvidenceResolver.Result.Success) {
            ledger.state = collected.state
            ledger.events.addAll(collected.events)
        }
        return null
    }
}

/**
 * Exile any number of cards from your graveyard whose measure reaches a floor — a sum (Baron Helmut
 * Zemo's pips) or a union of card types (Nethergoyf's escape cost, "four or more card types among
 * them"). [GraveyardTotalExileResolver] owns the legality rule, so enumeration, validation and
 * payment can't drift; the spell being cast is on the stack by the time costs are paid (CR 601.2a
 * before 601.2h), so it is never in its own pool.
 */
internal object ExileFromGraveyardForTotalCostKind : SpellCostKind<CostAtom.ExileFromGraveyardForTotal> {
    // Fails closed (CR 118.3): a graveyard that can't reach the floor means the cast isn't offered.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.ExileFromGraveyardForTotal, costHandler: CostHandler) =
        GraveyardTotalExileResolver.canPay(state, payerId, cost.measure, cost.minTotal, cost.filter, predicateEvaluator = costHandler.predicateEvaluator)

    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.ExileFromGraveyardForTotal, offer: SpellCostOffer) =
        canPayFrom(env, cost, emptyList())

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.ExileFromGraveyardForTotal) =
        GraveyardTotalExileResolver
            .candidates(env.state, env.playerId, cost.measure, cost.filter, excludeCardId = env.castCardId, predicateEvaluator = env.predicateEvaluator).cards

    override fun selectionCount(cost: CostAtom.ExileFromGraveyardForTotal) = cost.selectionCount

    override fun draws(cost: CostAtom.ExileFromGraveyardForTotal): List<Draw> = listOf(mapOf(PaymentChannel.EXILED to null))

    override fun canPayFrom(env: SpellCostEnumeration, cost: CostAtom.ExileFromGraveyardForTotal, candidates: List<EntityId>) =
        GraveyardTotalExileResolver
            .canPay(env.state, env.playerId, cost.measure, cost.minTotal, cost.filter, excludeCardId = env.castCardId, predicateEvaluator = env.predicateEvaluator)

    override fun present(env: SpellCostEnumeration, cost: CostAtom.ExileFromGraveyardForTotal, candidates: List<EntityId>): Pair<String, AdditionalCostData>? {
        val info = GraveyardTotalExileResolver.costInfo(env.state, env.playerId, cost, excludeCardId = env.castCardId, predicateEvaluator = env.predicateEvaluator)
            ?: return null
        return "Exile from graveyard" to info
    }

    override fun selectionSupplied(cost: CostAtom.ExileFromGraveyardForTotal, payment: AdditionalCostPayment) =
        payment.exiledCards.isNotEmpty()

    // A GameAction is client-supplied: the submitted selection is re-checked against the pool and
    // the floor. The cast card is already on the stack here, so it can't appear in the pool.
    override fun validate(check: SpellCostCheck, cost: CostAtom.ExileFromGraveyardForTotal): String? {
        val candidates = GraveyardTotalExileResolver.candidates(
            check.state, check.playerId, cost.measure, cost.filter,
            excludeCardId = check.action.cardId, predicateEvaluator = check.predicateEvaluator,
        )
        val exiled = check.payment?.exiledCards ?: emptyList()
        if (!GraveyardTotalExileResolver.isLegalSelection(candidates, cost.minTotal, exiled)) {
            return "Those cards don't pay this cost: ${cost.description}"
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.ExileFromGraveyardForTotal): String? {
        val candidates = GraveyardTotalExileResolver.candidates(
            ledger.state, ledger.playerId, cost.measure, cost.filter,
            excludeCardId = ledger.action.cardId, predicateEvaluator = ledger.costHandler.predicateEvaluator,
        )
        val toExile = GraveyardTotalExileResolver.resolveSelection(candidates, cost.minTotal, ledger.payment.exiledCards)
        if (toExile.isEmpty()) return "Cannot pay ${cost.description}"
        val (exiledState, events) = GraveyardTotalExileResolver.exile(ledger.zones, ledger.state, toExile)
        ledger.state = exiledState
        ledger.events.addAll(events)
        ledger.exiledAsCostCards.addAll(toExile)
        ledger.exiledCardCount = toExile.size
        return null
    }
}

/** "Tap an untapped artifact you control" (Zahid, Guardian of the Great Door). */
internal object TapPermanentsCostKind : SpellCostKind<CostAtom.TapPermanents> {
    // The untap mirror (Halo Fountain) is wired for activated abilities only; no printed spell
    // asks for it, so it is unpayable here rather than paid as a tap.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.TapPermanents, costHandler: CostHandler) =
        !cost.untaps && SharedCreatureTypeTapCost.eligible(
            state, cost, costHandler.findUntappedMatchingPermanentsUnified(state, payerId, cost.filter)
        ).size >= cost.count

    // Mirrors ReturnToHand's selection model — permanents you control, chosen by the caster — but
    // the payment taps instead of bouncing.
    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.TapPermanents, offer: SpellCostOffer): Boolean {
        if (cost.untaps) return false
        val validTapTargets = candidates(env, cost)
        offer.tapTargets = validTapTargets
        offer.tapCount = cost.count
        return validTapTargets.size >= cost.count
    }

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.TapPermanents) =
        SharedCreatureTypeTapCost.eligible(
            env.state, cost,
            env.costUtils.findAbilityTapTargets(
                env.state, env.playerId, cost.filter, if (cost.excludeSelf) env.castCardId else null
            )
        )

    override fun selectionCount(cost: CostAtom.TapPermanents) = cost.selectionCount

    override fun draws(cost: CostAtom.TapPermanents): List<Draw> = listOf(mapOf(PaymentChannel.TAPPED to cost.count))

    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.TapPermanents) = SpellCostSelection(
        AdditionalCostSelectionKind.TAP, cost.count,
        announcement.unspent(candidates(announcement.env, cost), taps = true),
        SpellCostSelection.prompt(cost.count, "tap"),
    )

    override fun present(env: SpellCostEnumeration, cost: CostAtom.TapPermanents, candidates: List<EntityId>) =
        "Tap" to AdditionalCostData(
            description = cost.leadingDescription,
            costType = "TapPermanents",
            validTapTargets = candidates,
            tapCount = cost.count,
        )

    override fun selectionSupplied(cost: CostAtom.TapPermanents, payment: AdditionalCostPayment) =
        payment.tappedPermanents.isNotEmpty()

    override fun validate(check: SpellCostCheck, cost: CostAtom.TapPermanents): String? {
        val state = check.state
        val projected = state.projectedState
        if (cost.untaps) return "Untap costs are not supported on spells"
        val tapped = check.payment?.tappedPermanents ?: emptyList()
        if (tapped.size != cost.count) {
            return "You must tap ${cost.count} ${cost.filter.description}(s) to cast this spell"
        }
        val context = PredicateContext(controllerId = check.playerId)
        for (permId in tapped) {
            val permContainer = state.getEntity(permId)
                ?: return "Tapped permanent not found: $permId"
            val permCard = permContainer.get<CardComponent>()
                ?: return "Tapped entity is not a card: $permId"
            if (projected.getController(permId) != check.playerId) {
                return "You can only tap permanents you control"
            }
            if (!state.canTapForCost(permId, permContainer)) {
                return state.tapCostError(permId, "${permCard.name} is already tapped")
            }
            if (permId !in state.getBattlefield()) {
                return "Tapped permanent is not on the battlefield: $permId"
            }
            if (!check.predicateEvaluator.matches(state, projected, permId, cost.filter, context)) {
                return "${permCard.name} doesn't match the required filter: ${cost.filter.description}"
            }
        }
        if (!SharedCreatureTypeTapCost.satisfiedBy(state, cost, tapped)) {
            return "The tapped permanents must share a creature type"
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.TapPermanents): String? {
        for (permId in ledger.payment.tappedPermanents) {
            val (tappedState, tapEvent) = tap(ledger.state, permId)
            ledger.state = tappedState
            ledger.events.addAll(tapEvent)
            ledger.tappedAsCostPermanents.add(permId)
        }
        return null
    }
}

/** "Return a permanent you control to its owner's hand" (Fear of Isolation). */
internal object ReturnToHandCostKind : SpellCostKind<CostAtom.ReturnToHand> {
    override fun payAfterMana(cost: CostAtom.ReturnToHand) = true

    override fun announceableX(announcement: SpellCostAnnouncement, cost: CostAtom.ReturnToHand): AnnounceableX? =
        if (cost.exactly == null) null else AnnounceableX(0..announcement.spare(cost, candidates(announcement.env, cost)))

    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.ReturnToHand): SpellCostSelection {
        val count = cost.countForCast(announcement.action.xValue)
        return SpellCostSelection(
            AdditionalCostSelectionKind.RETURN_TO_HAND, count,
            announcement.unspent(candidates(announcement.env, cost)),
            SpellCostSelection.prompt(count, "return to hand"),
        )
    }

    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.ReturnToHand, costHandler: CostHandler): Boolean {
        val battlefield = state.getBattlefield()
        val pool = if (cost.youControl) battlefield.filter { state.projectedState.getController(it) == payerId } else battlefield
        return costHandler.findMatchingCardsUnified(state, pool, cost.filter, payerId).size >= cost.count
    }

    // "As an additional cost to cast this spell, return [count] permanent(s) matching [filter] you
    // control to its owner's hand." Permanents you control, no destruction.
    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.ReturnToHand, offer: SpellCostOffer): Boolean {
        val validBounceTargets = candidates(env, cost)
        offer.bounceTargets = validBounceTargets
        offer.bounceCount = cost.count
        return validBounceTargets.size >= cost.count
    }

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.ReturnToHand) =
        env.costUtils.findAbilityBounceTargets(env.state, env.playerId, cost.filter, cost.youControl)

    override fun selectionCount(cost: CostAtom.ReturnToHand) = cost.selectionCount

    override fun draws(cost: CostAtom.ReturnToHand): List<Draw> =
        listOf(mapOf(PaymentChannel.BOUNCED to cost.count.takeIf { cost.exactly == null }))

    override fun present(env: SpellCostEnumeration, cost: CostAtom.ReturnToHand, candidates: List<EntityId>) =
        "Return to hand" to AdditionalCostData(
            description = cost.leadingDescription,
            costType = "BouncePermanent",
            validBounceTargets = candidates,
            bounceCount = cost.count,
            countIsX = cost.exactly != null,
        )

    override fun selectionSupplied(cost: CostAtom.ReturnToHand, payment: AdditionalCostPayment) =
        payment.bouncedPermanents.isNotEmpty()

    override fun validate(check: SpellCostCheck, cost: CostAtom.ReturnToHand): String? {
        val state = check.state
        val projected = state.projectedState
        val bounced = check.payment?.bouncedPermanents ?: emptyList()
        val required = cost.countForCast(check.action.xValue)
        if (bounced.size != required) {
            return "You must return exactly $required ${cost.filter.description}(s) you control to cast this spell"
        }
        val context = PredicateContext(controllerId = check.playerId)
        for (permId in bounced) {
            val permContainer = state.getEntity(permId)
                ?: return "Returned permanent not found: $permId"
            val permCard = permContainer.get<CardComponent>()
                ?: return "Returned entity is not a card: $permId"
            if (projected.getController(permId) != check.playerId) {
                return "You can only return permanents you control"
            }
            if (permId !in state.getBattlefield()) {
                return "Returned permanent is not on the battlefield: $permId"
            }
            if (!check.predicateEvaluator.matches(state, projected, permId, cost.filter, context)) {
                return "${permCard.name} doesn't match the required filter: ${cost.filter.description}"
            }
        }
        return null
    }

    // ZoneTransitionService.moveToZone handles attached auras/equipment and tokens ceasing to exist.
    override fun pay(ledger: SpellCostLedger, cost: CostAtom.ReturnToHand): String? {
        // A mana ability used for this cast may have sacrificed one of them (Squandered Resources).
        val battlefield = ledger.state.getBattlefield().toSet()
        if (ledger.payment.bouncedPermanents.any { it !in battlefield }) {
            return "A permanent chosen to return to hand is no longer on the battlefield"
        }
        val tr = ledger.zones.moveToZoneBatch(ledger.state, ledger.payment.bouncedPermanents, Zone.HAND)
        ledger.state = tr.state
        ledger.events.addAll(tr.events)
        return null
    }
}

/**
 * A variable-count permanent cost. Teamwork N's "tap any number of creatures you control with
 * total power N or more" (CR 702.194a) is a declared optional cost, enumerated on the optional-cost
 * rail rather than here. A spell's own printed "you may sacrifice any number of Spirits" (Devouring
 * Greed) is offered on the main rail through [enumerate], as the `SacrificeVariable` picker, and
 * "tap any number of untapped creatures you control" (Burn at the Stake) as the `TapVariable` one.
 */
internal object VariablePermanentsCostKind : SpellCostKind<CostAtom.VariablePermanents> {
    // A sacrifice can tap for mana first. A tap cost still reserves its sources up front.
    override fun payAfterMana(cost: CostAtom.VariablePermanents) = cost.action == PermanentCostAction.SACRIFICE

    /** Whether [cost] is "sacrifice X …" — its whole count is the X announced with the cast. */
    private fun countIsX(cost: CostAtom.VariablePermanents) = cost.exactly == DynamicAmount.XValue

    override fun announceableX(announcement: SpellCostAnnouncement, cost: CostAtom.VariablePermanents): AnnounceableX? =
        if (!countIsX(cost)) null
        else AnnounceableX(cost.minCount..announcement.spare(cost, candidates(announcement.env, cost), taps = cost.action == PermanentCostAction.TAP))

    // "Sacrifice X" takes exactly the announced X; "tap any number", whatever its player picks. A
    // submitted cast that taps none names none either, so that is only asked for one an effect makes.
    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.VariablePermanents): SpellCostSelection? {
        if (!countIsX(cost) && (!announcement.action.askCostLeg || announcement.action.additionalCostPayment?.variableCostPermanents != null)) return null
        val options = announcement.unspent(candidates(announcement.env, cost), taps = cost.action == PermanentCostAction.TAP)
        val verb = VariablePermanentsCost.verb(cost.action)
        if (countIsX(cost)) {
            val x = maxOf(announcement.action.xValue ?: 0, cost.minCount)
            return SpellCostSelection(AdditionalCostSelectionKind.VARIABLE_PERMANENTS, x, options, SpellCostSelection.prompt(x, verb))
        }
        return SpellCostSelection(
            AdditionalCostSelectionKind.VARIABLE_PERMANENTS, cost.minCount, minOf(cost.maxCount ?: options.size, options.size), options,
            "Choose any number of ${cost.filter.description}s to $verb",
        )
    }

    // Payable when the payer has enough candidates to clear both floors. No `sourceId` is passed —
    // a *spell's* additional cost has no source permanent on the battlefield to exclude (teamwork
    // sets `excludeSelf = false` anyway).
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.VariablePermanents, costHandler: CostHandler) =
        VariablePermanentsCost.canPay(state, payerId, cost, predicateEvaluator = costHandler.predicateEvaluator)

    // Sacrifice and tap have main-rail pickers; exile as a spell's printed variable additional cost
    // has no card yet. Teamwork's tap is the same atom but a *declared* optional cost, offered on
    // the optional-cost rail instead (its total-power floor makes it a `TapForTotalPower` picker).
    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.VariablePermanents, offer: SpellCostOffer): Boolean {
        if (cost.action != PermanentCostAction.EXILE) {
            offer.variablePermanentsCost = cost
            offer.variablePermanentsTargets = candidates(env, cost)
        }
        return VariablePermanentsCost.canPay(env.state, env.playerId, cost, predicateEvaluator = env.predicateEvaluator)
    }

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.VariablePermanents) =
        VariablePermanentsCost.candidates(env.state, env.playerId, cost, predicateEvaluator = env.predicateEvaluator)

    override fun selectionCount(cost: CostAtom.VariablePermanents) = cost.selectionCount

    override fun canPayFrom(env: SpellCostEnumeration, cost: CostAtom.VariablePermanents, candidates: List<EntityId>) =
        VariablePermanentsCost.canPay(env.state, env.playerId, cost, predicateEvaluator = env.predicateEvaluator)

    override fun present(env: SpellCostEnumeration, cost: CostAtom.VariablePermanents, candidates: List<EntityId>) =
        when (cost.action) {
            PermanentCostAction.SACRIFICE -> "Sacrifice" to sacrificeVariableData(cost, candidates)
            PermanentCostAction.TAP -> "Tap" to tapVariableData(cost, candidates)
            PermanentCostAction.EXILE -> null
        }

    /** The main-rail picker for a spell's own variable permanent cost, by what it does with them. */
    fun variableData(cost: CostAtom.VariablePermanents, candidates: List<EntityId>) = when (cost.action) {
        PermanentCostAction.TAP -> tapVariableData(cost, candidates)
        else -> sacrificeVariableData(cost, candidates)
    }

    /**
     * The `TapVariable` picker: "tap any number of untapped creatures you control" (Burn at the
     * Stake) — choose between [CostAtom.VariablePermanents.minCount] and all of [candidates], each
     * untapped (CR 701.26a; summoning sickness doesn't matter, CR 302.6). The chosen ids come back
     * as `additionalCostPayment.variableCostPermanents`, like the sacrifice twin's.
     */
    fun tapVariableData(cost: CostAtom.VariablePermanents, candidates: List<EntityId>) =
        AdditionalCostData(
            description = cost.leadingDescription,
            costType = "TapVariable",
            validTapTargets = candidates,
            tapCount = cost.minCount,
        )

    /**
     * The `SacrificeVariable` picker: choose between [CostAtom.VariablePermanents.minCount] and all
     * of [candidates] — or, for an [CostAtom.VariablePermanents.exactly] cost, exactly the cast's
     * announced X (`countIsX`). The chosen ids come back as
     * `additionalCostPayment.variableCostPermanents`.
     */
    fun sacrificeVariableData(cost: CostAtom.VariablePermanents, candidates: List<EntityId>) =
        AdditionalCostData(
            description = cost.leadingDescription,
            costType = "SacrificeVariable",
            validSacrificeTargets = candidates,
            sacrificeCount = cost.minCount,
            countIsX = countIsX(cost),
        )

    override fun selectionSupplied(cost: CostAtom.VariablePermanents, payment: AdditionalCostPayment) =
        !payment.variableCostPermanents.isNullOrEmpty()

    override fun validate(check: SpellCostCheck, cost: CostAtom.VariablePermanents): String? {
        val state = check.state
        val projected = state.projectedState
        val chosen = check.payment?.variableCostPermanents ?: emptyList()
        val verb = VariablePermanentsCost.verb(cost.action)
        // "Sacrifice X creatures": exactly the announced X (CR 601.2b), which may be 0. An
        // unannounced X reads as 0, the cast's usual default.
        if (countIsX(cost)) {
            val x = check.action.xValue ?: 0
            if (chosen.size != x) {
                return "You must $verb exactly $x ${cost.filter.description}(s) to cast this spell (X = $x)"
            }
        }
        if (chosen.size < cost.minCount) {
            return "You must $verb at least ${cost.minCount} ${cost.filter.description}(s) to cast this spell"
        }
        val maxCount = cost.maxCount
        if (maxCount != null && chosen.size > maxCount) {
            return "You may $verb at most $maxCount ${cost.filter.description}(s) to cast this spell"
        }
        val context = PredicateContext(controllerId = check.playerId)
        for (permId in chosen) {
            val permContainer = state.getEntity(permId)
                ?: return "Permanent to $verb not found: $permId"
            val permCard = permContainer.get<CardComponent>()
                ?: return "Entity to $verb is not a card: $permId"
            if (permId !in state.getBattlefield()) {
                return "Permanent to $verb is not on the battlefield: $permId"
            }
            if (projected.getController(permId) != check.playerId) {
                return "You can only $verb permanents you control"
            }
            // CR 701.26a — only untapped permanents can be tapped. Summoning sickness (CR 302.6)
            // governs the {T} symbol, not a tap paid as a cost, so a creature that entered this
            // turn may still pay (as with crew, CR 702.122b).
            if (cost.action == PermanentCostAction.TAP && !state.canTapForCost(permId, permContainer)) {
                return state.tapCostError(permId, "${permCard.name} is already tapped")
            }
            if (cost.action == PermanentCostAction.SACRIFICE && !SacrificeCostLegality.canSacrificeForCost(state, permId)) {
                return "${permCard.name} can't be sacrificed to cast this spell"
            }
            if (!check.predicateEvaluator.matches(state, projected, permId, cost.filter, context)) {
                return "${permCard.name} doesn't match the required filter: ${cost.filter.description}"
            }
        }
        // The measure floor — Teamwork N's "with total power N or more" (CR 702.194a), summed from
        // projected power so a lord bonus counts.
        if (cost.minMeasure > 0) {
            val measured = VariablePermanentsCost.measure(state, cost.xMeasure, chosen)
            if (measured < cost.minMeasure) {
                return "The permanents you chose have ${VariablePermanentsCost.measureName(cost.xMeasure)} " +
                    "$measured; ${cost.minMeasure} or more is required"
            }
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.VariablePermanents): String? {
        // Validation already re-checked control, filter, and the measure floor.
        val chosen = ledger.payment.variableCostPermanents.orEmpty()
        when (cost.action) {
            PermanentCostAction.TAP -> {
                // The tap carries its *cause* ([TapReason]), which is what lets "whenever this
                // becomes tapped to pay a teamwork cost" (Agent Maria Hill) tell a teamwork tap apart
                // from an attack, crew, or mana tap — all of which are also performed by the
                // creature's own controller, so `tappedById` can't separate them. The cause comes
                // from the *declared cast-choice slot*, not from the atom: `VariablePermanents(TAP)`
                // is a generic atom any mechanic may reuse, and it is teamwork's declaration
                // (CR 601.2b / 702.194a) that makes this a teamwork tap. Stamped only on the cost the
                // declared optional ability actually contributed, so a card's own printed tap cost
                // isn't relabelled by an unrelated declaration. Tapping itself goes through
                // [VariablePermanentsCost.tapAll] — the single tap site for this atom, shared with
                // the activated-ability payer in `CostHandler`.
                val reason = if (AdditionalCost.Atom(cost) in ledger.declaredSlotCosts) {
                    TapReason.forChoiceSlot(ledger.action.declaredCostSlot)
                } else {
                    TapReason.UNSPECIFIED
                }
                val (tappedState, tapEvents) = VariablePermanentsCost.tapAll(ledger.state, chosen, reason)
                ledger.state = tappedState
                ledger.events.addAll(tapEvents)
                // Recorded on the spell (CR 601.2h) so "the number of creatures tapped this way"
                // (`ContextPropertyKey.TAPPED_AS_COST_COUNT`) and `EffectTarget.TappedAsCost` read them.
                ledger.tappedAsCostPermanents.addAll(chosen)
            }
            PermanentCostAction.SACRIFICE -> {
                // A mana ability may have used one up or changed whether it matches the filter.
                val check = SpellCostCheck(ledger.state, ledger.action, ledger.costHandler, ledger.costHandler.predicateEvaluator, ledger.share)
                validate(check, cost)?.let { return it }
                ledger.sacrificedSnapshots.addAll(ledger.zones.predicateEvaluator.lastKnownInformation(ledger.state, chosen))
                ledger.sacrificeEach(chosen)
            }
            PermanentCostAction.EXILE -> {
                val tr = ledger.zones.moveToZoneBatch(ledger.state, chosen, Zone.EXILE)
                ledger.state = tr.state
                ledger.events.addAll(tr.events)
            }
        }
        return null
    }
}

/**
 * "Reveal an Elf card from your hand" (Wren's Run Vanquisher). The cards stay in hand (CR 701.20b):
 * the caster picks which to publish and nothing moves.
 */
internal object RevealFromHandCostKind : SpellCostKind<CostAtom.RevealFromHand> {
    // A shared-color reveal (Illuminated Folio) is wired for activated-ability costs only; no
    // printed spell asks for it, so it is unpayable here rather than paid without the constraint.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.RevealFromHand, costHandler: CostHandler) =
        !cost.sharedColor &&
            costHandler.findMatchingCardsUnified(state, state.getZone(ZoneKey(payerId, Zone.HAND)), cost.filter, payerId)
                .size >= cost.count

    // The spell itself is on its way to the stack, so it is excluded from its own candidate pool.
    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.RevealFromHand, offer: SpellCostOffer): Boolean {
        if (cost.entireHand) return true
        if (cost.sharedColor) return false
        val validReveals = candidates(env, cost)
        offer.revealTargets = validReveals
        offer.revealCount = cost.count
        return validReveals.size >= cost.count
    }

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.RevealFromHand) = handCandidates(env, cost.filter)

    override fun selectionCount(cost: CostAtom.RevealFromHand) = cost.selectionCount

    // Its own pool/count fields rather than behold's: behold also offers battlefield permanents
    // (CR 701.4a), which can never pay this.
    override fun present(env: SpellCostEnumeration, cost: CostAtom.RevealFromHand, candidates: List<EntityId>) =
        "Reveal" to AdditionalCostData(
            description = cost.leadingDescription,
            costType = "RevealCard",
            validRevealTargets = candidates,
            revealCount = cost.count,
        )

    override fun selectionSupplied(cost: CostAtom.RevealFromHand, payment: AdditionalCostPayment) =
        payment.revealedCards.isNotEmpty()

    // The chosen cards must be in the caster's hand and match the filter. They stay there, so this
    // validates a selection rather than a zone change.
    override fun validate(check: SpellCostCheck, cost: CostAtom.RevealFromHand): String? {
        val state = check.state
        val revealed = check.payment?.revealedCards ?: emptyList()
        val filterDesc = cost.filter.description
        if (revealed.size != cost.count) {
            return "You must reveal ${cost.count} $filterDesc from your hand to cast this spell"
        }
        val hand = state.getZone(ZoneKey(check.playerId, Zone.HAND))
        val revealContext = PredicateContext(controllerId = check.playerId)
        for (revealedId in revealed) {
            val card = state.getEntity(revealedId)?.get<CardComponent>()
                ?: return "Revealed card not found: $revealedId"
            if (revealedId !in hand) {
                return "${card.name} is not in your hand"
            }
            if (!check.predicateEvaluator.matches(state, state.projectedState, revealedId, cost.filter, revealContext)) {
                return "${card.name} doesn't match the required filter: $filterDesc"
            }
        }
        return null
    }

    // Revealing publishes the cards and moves nothing, so paying is the event alone — the cards
    // stay in hand and are still castable later. Each card's in-hand characteristics are captured
    // too, for "the revealed card's power" (`EffectTarget.RevealedAsCost`): its ruling reads the
    // power the card last had in hand if it has left by resolution.
    override fun paysUnprompted(cost: CostAtom.RevealFromHand) = cost.entireHand

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.RevealFromHand): String? {
        // As with DiscardHand, the physical move to the stack happens after payment.
        val revealed = if (cost.entireHand) {
            ledger.state.getZone(ZoneKey(ledger.playerId, Zone.HAND)) - ledger.action.cardId
        } else ledger.payment.revealedCards
        if (revealed.isNotEmpty()) {
            ledger.revealedAsCostSnapshots.addAll(captureCardSnapshots(ledger.state, revealed))
            ledger.events.add(
                CardsRevealedEvent(
                    revealingPlayerId = ledger.playerId,
                    cardIds = revealed,
                    cardNames = revealed.map { ledger.state.getEntity(it)?.get<CardComponent>()?.name ?: "Unknown" },
                    source = ledger.state.getEntity(ledger.action.cardId)?.get<CardComponent>()?.name,
                )
            )
        }
        return null
    }
}

/**
 * "Remove three counters from among creatures you control" (Dawnhand Dissident's granted cost). The
 * client sends the typed per-entity, per-counter-type removals
 * ([AdditionalCostPayment.distributedCounterRemovals]), so the player explicitly picks which counter
 * types come off each creature.
 *
 * A `count` of [DynamicAmount.XValue] ("remove X loyalty counters from among planeswalkers you
 * control", Light Up the Night's flashback) owes exactly the announced X: the cast offer carries
 * [announceableX] as its X ceiling, and the removals must total `action.xValue`.
 */
internal object RemoveCountersCostKind : SpellCostKind<CostAtom.RemoveCounters> {
    private fun fixedCount(cost: CostAtom.RemoveCounters): Int = (cost.count as? DynamicAmount.Fixed)?.amount ?: 0

    private fun isX(cost: CostAtom.RemoveCounters) = cost.count is DynamicAmount.XValue && !cost.self

    override fun announceableX(announcement: SpellCostAnnouncement, cost: CostAtom.RemoveCounters): AnnounceableX? =
        if (!isX(cost)) null
        else AnnounceableX(0..with(announcement.env) { CounterRemovalPool.available(state, playerId, cost, sourceId = null, predicateEvaluator) })

    // The caster says how many counters come off each object. Off one that holds several kinds the
    // cost accepts, they come in the order it holds them: no printed spell has such a cost.
    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.RemoveCounters): SpellCostSelection {
        val env = announcement.env
        val count = if (isX(cost)) announcement.action.xValue ?: 0 else fixedCount(cost)
        val counters = CounterRemovalPool.members(env.state, env.playerId, cost, sourceId = null, env.predicateEvaluator)
            .associateWith { id -> CounterRemovalPool.removable(env.state, id).filterKeys(cost::accepts) }
            .filterValues { it.isNotEmpty() }
        return SpellCostSelection(
            AdditionalCostSelectionKind.REMOVE_COUNTERS, count, count, counters.keys.toList(),
            "Choose where to remove ${quantify(count, "${cost.counterType?.printed.orEmpty()} counter".trim())} from",
            counters = counters,
        )
    }

    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.RemoveCounters, offer: SpellCostOffer): Boolean {
        if (cost.reductionPerCounter > 0) {
            offer.counterReduction = cost.reductionPerCounter * counterPool(env, cost).sumOf { it.availableCounters }
        }
        return true
    }

    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.RemoveCounters, costHandler: CostHandler): Boolean {
        val needed = fixedCount(cost)
        if (needed <= 0) return true
        return CounterRemovalPool.available(state, payerId, cost, sourceId = null, costHandler.predicateEvaluator) >= needed
    }

    // The pool is counters, not objects, so affordability sums what the matching permanents carry
    // rather than counting candidates.
    override fun canPayFrom(env: SpellCostEnumeration, cost: CostAtom.RemoveCounters, candidates: List<EntityId>): Boolean {
        val needed = fixedCount(cost)
        return needed <= 0 || counterPool(env, cost).sumOf { it.availableCounters } >= needed
    }

    override fun present(env: SpellCostEnumeration, cost: CostAtom.RemoveCounters, candidates: List<EntityId>) =
        "Remove counters" to AdditionalCostData(
            description = cost.description.replaceFirstChar { it.uppercase() },
            costType = "RemoveCounters",
            counterRemovalCreatures = counterPool(env, cost),
            distributedCounterRemovalTotal = fixedCount(cost),
        )

    private fun counterPool(env: SpellCostEnumeration, cost: CostAtom.RemoveCounters) =
        env.costUtils.buildRemoveCountersPermanents(env.state, env.playerId, cost)

    override fun validate(check: SpellCostCheck, cost: CostAtom.RemoveCounters): String? {
        val state = check.state
        val pool = CounterRemovalPool.members(state, check.playerId, cost, sourceId = null, check.predicateEvaluator)
        val removals = check.payment?.distributedCounterRemovals ?: emptyList()
        val total = removals.sumOf { it.count }
        if (isX(cost)) {
            val x = check.action.xValue ?: 0
            if (total != x) return "To cast this spell you must ${cost.description} (X is $x, you chose $total)"
        }
        if (total < fixedCount(cost)) return "To cast this spell you must ${cost.description}"
        val demanded = mutableMapOf<Pair<EntityId, CounterType>, Int>()
        for (removal in removals) {
            if (removal.count <= 0) {
                return "Counter removal count must be positive"
            }
            val permContainer = state.getEntity(removal.entityId)
                ?: return "Counter removal target not found: ${removal.entityId}"
            permContainer.get<CardComponent>()
                ?: return "Counter removal target is not a card: ${removal.entityId}"
            if (removal.entityId !in pool) {
                val name = state.getEntity(removal.entityId)?.get<CardComponent>()?.name ?: "That object"
                return "$name can't supply counters for this cost: ${cost.description}"
            }
            if (!cost.accepts(CounterType.of(removal.counterType))) {
                return "That counter type cannot pay this cost"
            }
            val key = removal.entityId to CounterType.of(removal.counterType)
            demanded[key] = (demanded[key] ?: 0) + removal.count
        }
        for ((key, demandedCount) in demanded) {
            val (entityId, counterType) = key
            val actual = CounterRemovalPool.countersOn(state, entityId, counterType)
            if (actual < demandedCount) {
                return "Creature does not have $demandedCount ${counterType.printed} counters to remove"
            }
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.RemoveCounters): String? {
        for (removal in ledger.payment.distributedCounterRemovals) {
            val container = ledger.state.getEntity(removal.entityId) ?: continue
            val existing = container.get<CountersComponent>() ?: continue
            val resolvedType = CounterType.of(removal.counterType)
            ledger.state = ledger.state.updateEntity(removal.entityId) { c ->
                c.with(existing.withRemoved(resolvedType, removal.count))
            }
            ledger.events.add(CountersRemovedEvent(
                entityId = removal.entityId,
                counterType = resolvedType,
                amount = removal.count,
                entityName = container.get<CardComponent>()?.name ?: "Permanent",
                removedBy = ledger.playerId
            ))
        }
        return null
    }
}

/**
 * "Pay 2 life" (Timeline Culler's warp). Auto-paid: the amount is priced from game state alone
 * (a constant, or a [com.wingedsheep.sdk.scripting.values.DynamicAmount.CommanderColorIdentityCount]), so there is
 * nothing to choose.
 */
internal object PayLifeCostKind : SpellCostKind<CostAtom.PayLife> {
    // CR 810.9a — affordability uses the team's shared total in Two-Headed Giant.
    // CR 119.4 — a player may pay life only if their life total is >= the payment.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.PayLife, costHandler: CostHandler) =
        CostAtomAmounts.canPayLife(
            state, payerId, CostAtomAmounts.life(state, cost, payerId, costHandler.predicateEvaluator), LifePaymentPurpose.CAST_SPELL
        )

    // Mode-level and cast-level affordability gate, so "discard a card or pay 3 life" doesn't
    // surface a Pay-3-Life action to a caster with fewer than 3 life (Bitter Triumph). Validation
    // still backstops it.
    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.PayLife, offer: SpellCostOffer): Boolean {
        offer.lifeRequired += CostAtomAmounts.life(env.state, cost, env.playerId, env.predicateEvaluator, env.castCardId)
        return CostAtomAmounts.canPayLife(env.state, env.playerId, env.reservedLife + offer.lifeRequired, LifePaymentPurpose.CAST_SPELL)
    }

    override fun validate(check: SpellCostCheck, cost: CostAtom.PayLife): String? {
        // CR 119.4 — you can't pay life unless you have at least that much (CR 810.9a — team total)
        val life = lifeToPay(check, cost)
        if (!CostAtomAmounts.canPayLife(check.state, check.playerId, life, LifePaymentPurpose.CAST_SPELL)) {
            return "Not enough life to pay $life life"
        }
        return null
    }

    override fun lifeToPay(check: SpellCostCheck, cost: CostAtom.PayLife) =
        CostAtomAmounts.life(check.state, cost, check.playerId, check.predicateEvaluator, check.action.cardId)
}

/**
 * The atoms that are never a spell's additional cost: mana isn't produced as one; put-counters-on-self
 * and reveal-the-noted-type are ability-scoped (a spell on the stack has no permanent to accrue counters
 * on, nor one carrying a secret note); a spell is attached to nothing, so unattaching is ability-only;
 * putting cards from hand on the library (Leashling) is only printed on abilities;
 * mill and exile-from-library-top are activated-ability costs. Never payable here, so validation and
 * payment have nothing to do.
 */
internal object AbilityOnlyAtomCostKind : SpellCostKind<CostAtom> {
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom, costHandler: CostHandler) = false
}

/**
 * "As an additional cost to cast this spell, put a -1/-1 counter on a creature you control" (Lethal
 * Sting). The caster picks one matching permanent they control that can take the counters; paying
 * places them before the spell's targets are checked again, so the chosen creature may be the target
 * too (and may die to state-based actions before the spell resolves).
 *
 * Not blight: the counters land through the cost's own channel
 * ([AdditionalCostPayment.counterPlacementTargets]), so "if this spell's blight cost was paid" stays
 * false.
 */
internal object PutCountersOnPermanentCostKind : SpellCostKind<CostAtom.PutCountersOnPermanent> {
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.PutCountersOnPermanent, costHandler: CostHandler) =
        eligible(state, payerId, cost, costHandler.predicateEvaluator).isNotEmpty()

    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.PutCountersOnPermanent, offer: SpellCostOffer): Boolean {
        val targets = candidates(env, cost)
        offer.counterPlacementCost = cost
        offer.counterPlacementTargets = targets
        return targets.isNotEmpty()
    }

    override fun candidates(env: SpellCostEnumeration, cost: CostAtom.PutCountersOnPermanent) =
        eligible(env.state, env.playerId, cost, env.predicateEvaluator)

    override fun selectionCount(cost: CostAtom.PutCountersOnPermanent) = cost.selectionCount

    override fun selection(announcement: SpellCostAnnouncement, cost: CostAtom.PutCountersOnPermanent) = SpellCostSelection(
        AdditionalCostSelectionKind.PUT_COUNTERS, cost.selectionCount, candidates(announcement.env, cost),
        "Choose ${cost.filter.description} to put ${quantify(cost.count, "${cost.counterType.printed} counter")} on",
    )

    override fun present(env: SpellCostEnumeration, cost: CostAtom.PutCountersOnPermanent, candidates: List<EntityId>) =
        "Put counters" to data(cost, candidates)

    /** The client picker payload — on-battlefield selection of the one permanent to take the counters. */
    fun data(cost: CostAtom.PutCountersOnPermanent, candidates: List<EntityId>) = AdditionalCostData(
        // The client prefixes "Select", so this names the pick: "creature to put a -1/-1 counter on".
        description = "${cost.filter.description} to put " +
            "${quantify(cost.count, "${cost.counterType.printed} counter")} on",
        costType = "PutCounters",
        validCounterPlacementTargets = candidates,
    )

    override fun selectionSupplied(cost: CostAtom.PutCountersOnPermanent, payment: AdditionalCostPayment) =
        payment.counterPlacementTargets.isNotEmpty()

    override fun validate(check: SpellCostCheck, cost: CostAtom.PutCountersOnPermanent): String? {
        val state = check.state
        val projected = state.projectedState
        val chosen = check.payment?.counterPlacementTargets ?: emptyList()
        if (chosen.size != 1) return "You must choose one ${cost.filter.description} you control to ${cost.description}"
        val id = chosen.single()
        val card = state.getEntity(id)?.get<CardComponent>() ?: return "Chosen permanent not found: $id"
        if (id !in state.getBattlefield()) return "${card.name} is not on the battlefield"
        if (projected.getController(id) != check.playerId) return "You can only choose a permanent you control"
        if (!check.predicateEvaluator.matches(state, projected, id, cost.filter, PredicateContext(controllerId = check.playerId))) {
            return "${card.name} doesn't match the required filter: ${cost.filter.description}"
        }
        if (!projected.canReceiveCounters(id, cost.counterType)) return "${card.name} can't have counters put on it"
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.PutCountersOnPermanent): String? {
        val id = ledger.payment.counterPlacementTargets.firstOrNull() ?: return "No permanent chosen for the counters"
        val container = ledger.state.getEntity(id) ?: return null
        // A cost's counters are still a placement (placement replacements apply), but not an
        // effect's — Doubling Season's "if an effect would put" passes them by.
        val amount = ReplacementEffectUtils.applyCounterPlacementModifiers(
            ledger.state, id, cost.counterType, cost.count, placerId = ledger.playerId,
            predicateEvaluator = ledger.zones.predicateEvaluator, byEffect = false
        )
        if (amount <= 0) return null
        ledger.state = ledger.state.updateEntity(id) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(cost.counterType, amount))
        }
        val (marked, firstThisTurn, firstOfTypeThisTurn) =
            DamageUtils.recordCounterPlacement(ledger.state, id, cost.counterType, placerId = ledger.playerId)
        ledger.state = marked
        ledger.events.add(CountersAddedEvent(
            entityId = id,
            counterType = cost.counterType,
            amount = amount,
            entityName = container.get<CardComponent>()?.name ?: "Permanent",
            firstThisTurn = firstThisTurn,
            firstOfTypeThisTurn = firstOfTypeThisTurn,
            placedBy = ledger.playerId
        ))
        return null
    }

    /** Permanents [payerId] controls that match the cost's filter and can take its counters. */
    fun eligible(
        state: GameState,
        payerId: EntityId,
        cost: CostAtom.PutCountersOnPermanent,
        predicateEvaluator: PredicateEvaluator,
    ): List<EntityId> {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = payerId)
        return projected.getBattlefieldControlledBy(payerId).filter {
            projected.canReceiveCounters(it, cost.counterType) &&
                predicateEvaluator.matches(state, projected, it, cost.filter, context)
        }
    }
}

/** Player-counter costs have no selection payload; their amount is announced with the spell. */
internal object PlayerCountersCostKind : SpellCostKind<CostAtom.PayPlayerCounters> {
    // "Equal to its mana value" is per-cast — this generic gate has no spell to price it against —
    // so, like PayLifeEqualToManaValueOfSpell, it is checked at validation instead.
    override fun canPay(state: GameState, payerId: EntityId, cost: CostAtom.PayPlayerCounters, costHandler: CostHandler): Boolean =
        cost.amount == CostAtom.PayPlayerCounters.SOURCE_MANA_VALUE ||
            PlayerCounterPayment.available(state, payerId, cost.counterType) >=
            CostAtomAmounts.evaluate(state, cost.amount)

    override fun enumerate(env: SpellCostEnumeration, cost: CostAtom.PayPlayerCounters, offer: SpellCostOffer): Boolean =
        PlayerCounterPayment.available(env.state, env.playerId, cost.counterType) >=
            CostAtomAmounts.evaluate(env.state, cost.amount, sourceId = env.castCardId)

    override fun canPayFrom(env: SpellCostEnumeration, cost: CostAtom.PayPlayerCounters, candidates: List<EntityId>): Boolean =
        enumerate(env, cost, SpellCostOffer())

    override fun validate(check: SpellCostCheck, cost: CostAtom.PayPlayerCounters): String? {
        val amount = CostAtomAmounts.evaluate(
            check.state, cost.amount, check.action.xValue, check.action.targets, sourceId = check.action.cardId
        )
        return if (amount < 0 || PlayerCounterPayment.available(
                check.state, check.playerId, cost.counterType) < amount) "Not enough ${cost.counterType.printed} counters" else null
    }

    override fun paysUnprompted(cost: CostAtom.PayPlayerCounters): Boolean = true

    override fun announceableX(announcement: SpellCostAnnouncement, cost: CostAtom.PayPlayerCounters): AnnounceableX? =
        PlayerCounterPayment.spellMaxX(announcement.env.state, announcement.env.playerId, announcement.owed)
            ?.takeIf { cost.amount == DynamicAmount.XValue }?.let { AnnounceableX(0..it) }

    override fun pay(ledger: SpellCostLedger, cost: CostAtom.PayPlayerCounters): String? {
        val amount = CostAtomAmounts.evaluate(
            ledger.state, cost.amount, ledger.action.xValue, ledger.action.targets, sourceId = ledger.action.cardId
        )
        val (state, events) = PlayerCounterPayment.pay(
            ledger.state, ledger.action.playerId, cost.counterType, amount
        ) ?: return "Not enough ${cost.counterType.printed} counters"
        ledger.state = state
        ledger.events.addAll(events)
        return null
    }
}
