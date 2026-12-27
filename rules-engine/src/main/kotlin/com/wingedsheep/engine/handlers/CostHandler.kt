package com.wingedsheep.engine.handlers

import com.wingedsheep.engine.mechanics.HandObjectRestrictions
import com.wingedsheep.engine.mechanics.cost.PutOnLibraryCost
import com.wingedsheep.engine.state.components.battlefield.NotedOpponentComponent

import com.wingedsheep.engine.mechanics.stack.SpellCounterer
import com.wingedsheep.engine.handlers.actions.ability.extractTapXPermanentsCost
import com.wingedsheep.engine.handlers.actions.ability.excludingSourceFromTapPool
import com.wingedsheep.engine.handlers.actions.ability.hasTapCost
import com.wingedsheep.engine.handlers.actions.ability.tapXExcludedSource
import com.wingedsheep.engine.handlers.effects.LibraryPlacement
import com.wingedsheep.engine.handlers.effects.ZoneEntryOptions
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.mechanics.cost.SharedCreatureTypeTapCost
import com.wingedsheep.engine.mechanics.cost.SameNameDiscardCost
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.mechanics.cost.CounterRemovalPool
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.mechanics.cost.SharedColorRevealCost
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.engine.mechanics.cost.SacrificeCostAssignment
import com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.*
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.HandObjectRestrictionKind
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TapReason
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Validates and pays costs for spells and abilities.
 */
class CostHandler(
    private val zones: ZoneTransitionService,
    /** Exiles a spell paid as an "exile a spell you control" cost, as "exile target spell" would. */
    private val spellCounterer: SpellCounterer,
) {
    /** The engine's evaluator, for the cost kinds that filter what can pay them. */
    val predicateEvaluator: PredicateEvaluator get() = zones.predicateEvaluator

    /**
     * Pay [amount] life toward a cost outside a cost atom — the Phyrexian pips of an ability's mana
     * cost paid with life (CR 107.4f). Null when the payer has no life total.
     */
    fun payLife(state: GameState, payerId: EntityId, amount: Int): Pair<GameState, List<GameEvent>>? =
        LifePaymentService.pay(zones, state, payerId, amount)

    /**
     * Check if a mana cost can be paid from a player's mana pool.
     */
    fun canPayManaCost(manaPool: ManaPool, cost: ManaCost): Boolean {
        return manaPool.canPay(cost)
    }

    /**
     * Pay a mana cost from a player's mana pool.
     * Returns the new mana pool or null if can't pay.
     */
    fun payManaCost(manaPool: ManaPool, cost: ManaCost, spellContext: SpellPaymentContext? = null): ManaPool? {
        return manaPool.pay(cost, spellContext)
    }

    /**
     * Check if a mana cost can be paid from a player's mana pool, considering ability-payment context.
     */
    fun canPayManaCost(manaPool: ManaPool, cost: ManaCost, spellContext: SpellPaymentContext?): Boolean {
        return manaPool.canPay(cost, spellContext)
    }

    /**
     * Check if an ability cost can be paid.
     */
    fun canPayAbilityCost(
        state: GameState,
        cost: AbilityCost,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
        abilityContext: SpellPaymentContext? = null,
        /**
         * The permanent whose static ability granted [cost]'s ability to [sourceId], when this is a
         * granted ability. Only [AbilityCost.TapGrantingPermanent] needs it — the granter has to be
         * untapped for that cost to be payable. Null (the default) means "granter unknown", which
         * defers the check to payment time, matching the Exile/Sacrifice granter costs.
         */
        granterId: EntityId? = null,
        /**
         * Which activation this pays for — a cost-scoped life prohibition (Karn's Sylex) reads it.
         * Defaults to the restrictive non-mana reading; mana-ability callers pass theirs.
         */
        lifePurpose: LifePaymentPurpose = LifePaymentPurpose.ACTIVATE_ABILITY,
    ): Boolean {
        if (!PlayerCounterPayment.canAffordAbility(state, controllerId, cost)) return false
        return when (cost) {
            is AbilityCost.Free -> true
            // Lowered to a plain mana atom by CastPermissionUtils.lowerReferencedManaCost before it
            // reaches any pricing path, so this branch is only hit by a caller that skipped the
            // lowering — read the attached permanent's cost directly rather than failing open.
            is AbilityCost.AttachedPermanentManaCost -> canPayAtom(
                state,
                (attachedManaCostAtom(state, sourceId)),
                sourceId, controllerId, manaPool, lifePurpose, abilityContext
            )
            // Lowered against the chosen card once the payer picks it; until then its price is
            // unknown, and the choice pause offers only the cards whose cost is affordable.
            is AbilityCost.ExiledCardManaCost -> true
            // Lowered against the source itself, like AttachedPermanentManaCost; un-lowered only
            // when the source has no mana cost, which can't be paid (CR 118.6).
            is AbilityCost.OwnManaCost -> ownManaCostOrNull(state, sourceId)?.let {
                canPayAtom(state, CostAtom.Mana(it), sourceId, controllerId, manaPool, lifePurpose, abilityContext)
            } ?: false
            is AbilityCost.OwnManaValue -> canPayAtom(
                state, CostAtom.Mana(ownManaValueCost(state, sourceId)), sourceId, controllerId, manaPool, lifePurpose, abilityContext
            )
            is AbilityCost.Atom -> {
                val atom = cost.atom
                // "Unattach Toralf's Hammer" in an ability the Hammer grants gates on the *granter's*
                // attachment, which only this layer knows. An unresolved granter defers to payment
                // time, matching TapGrantingPermanent.
                if (atom is CostAtom.Unattach && atom.ofGrantingPermanent) granterId == null || isAttached(state, granterId)
                else canPayAtom(state, atom, sourceId, controllerId, manaPool, lifePurpose, abilityContext)
            }
            is AbilityCost.Tap -> {
                state.canTapForCost(sourceId)
            }
            is AbilityCost.Untap -> {
                state.getEntity(sourceId)!!.has<TappedComponent>()
            }
            is AbilityCost.Exert -> true // CR 701.43b — always payable regardless of tapped/exerted state.
            is AbilityCost.PayXLife -> {
                // X can be 0, so this is always payable as long as the player has a life total.
                // maxAffordableX is capped by life total in calculateMaxAffordableX.
                state.getEntity(controllerId)?.has<LifeTotalComponent>() == true
            }
            is AbilityCost.SacrificeChosenCreatureType -> {
                val chosenType = state.getEntity(sourceId)?.chosenCreatureType()
                    ?: return false
                val filter = GameObjectFilter.Creature.withSubtype(chosenType)
                findSacrificeCostCandidates(state, controllerId, filter, sourceId).isNotEmpty()
            }
            is AbilityCost.DiscardHand -> {
                // You can always discard your hand, even if it's empty
                true
            }
            // X can be 0 (discard nothing), so "discard X cards" is always payable; the hand caps X
            // in calculateMaxAffordableX and in the selection pause. A printed count ("discard a
            // card with mana value X") needs that many matching cards; which of them leave a
            // target is the enumerator's and the selection pause's question.
            is AbilityCost.DiscardX -> {
                val printedCount = cost.count
                printedCount == null || discardXCandidates(state, controllerId, sourceId, cost).size >= printedCount
            }
            // X can be 0 (reveal nothing); the hand caps X in the selection pause.
            is AbilityCost.RevealX -> true
            is AbilityCost.ExileXFromGraveyard -> {
                // X can be 0, so this is always payable as long as graveyard exists
                // maxAffordableX is capped by graveyard size in LegalActionsCalculator
                true
            }
            // Card must be in hand — both the discard and the reveal pay with the card itself.
            is AbilityCost.DiscardSelf, is AbilityCost.RevealSelf -> {
                val handZone = ZoneKey(controllerId, Zone.HAND)
                state.getZone(handZone).contains(sourceId)
            }
            is AbilityCost.DiscardLastDrawnThisTurn -> {
                // Per the Jandor's Ring rulings: "If you do not have the card still in your hand,
                // you can't pay the cost." Track is populated by every CardsDrawnEvent emit site
                // during a turn and cleared at the turn boundary.
                val tracked = state.lastCardDrawnThisTurnByPlayer[controllerId] ?: return false
                state.getZone(ZoneKey(controllerId, Zone.HAND)).contains(tracked)
            }
            is AbilityCost.SacrificeSelf -> {
                sourceId in state.getBattlefield() &&
                    state.projectedState.getController(sourceId) == controllerId &&
                    SacrificeCostLegality.canSacrificeForCost(state, sourceId)
            }
            is AbilityCost.ExileSelf -> {
                // Source must exist (can be on battlefield or in graveyard for graveyard abilities)
                state.getEntity(sourceId) != null
            }
            is AbilityCost.ReturnSelfToHand -> {
                // Source must be on the battlefield to be bounced from it (Maze's End).
                state.getZone(ZoneKey(controllerId, Zone.BATTLEFIELD)).contains(sourceId)
            }
            is AbilityCost.PutSelfIntoLibrary -> {
                // The source pays with itself from whatever zone the ability is activated in
                // (Daniels, Temporal Agent: from the graveyard); it only has to still exist there.
                state.getEntity(sourceId) != null
            }
            is AbilityCost.ExileGrantingPermanent -> {
                // Granter is resolved from the static-grant lookup at activation time.
                // If the ability is enumerable, the granter is on the battlefield; if it has
                // since left, ActivateAbilityHandler's lookup would have failed before payment.
                true
            }
            is AbilityCost.SacrificeGrantingPermanent -> {
                // Same granter-resolution contract as ExileGrantingPermanent above; a known granter
                // still has to be one a cost may sacrifice.
                granterId == null || SacrificeCostLegality.canSacrificeForCost(state, granterId)
            }
            is AbilityCost.TapGrantingPermanent -> {
                // Unlike its exile/sacrifice siblings this one has a real payability gate: a
                // granter that is already tapped can't be tapped again, which is what stops a
                // Fishing Pole from being milked more than once per untap. When the caller
                // couldn't resolve the granter we fall through to payment-time validation.
                if (granterId == null) true
                else {
                    val granter = state.getEntity(granterId)
                    granter != null && granterId in state.getBattlefield() && state.canTapForCost(granterId, granter)
                }
            }
            is AbilityCost.RemoveAllCounters -> {
                // "Remove all" of zero counters removes none, so the only gate is that the permanent
                // is there. The granter-scoped form defers to payment time when the caller couldn't
                // resolve the granter, matching TapGrantingPermanent above.
                val holderId = if (cost.fromGrantingPermanent) granterId else sourceId
                holderId == null || holderId in state.getBattlefield()
            }
            is AbilityCost.TapXPermanents -> {
                // X can be 0, so this is always payable
                // maxAffordableX is capped by untapped permanent count in LegalActionsCalculator
                true
            }
            is AbilityCost.TapAttachedCreature -> {
                val attachedId = state.getEntity(sourceId)?.get<AttachedToComponent>()?.targetId
                    ?: return false
                val attachedEntity = state.getEntity(attachedId) ?: return false
                if (!state.canTapForCost(attachedId, attachedEntity)) return false
                // "Tap enchanted creature" is a written cost on the Aura. The creature
                // is not activating an ability with the tap symbol.
                true
            }
            is AbilityCost.Forage ->
                com.wingedsheep.engine.handlers.costs.ForageCostResolver.canPay(state, controllerId)
            is AbilityCost.Blight -> {
                // Blight requires at least one creature you control that can have -1/-1 counters
                // put on it. A creature that "can't have counters put on it" (Blossombind) is not
                // a legal blight target — CR 614.17b: the cost's event can't happen.
                val projected = state.projectedState
                projected.getBattlefieldControlledBy(controllerId)
                    .any { projected.isCreature(it) && projected.canReceiveCounters(it, CounterType.MINUS_ONE_MINUS_ONE) }
            }
            is AbilityCost.Craft -> {
                // Source on battlefield + enough materials in the unified BF+GY pool (CR 702.167a-b).
                val battlefieldZone = ZoneKey(controllerId, Zone.BATTLEFIELD)
                if (!state.getZone(battlefieldZone).contains(sourceId)) return false
                val candidates = findCraftMaterialCandidates(state, controllerId, cost.filter, sourceId)
                if (candidates.size < cost.minCount) return false
                if (cost.sharedCardType && com.wingedsheep.engine.handlers.costs.CraftSlotMatching
                        .sharedTypes(state, candidates, cost.minCount).isEmpty()) return false
                // Heterogeneous per-slot craft (Throne of the Grim Captain): the count is necessary
                // but not sufficient — the candidates must admit a matching that saturates every
                // slot (four Vampires can't cover Dinosaur/Merfolk/Pirate/Vampire). CR 702.167.
                if (cost.slots.isNotEmpty() &&
                    !com.wingedsheep.engine.handlers.costs.CraftSlotMatching.canSatisfyAllSlots(
                        cost.slots, candidates
                    ) { materialId, slotFilter -> craftMaterialMatchesSlot(state, controllerId, materialId, slotFilter) }
                ) return false
                true
            }
            is AbilityCost.Composite -> {
                // "{T}, Tap an untapped Ally you control" (cohort): paying {T} taps the source, so it
                // can't also be one of the permanents the tap atom taps — read it as excludeSelf.
                val parts = if (cost.hasTapCost()) cost.costs.map { it.excludingSourceFromTapPool() } else cost.costs
                parts.all { canPayAbilityCost(state, it, sourceId, controllerId, manaPool, abilityContext, granterId, lifePurpose) } &&
                    canPaySacrificeAtomsJointly(state, cost, sourceId, controllerId)
            }
            AbilityCost.LoyaltyX -> true // X = 0 is always payable; the chosen X is checked at payment.
            is AbilityCost.Loyalty -> {
                // Check if we have enough loyalty to pay the cost
                // Positive changes (like +1) can always be paid
                // Negative changes (like -2) require at least that many counters
                if (cost.change >= 0) {
                    true
                } else {
                    val counters = state.getEntity(sourceId)?.get<CountersComponent>()
                    val currentLoyalty = counters?.getCount(CounterType.LOYALTY) ?: 0
                    currentLoyalty >= -cost.change
                }
            }
        }
    }

    /**
     * Pay an ability cost.
     */
    fun payAbilityCost(
        state: GameState,
        cost: AbilityCost,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
        choices: CostPaymentChoices = CostPaymentChoices(),
        abilityContext: SpellPaymentContext? = null,
    ): CostPaymentResult {
        return when (cost) {
            is AbilityCost.Free -> {
                CostPaymentResult.success(state, manaPool)
            }
            is AbilityCost.AttachedPermanentManaCost -> payAtom(
                state, attachedManaCostAtom(state, sourceId), sourceId, controllerId, manaPool, choices, abilityContext
            )
            is AbilityCost.ExiledCardManaCost ->
                CostPaymentResult.failure("Choose the card to exile before paying its mana cost")
            is AbilityCost.OwnManaCost -> ownManaCostOrNull(state, sourceId)?.let {
                payAtom(state, CostAtom.Mana(it), sourceId, controllerId, manaPool, choices, abilityContext)
            } ?: CostPaymentResult.failure("It has no mana cost to pay")
            is AbilityCost.OwnManaValue ->
                payAtom(state, CostAtom.Mana(ownManaValueCost(state, sourceId)), sourceId, controllerId, manaPool, choices, abilityContext)
            is AbilityCost.Atom -> payAtom(state, cost.atom, sourceId, controllerId, manaPool, choices, abilityContext)
            is AbilityCost.Tap -> {
                // Route through the tap atom so the "{T}:" cost emits its TappedEvent — every
                // payAbilityCost caller gets the event for free (ActivateAbilityHandler used to
                // re-derive it by hand, silently dropping it on any other payment path).
                if (!state.canTapForCost(sourceId)) {
                    return CostPaymentResult.failure(state.tapCostError(sourceId, "Permanent is already tapped"))
                }
                val (newState, event) = tap(state, sourceId)
                CostPaymentResult.success(newState, manaPool, event)
            }
            is AbilityCost.Untap -> {
                // Route through the untap atom so a "{Q}:" cost emits UntappedEvent and a stun
                // counter correctly replaces the untap (CR 122.1d) instead of being ignored.
                val (newState, events) = untapOrConsumeStun(state, sourceId)
                CostPaymentResult.success(newState, manaPool, events)
            }
            is AbilityCost.Exert -> {
                // CR 701.43b: exerting an already-exerted permanent is legal and doesn't stack — the
                // untap marker is idempotent — but the player still exerted it, so the event fires
                // every time and "whenever you exert a creature" triggers again.
                val cardName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Permanent"
                val newState = state.updateEntity(sourceId) { it.with(ExertedComponent).with(ExertedThisTurnComponent) }
                CostPaymentResult.success(newState, manaPool, listOf(ExertedEvent(sourceId, cardName, exertedBy = controllerId)))
            }
            is AbilityCost.PayXLife -> {
                val amount = choices.xValue
                if (amount == 0) {
                    CostPaymentResult.success(state, manaPool)
                } else {
                    val (newState, events) = LifePaymentService.pay(zones, state, controllerId, amount)
                        ?: return CostPaymentResult.failure("Player has no life total")
                    CostPaymentResult.success(newState, manaPool, events = events)
                }
            }
            is AbilityCost.SacrificeChosenCreatureType -> {
                val chosenType = state.getEntity(sourceId)?.chosenCreatureType()
                    ?: return CostPaymentResult.failure("No creature type chosen")
                val sacrificeFilter = GameObjectFilter.Creature.withSubtype(chosenType)
                paySacrificeList(
                    state, choices.sacrificeChoices, sacrificeFilter,
                    requiredCount = 1, excludeSelf = false, sourceId, controllerId, manaPool
                )
            }
            is AbilityCost.DiscardHand -> {
                val cardsInHand = state.getZone(ZoneKey(controllerId, Zone.HAND))
                if (cardsInHand.isEmpty()) {
                    return CostPaymentResult.success(state, manaPool)
                }
                val result = zones.discardCards(state, controllerId, cardsInHand)
                CostPaymentResult.success(result.state, manaPool, result.events)
            }
            is AbilityCost.ExileXFromGraveyard -> {
                val xCount = choices.xValue
                if (xCount == 0) {
                    CostPaymentResult.success(state, manaPool)
                } else {
                    val paid = exileCardsFromZone(
                        state,
                        controllerId,
                        sourceId,
                        CostAtom.ExileFrom(Zone.GRAVEYARD, cost.filter, xCount),
                        choices.exileChoices,
                        manaPool,
                        xCount,
                    )
                    // "Exiled with it" (CR 607.2a): tether the paid cards to the source's
                    // linked-exile pile so the permanent's other abilities can name them.
                    val paidState = paid.newState
                    if (!cost.linkToSource || !paid.success || paidState == null) paid
                    else paid.copy(newState = paid.events
                        .filterIsInstance<com.wingedsheep.engine.core.ZoneChangeEvent>()
                        .filter { it.toZone == Zone.EXILE }
                        .fold(paidState) { acc, event ->
                            com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                                .linkExiledToSource(acc, event.entityId, sourceId)
                        })
                }
            }
            is AbilityCost.DiscardX -> {
                val printedCount = cost.count
                if (printedCount != null) {
                    // "Discard a card with mana value X": exactly one matching hand card, measuring
                    // exactly the activation's X (announced by this very pick, or fixed by `{X}`
                    // mana). A GameAction is client-supplied, so both are re-checked here; the
                    // selection pause always supplies the pick.
                    val x = choices.xValue
                    val candidates = discardXCandidates(state, controllerId, sourceId, cost)
                    val toDiscard = choices.discardChoices
                    if (toDiscard.size != printedCount || toDiscard.distinct().size != printedCount ||
                        toDiscard.any { it !in candidates } ||
                        com.wingedsheep.engine.mechanics.cost.CostDefinedX.discardX(state, cost, toDiscard) != x
                    ) {
                        return CostPaymentResult.failure("Must discard ${cost.description.removePrefix("Discard ")} (X = $x)")
                    }
                    val result = zones.discardCards(state, controllerId, toDiscard)
                    return CostPaymentResult.success(result.state, manaPool, result.events)
                }
                // A GameAction is client-supplied: the discards must be exactly X distinct matching
                // cards from the payer's hand. With none chosen and no real choice (X equals the
                // candidates) the engine-direct path takes them all.
                val xCount = choices.xValue
                if (xCount == 0) return CostPaymentResult.success(state, manaPool)
                val candidates = discardXCandidates(state, controllerId, sourceId, cost)
                val toDiscard = choices.discardChoices.ifEmpty {
                    if (candidates.size == xCount) candidates else emptyList()
                }
                if (toDiscard.size != xCount || toDiscard.distinct().size != xCount ||
                    toDiscard.any { it !in candidates }
                ) {
                    return CostPaymentResult.failure("Must choose $xCount matching card(s) in hand to discard")
                }
                val result = zones.discardCards(state, controllerId, toDiscard)
                CostPaymentResult.success(result.state, manaPool, result.events)
            }
            is AbilityCost.DiscardSelf -> {
                // Discard the source card from its owner's hand.
                val sourceContainer = state.getEntity(sourceId)
                    ?: return CostPaymentResult.failure("Source card not found")
                val ownerId = sourceContainer.get<OwnerComponent>()?.playerId
                    ?: sourceContainer.get<ControllerComponent>()?.playerId
                    ?: return CostPaymentResult.failure("Source card has no owner")

                if (!state.getZone(ZoneKey(ownerId, Zone.HAND)).contains(sourceId)) {
                    return CostPaymentResult.failure("Source card is not in its owner's hand")
                }

                val result = zones.discardCard(state, ownerId, sourceId)
                CostPaymentResult.success(result.state, manaPool, result.events)
            }
            is AbilityCost.RevealSelf -> {
                // The card stays in hand; revealing is informational, so the only state change is
                // the event that shows it to every player.
                val sourceContainer = state.getEntity(sourceId)
                    ?: return CostPaymentResult.failure("Source card not found")
                val ownerId = sourceContainer.get<OwnerComponent>()?.playerId
                    ?: sourceContainer.get<ControllerComponent>()?.playerId
                    ?: return CostPaymentResult.failure("Source card has no owner")
                if (!state.getZone(ZoneKey(ownerId, Zone.HAND)).contains(sourceId)) {
                    return CostPaymentResult.failure("Source card is not in its owner's hand")
                }
                // "… and plays with it revealed until …" (forecast): the reveal is pinned to the card.
                cost.until?.let { until ->
                    val (revealed, events) = HandObjectRestrictions.apply(
                        state, sourceId, HandObjectRestrictionKind.REVEALED, until, controllerId
                    ) ?: return CostPaymentResult.failure("A card can't be revealed ${until.description}")
                    return CostPaymentResult.success(revealed, manaPool, events)
                }
                val card = sourceContainer.get<CardComponent>()
                val name = card?.name ?: "Unknown"
                // The client reads `source` as a card name (it draws that card beside the reveal),
                // and the card revealing itself is the source.
                CostPaymentResult.success(
                    state, manaPool,
                    listOf(CardsRevealedEvent(ownerId, listOf(sourceId), listOf(name), listOf(card?.imageUri), source = name))
                )
            }
            is AbilityCost.RevealX -> {
                if (choices.xValue == 0) {
                    // An empty selection reveals nothing, so there is nothing to announce.
                    return if (choices.revealChoices.isEmpty()) CostPaymentResult.success(state, manaPool)
                    else CostPaymentResult.failure("X must equal the number of cards revealed")
                }
                payAtom(
                    state, CostAtom.RevealFromHand(cost.filter, choices.xValue), sourceId, controllerId,
                    manaPool, choices, abilityContext
                )
            }
            is AbilityCost.DiscardLastDrawnThisTurn -> {
                // The engine picks the card from the per-player tracker — no player choice. canPay
                // already verifies the tracked entity is still in the controller's hand; recheck
                // here defensively in case payment is re-entered after state change.
                val tracked = state.lastCardDrawnThisTurnByPlayer[controllerId]
                    ?: return CostPaymentResult.failure("You haven't drawn a card this turn")
                if (!state.getZone(ZoneKey(controllerId, Zone.HAND)).contains(tracked)) {
                    return CostPaymentResult.failure("The card you drew last this turn is no longer in your hand")
                }
                val result = zones.discardCard(state, controllerId, tracked)
                CostPaymentResult.success(result.state, manaPool, result.events)
            }
            is AbilityCost.SacrificeSelf -> {
                // Sacrifice the source permanent
                val sourceContainer = state.getEntity(sourceId)
                    ?: return CostPaymentResult.failure("Source permanent not found")
                val sourceController = state.projectedState.getController(sourceId)
                    ?: return CostPaymentResult.failure("Source permanent has no controller")
                if (!SacrificeCostLegality.canSacrificeForCost(state, sourceId)) {
                    return CostPaymentResult.failure("It can't be sacrificed to pay this cost")
                }
                val sourceName = sourceContainer.get<CardComponent>()?.name ?: "Unknown"

                // Capture AttachedToComponent before zone transition — needed by effects like
                // GrantToEnchantedCreatureTypeGroupEffect (Crown cycle) that read the enchanted
                // creature from the source at resolution time.
                val attachedTo = sourceContainer.get<AttachedToComponent>()

                // Track Food sacrifice before zone transition
                val preState = ZoneTransitionService.trackPermanentSacrifice(state, listOf(sourceId), sourceController)

                // Delegate zone movement to ZoneTransitionService for full cleanup
                val transitionResult = zones.moveToZone(
                    preState, sourceId, Zone.GRAVEYARD
                )

                // Restore AttachedToComponent on the entity in graveyard for effects that need it
                var newState = transitionResult.state
                if (attachedTo != null) {
                    newState = newState.updateEntity(sourceId) { c -> c.with(attachedTo) }
                }

                val events = mutableListOf<GameEvent>()
                events.add(PermanentsSacrificedEvent(sourceController, listOf(sourceId)))
                events.addAll(transitionResult.events)

                CostPaymentResult.success(newState, manaPool, events)
            }
            is AbilityCost.ExileSelf -> {
                // Exile the source permanent
                state.getEntity(sourceId)
                    ?: return CostPaymentResult.failure("Source permanent not found")

                // Delegate zone movement to ZoneTransitionService for full cleanup
                val transitionResult = zones.moveToZone(
                    state, sourceId, Zone.EXILE
                )

                CostPaymentResult.success(transitionResult.state, manaPool, transitionResult.events)
            }
            is AbilityCost.ReturnSelfToHand -> {
                // Return the source permanent to its owner's hand (Maze's End). Paid as part of
                // the activation cost, so it happens before the ability is on the stack — the
                // ability still resolves even though its source has left the battlefield.
                state.getEntity(sourceId)
                    ?: return CostPaymentResult.failure("Source permanent not found")

                val transitionResult = zones.moveToZone(
                    state, sourceId, Zone.HAND
                )

                CostPaymentResult.success(transitionResult.state, manaPool, transitionResult.events)
            }
            is AbilityCost.PutSelfIntoLibrary -> {
                // Put the source into its owner's library at the printed position (Daniels,
                // Temporal Agent: "on the bottom"). Paid before the ability is on the stack.
                state.getEntity(sourceId)
                    ?: return CostPaymentResult.failure("Source card not found")

                val placement = if (cost.placement == ZonePlacement.Top) LibraryPlacement.Top else LibraryPlacement.Bottom
                val transitionResult = zones.moveToZone(
                    state, sourceId, Zone.LIBRARY, ZoneEntryOptions(libraryPlacement = placement)
                )

                CostPaymentResult.success(transitionResult.state, manaPool, transitionResult.events)
            }
            is AbilityCost.ExileGrantingPermanent -> {
                val granterId = choices.granterId
                    ?: return CostPaymentResult.failure("Granting permanent not provided for cost")
                state.getEntity(granterId)
                    ?: return CostPaymentResult.failure("Granting permanent not found")

                val transitionResult = zones.moveToZone(
                    state, granterId, Zone.EXILE
                )

                CostPaymentResult.success(transitionResult.state, manaPool, transitionResult.events)
            }
            is AbilityCost.TapGrantingPermanent -> {
                val granterId = choices.granterId
                    ?: return CostPaymentResult.failure("Granting permanent not provided for cost")
                val granter = state.getEntity(granterId)
                    ?: return CostPaymentResult.failure("Granting permanent not found")
                if (granterId !in state.getBattlefield()) {
                    return CostPaymentResult.failure("Granting permanent is not on the battlefield")
                }
                if (!state.canTapForCost(granterId, granter)) {
                    return CostPaymentResult.failure(state.tapCostError(granterId, "Granting permanent is already tapped"))
                }
                // Through the shared tap helper so the TappedEvent fires — a "whenever this becomes
                // tapped" trigger must see an Equipment tapped to pay a granted ability's cost.
                val (newState, event) = tap(state, granterId)
                CostPaymentResult.success(newState, manaPool, event)
            }
            is AbilityCost.RemoveAllCounters -> {
                val holderId = if (cost.fromGrantingPermanent) {
                    choices.granterId
                        ?: return CostPaymentResult.failure("Granting permanent not provided for cost")
                } else sourceId
                val holder = state.getEntity(holderId)
                    ?: return CostPaymentResult.failure("Permanent not found")
                if (holderId !in state.getBattlefield()) {
                    return CostPaymentResult.failure("Permanent is not on the battlefield")
                }
                val counters = holder.get<CountersComponent>() ?: CountersComponent()
                val removed = counters.getCount(cost.counterType)
                // Removing all of none is a paid cost that changes nothing and emits nothing — the
                // resolving ability then reads zero removed this way.
                if (removed <= 0) return CostPaymentResult.success(state, manaPool)
                val newState = state.updateEntity(holderId) { c ->
                    c.with(counters.withRemoved(cost.counterType, removed))
                }
                val name = holder.get<CardComponent>()?.name ?: "Permanent"
                CostPaymentResult.success(
                    newState, manaPool,
                    listOf(CountersRemovedEvent(holderId, cost.counterType, removed, name, remainingCount = 0, removedBy = controllerId)),
                )
            }
            is AbilityCost.SacrificeGrantingPermanent -> {
                val granterId = choices.granterId
                    ?: return CostPaymentResult.failure("Granting permanent not provided for cost")
                val granter = state.getEntity(granterId)
                    ?: return CostPaymentResult.failure("Granting permanent not found")
                val granterController = granter.get<ControllerComponent>()?.playerId
                    ?: return CostPaymentResult.failure("Granting permanent has no controller")
                if (!SacrificeCostLegality.canSacrificeForCost(state, granterId)) {
                    return CostPaymentResult.failure("The granting permanent can't be sacrificed to pay this cost")
                }

                // Capture AttachedToComponent before the zone transition so a granted effect that
                // reads the sacrificed granter's attachment at resolution time still sees it —
                // mirrors the SacrificeSelf branch.
                val attachedTo = granter.get<AttachedToComponent>()

                // Track Food/dies-with-counter sacrifice bookkeeping before the zone transition,
                // then move to the graveyard — mirrors the SacrificeSelf branch, but on the granter.
                val preState = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
                    .trackPermanentSacrifice(state, listOf(granterId), granterController)
                val transitionResult = zones.moveToZone(
                    preState, granterId, Zone.GRAVEYARD
                )

                var newState = transitionResult.state
                if (attachedTo != null) {
                    newState = newState.updateEntity(granterId) { c -> c.with(attachedTo) }
                }

                val events = mutableListOf<GameEvent>()
                events.add(PermanentsSacrificedEvent(granterController, listOf(granterId)))
                events.addAll(transitionResult.events)

                CostPaymentResult.success(newState, manaPool, events)
            }
            is AbilityCost.TapAttachedCreature -> {
                val attachedId = state.getEntity(sourceId)?.get<AttachedToComponent>()?.targetId
                    ?: return CostPaymentResult.failure("Source is not attached to a creature")
                if (!state.canTapForCost(attachedId)) {
                    return CostPaymentResult.failure(state.tapCostError(attachedId, "Permanent is already tapped"))
                }
                val (newState, event) = tap(state, attachedId)
                CostPaymentResult.success(newState, manaPool, event)
            }
            is AbilityCost.TapXPermanents -> {
                val xCount = choices.xValue
                if (xCount == 0) {
                    CostPaymentResult.success(state, manaPool)
                } else {
                    val toTap = choices.tapChoices
                    if (toTap.size < xCount) {
                        return CostPaymentResult.failure("Not enough permanents chosen to tap (need $xCount, got ${toTap.size})")
                    }
                    // The chosen ids arrive on the client-supplied action: re-check them against the
                    // same pool the listing and the X pause offer, so X can't be "paid" by
                    // re-tapping a tapped permanent (the {T} source among them) or an ineligible one.
                    val chosen = toTap.take(xCount)
                    if (chosen.toSet().size != chosen.size) {
                        return CostPaymentResult.failure("Cannot tap the same permanent twice for one cost")
                    }
                    val pool = findUntappedMatchingPermanentsUnified(state, controllerId, cost.filter, sourceId).toSet()
                    if (chosen.any { it !in pool }) {
                        return CostPaymentResult.failure("Can only tap untapped matching permanents you control for this cost")
                    }

                    var newState = state
                    val events = mutableListOf<GameEvent>()
                    for (permanentId in toTap.take(xCount)) {
                        val (tappedState, event) = tap(newState, permanentId)
                        newState = tappedState
                        events.addAll(event)
                    }

                    CostPaymentResult.success(newState, manaPool, events)
                }
            }
            is AbilityCost.Forage -> {
                // Unified forage payment — honors the player's mode + card/Food choice, falling
                // back to a legal auto-payment only when no valid choice was supplied. See
                // [com.wingedsheep.engine.handlers.costs.ForageCostResolver].
                when (val result = com.wingedsheep.engine.handlers.costs.ForageCostResolver.pay(
                    zones,
                    state, controllerId,
                    exileChoices = choices.exileChoices,
                    sacrificeChoices = choices.sacrificeChoices,
                )) {
                    is com.wingedsheep.engine.handlers.costs.ForageCostResolver.Result.Success ->
                        CostPaymentResult.success(result.state, manaPool, result.events)
                    is com.wingedsheep.engine.handlers.costs.ForageCostResolver.Result.Failure ->
                        CostPaymentResult.failure(result.reason)
                }
            }
            is AbilityCost.Blight -> {
                val targetId = choices.blightChoices.firstOrNull()
                    ?: return CostPaymentResult.failure("No blight target chosen")
                val targetContainer = state.getEntity(targetId)
                    ?: return CostPaymentResult.failure("Blight target not found")
                val projected = state.projectedState
                if (projected.getController(targetId) != controllerId || !projected.isCreature(targetId)) {
                    return CostPaymentResult.failure("Blight target must be a creature you control")
                }
                if (!projected.canReceiveCounters(targetId, CounterType.MINUS_ONE_MINUS_ONE)) {
                    return CostPaymentResult.failure("Blight target can't have counters put on it")
                }
                // A cost isn't an effect: placement replacements apply, Doubling Season's doesn't.
                val blightCounters = ReplacementEffectUtils.applyCounterPlacementModifiers(
                    state, targetId, CounterType.MINUS_ONE_MINUS_ONE, cost.amount, placerId = controllerId,
                    predicateEvaluator = predicateEvaluator, byEffect = false
                )
                if (blightCounters <= 0) return CostPaymentResult.success(state, manaPool)
                val counters = targetContainer.get<CountersComponent>() ?: CountersComponent()
                val firstThisTurn = DamageUtils
                    .isFirstCounterThisTurn(state, targetId)
                val firstOfTypeThisTurn = DamageUtils
                    .isFirstCounterOfTypeThisTurn(state, targetId, CounterType.MINUS_ONE_MINUS_ONE)
                val withCounters = state.updateEntity(targetId) { c ->
                    c.with(counters.withAdded(CounterType.MINUS_ONE_MINUS_ONE, blightCounters))
                }
                val newState = DamageUtils
                    .markCounterPlacedOnCreature(
                        withCounters, controllerId, targetId, CounterType.MINUS_ONE_MINUS_ONE
                    )
                val targetName = targetContainer.get<CardComponent>()?.name ?: "Creature"
                val events = listOf<GameEvent>(
                    CountersAddedEvent(
                        entityId = targetId,
                        counterType = CounterType.MINUS_ONE_MINUS_ONE,
                        amount = blightCounters,
                        entityName = targetName,
                        firstThisTurn = firstThisTurn,
        firstOfTypeThisTurn = firstOfTypeThisTurn,
                        placedBy = controllerId
                    )
                )
                CostPaymentResult.success(newState, manaPool, events)
            }
            is AbilityCost.Craft -> payCraftCost(state, cost, sourceId, controllerId, manaPool, choices)
            is AbilityCost.Composite -> {
                // "{T}, Tap X untapped …": the source pays {T}, so it is never one of the X —
                // whichever order the sub-costs are paid in.
                val tapXExcluded = cost.extractTapXPermanentsCost()?.let { cost.tapXExcludedSource(sourceId) }
                if (tapXExcluded != null && tapXExcluded in choices.tapChoices.take(choices.xValue)) {
                    return CostPaymentResult.failure("The permanent paying {T} can't also be tapped for X")
                }
                var currentState = state
                var currentPool = manaPool
                val allEvents = mutableListOf<GameEvent>()
                // Several sacrifice atoms ("Sacrifice a Swamp and a Forest") each pay from their own
                // ordered segment of the one chosen list ([SacrificeCostAssignment]); a single atom
                // keeps the whole list, exactly as before.
                val sacrificeAtoms = SacrificeCostAssignment.atoms(cost)
                val jointSacrifice = sacrificeAtoms.size >= 2
                if (jointSacrifice) {
                    val chosen = choices.sacrificeChoices
                    val total = sacrificeAtoms.sumOf { it.count }
                    if (chosen.isNotEmpty() && chosen.size != total) {
                        return CostPaymentResult.failure("Choose $total permanents to sacrifice (got ${chosen.size})")
                    }
                    if (chosen.toSet().size != chosen.size) {
                        return CostPaymentResult.failure("A permanent can pay only one sacrifice cost")
                    }
                }
                val sacrificeSegments = if (jointSacrifice) {
                    SacrificeCostAssignment.segments(sacrificeAtoms, choices.sacrificeChoices)
                } else emptyList()
                var sacrificeAtomIndex = 0
                for (subCost in cost.costs) {
                    val isSacrificeAtom = (subCost as? AbilityCost.Atom)?.atom is CostAtom.Sacrifice
                    val subChoices = if (jointSacrifice && isSacrificeAtom) {
                        choices.copy(sacrificeChoices = sacrificeSegments[sacrificeAtomIndex++])
                    } else choices
                    val result = payAbilityCost(currentState, subCost, sourceId, controllerId, currentPool, subChoices, abilityContext)
                    if (!result.success) return result
                    currentState = result.newState!!
                    currentPool = result.newManaPool!!
                    allEvents.addAll(result.events)
                }
                CostPaymentResult.success(currentState, currentPool, allEvents)
            }
            AbilityCost.LoyaltyX -> {
                val loyalty = state.getEntity(sourceId)?.get<CountersComponent>()
                    ?.getCount(CounterType.LOYALTY) ?: 0
                if (choices.xValue < 0 || choices.xValue > loyalty) {
                    CostPaymentResult.failure("Not enough loyalty to pay X")
                } else {
                    payAbilityCost(state, AbilityCost.Loyalty(-choices.xValue), sourceId,
                        controllerId, manaPool, choices, abilityContext)
                }
            }
            is AbilityCost.Loyalty -> {
                // Adjust loyalty counters based on the cost change. A [+N] cost *puts* N loyalty
                // counters on the planeswalker (CR 606.4) — a placement, so the placement
                // replacements apply (Innkeeper's Talent, Vorinclex); it's a cost, not an effect,
                // so Doubling Season's "if an effect would put" doesn't.
                val added = if (cost.change > 0) ReplacementEffectUtils.applyCounterPlacementModifiers(
                    state, sourceId, CounterType.LOYALTY, cost.change, placerId = controllerId,
                    predicateEvaluator = predicateEvaluator, byEffect = false
                ) else 0
                val newState = state.updateEntity(sourceId) { container ->
                    val counters = container.get<CountersComponent>() ?: CountersComponent()
                    val newCounters = if (cost.change >= 0) {
                        counters.withAdded(CounterType.LOYALTY, added)
                    } else {
                        counters.withRemoved(CounterType.LOYALTY, -cost.change)
                    }
                    container.with(newCounters)
                }
                CostPaymentResult.success(newState, manaPool)
            }
        }
    }

    // =============================================================================================
    // Shared CostAtom payment — the one place activated-ability costs and (eventually) other cost
    // contexts dispatch the payable things that mean the same everywhere (§3.2 "one cost language").
    // =============================================================================================

    /** Affordability check for a single [CostAtom] paid as an activated-ability cost. */
    private fun canPayAtom(
        state: GameState,
        atom: CostAtom,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
        lifePurpose: LifePaymentPurpose,
        abilityContext: SpellPaymentContext?,
    ): Boolean = when (atom) {
        is CostAtom.Mana -> canPayManaCost(manaPool, atom.cost, abilityContext)
        // Always payable — an empty hand discards nothing, and a cost of nothing is a cost you can
        // pay (CR 118.3). Same answer the AbilityCost.DiscardHand branch gives above.
        is CostAtom.DiscardHand -> true
        // Always payable for the same reason — controlling none of them sacrifices nothing — unless
        // one of them is a permanent no cost may sacrifice.
        is CostAtom.SacrificeAll ->
            sacrificeAllCandidates(state, atom, controllerId, sourceId).all { SacrificeCostLegality.canSacrificeForCost(state, it) }
        is CostAtom.PayLife -> {
            // CR 810.9a — affordability uses the team's shared total in Two-Headed Giant.
            // CR 119.4 — a player may pay life only if their life total is >= the payment.
            // Paying down to exactly 0 is legal; the state-based action checker handles the loss.
            // CR 119.8 — a player who can't lose life can't pay it at all; nor can one a cost-scoped
            // prohibition forbids (Karn's Sylex).
            CostAtomAmounts.canPayLife(state, controllerId, CostAtomAmounts.life(state, atom, controllerId, predicateEvaluator, sourceId), lifePurpose)
        }
        is CostAtom.Sacrifice -> {
            val candidates = findSacrificeCostCandidates(state, controllerId, atom.filter, sourceId)
            val eligible = if (atom.excludeSelf) candidates.filter { it != sourceId } else candidates
            if (atom.distinctNames) {
                // "Sacrifice N ... with different names" — need at least N distinctly-named candidates.
                eligible.mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name }.toSet().size >= atom.count
            } else {
                eligible.size >= atom.count
            }
        }
        is CostAtom.VariablePermanents -> {
            val candidates = findMatchingPermanentsUnified(state, controllerId, atom.filter, sourceId)
                .let { if (atom.action == PermanentCostAction.SACRIFICE) SacrificeCostLegality.sacrificeableForCost(state, it) else it }
            val eligible = if (atom.excludeSelf) candidates.filter { it != sourceId } else candidates
            eligible.size >= atom.minCount &&
                (atom.minMeasure <= 0 || VariablePermanentsCost.canPay(state, controllerId, atom, sourceId, predicateEvaluator))
        }
        is CostAtom.Discard -> {
            val handZone = ZoneKey(controllerId, Zone.HAND)
            SameNameDiscardCost.eligible(
                state, atom, findMatchingCardsUnified(state, state.getZone(handZone), atom.filter, controllerId, sourceId)
            ).size >= atom.count
        }
        is CostAtom.ExileFrom -> {
            // "from a single graveyard" (Night Soil): affordability is per-zone, not pooled —
            // one matching card in each of two graveyards pays nothing.
            val byOwner = exileCandidatesByOwner(state, atom, controllerId, sourceId).values
            when {
                // "… with different names": count names, not objects.
                atom.distinctNames ->
                    CostPaymentService.distinctNameCount(state, byOwner.flatten()) >= atom.count
                atom.singleZone -> byOwner.any { it.size >= atom.count }
                else -> byOwner.sumOf { it.size } >= atom.count
            }
        }
        // CR 701.59b — a player unable to exile cards totalling N can't choose to collect evidence,
        // so the ability isn't activatable at all. The gate is the graveyard's summed mana value,
        // never its card count.
        is CostAtom.CollectEvidence ->
            com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver
                .canCollect(
                    state, controllerId,
                    com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                        .evaluate(state, atom.amount),
                    predicateEvaluator = predicateEvaluator
                )
        // Same fail-closed gate collect evidence gets, over the filtered pool and the atom's own
        // measure: the ability isn't activatable unless the matching graveyard cards can reach the
        // floor. Card count is never the question — the summed measure is.
        is CostAtom.ExileFromGraveyardForTotal ->
            com.wingedsheep.engine.handlers.costs.GraveyardTotalExileResolver
                .canPay(state, controllerId, atom.measure, atom.minTotal, atom.filter, excludeCardId = sourceId.takeIf { atom.excludeSelf }, predicateEvaluator = predicateEvaluator)
        // CR 701.17b — a player can't pay a cost that includes milling more cards than their
        // library holds. Checked against the printed count; a mill ModifyKeywordActionAmount replacement only
        // enlarges the mill once the cost is actually being paid.
        is CostAtom.Mill -> state.getZone(ZoneKey(controllerId, Zone.LIBRARY)).size >= atom.count
        // CR 118.3 — Arc-Slogger with nine cards left can't activate at all; there is no
        // "exile as many as possible" for a cost.
        is CostAtom.ExileTopOfLibrary ->
            state.getZone(ZoneKey(controllerId, Zone.LIBRARY)).size >= atom.count
        is CostAtom.TapPermanents -> {
            val candidates = findTapCostCandidates(state, controllerId, atom, sourceId)
                .let { targets -> if (atom.excludeSelf) targets.filter { it != sourceId } else targets }
                .let { SharedCreatureTypeTapCost.eligible(state, atom, it) }
            candidates.size >= atom.count
        }
        is CostAtom.ReturnToHand ->
            // "Return X …" is announced with a spell; no other cost has an X to read it from.
            atom.exactly == null && findBounceCandidatesUnified(state, controllerId, atom, sourceId).size >= atom.count
        is CostAtom.RevealFromHand -> {
            val handZone = ZoneKey(controllerId, Zone.HAND)
            SharedColorRevealCost.eligible(
                state, atom, findMatchingCardsUnified(state, state.getZone(handZone), atom.filter, controllerId, sourceId)
            ).size >= atom.count
        }
        is CostAtom.PutOnLibrary ->
            PutOnLibraryCost.candidates(state, controllerId, sourceId, atom, predicateEvaluator).size >= atom.count
        // You can only reveal a choice you made. A player who gained control of the permanent
        // never saw it, so the cost is unpayable for them and the ability is never offered
        // (A Killer Among Us's ruling); so is a permanent with nothing secretly noted on it.
        is CostAtom.RevealChosenOpponent ->
            state.getEntity(sourceId)?.get<NotedOpponentComponent>()?.canReveal(controllerId) == true
        is CostAtom.RevealNotedCreatureType ->
            state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.NotedCreatureTypesComponent>()
                ?.let { it.secretTo == controllerId && it.types.isNotEmpty() } == true
        // "You can't pay the cost of unattaching Sunforger unless Sunforger is attached to a
        // creature" — its own 2020-08-07 ruling, and the reason this is a real affordability gate
        // rather than a free rider.
        // The granter-scoped form is gated in canPayAbilityCost, the only layer that knows the granter.
        is CostAtom.Unattach -> atom.ofGrantingPermanent || isAttached(state, sourceId)
        // Adding counters takes nothing away, which is what keeps Mazemind Tome activatable on the
        // very activation that exiles it. The one way it can't be paid is a permanent that can't
        // have counters put on it at all (Solemnity): the event can't happen, so the cost can't be
        // chosen (CR 614.17b; Devoted Druid's 2018-12-07 ruling). A replacement that only shrinks
        // the placement — Vizier of Remedies cutting it to zero — leaves the cost payable.
        is CostAtom.PutCountersOnSelf -> state.projectedState.canReceiveCounters(sourceId, atom.counterType)
        // Selected-permanent counter placement is a PayCost only (Tourach's Chant); no printed
        // activated ability pays it, so it is reported unpayable on this rail.
        is CostAtom.PutCountersOnPermanent -> false
        is CostAtom.PayPlayerCounters ->
            PlayerCounterPayment.available(state, controllerId, atom.counterType) >=
                CostAtomAmounts.evaluate(state, atom.amount)
        is CostAtom.RemoveCounters -> {
            if (atom.self) {
                val needed = getAtomCount(atom.count)
                if (needed <= 0) return true
                CounterRemovalPool.countersOn(state, sourceId, atom.counterType) >= needed
            } else {
                val needed = getAtomCount(atom.count)
                needed <= 0 ||
                    CounterRemovalPool.available(state, controllerId, atom, sourceId, predicateEvaluator) >= needed
            }
        }
    }

    /** Is [entityId] attached to something? The Unattach cost's payability gate. */
    private fun isAttached(state: GameState, entityId: EntityId): Boolean =
        state.getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
            ?.targetId != null

    /** Perform payment for a single [CostAtom] paid as an activated-ability cost. */
    private fun payAtom(
        state: GameState,
        atom: CostAtom,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
        choices: CostPaymentChoices,
        abilityContext: SpellPaymentContext?,
    ): CostPaymentResult = when (atom) {
        is CostAtom.Mana -> {
            val newPool = payManaCost(manaPool, atom.cost, abilityContext)
                ?: return CostPaymentResult.failure("Cannot pay mana cost")
            CostPaymentResult.success(state, newPool)
        }
        // Every card at once, through the shared discard path so a card-intrinsic discard
        // replacement (madness, CR 702.35a) still applies. An empty hand pays it for free.
        is CostAtom.DiscardHand -> {
            val cardsInHand = state.getZone(ZoneKey(controllerId, Zone.HAND))
            if (cardsInHand.isEmpty()) {
                CostPaymentResult.success(state, manaPool)
            } else {
                val result = zones.discardCards(state, controllerId, cardsInHand)
                CostPaymentResult.success(result.state, manaPool, result.events)
            }
        }
        is CostAtom.PayLife -> {
            val life = CostAtomAmounts.life(state, atom, controllerId, predicateEvaluator, sourceId)
            if (life >= CostAtomAmounts.UNPRICEABLE) return CostPaymentResult.failure("This life cost can't be paid")
            // Validated before the mana was produced; Mana Confluence may have spent the life since
            // (CR 119.4). A cost-scoped ban is the caller's to check, since only it knows the purpose.
            if (!state.canPayLife(controllerId, life, LifePaymentPurpose.OTHER)) {
                return CostPaymentResult.failure("Not enough life to pay $life")
            }
            val (newState, events) = LifePaymentService.pay(zones, state, controllerId, life)
                ?: return CostPaymentResult.failure("Player has no life total")
            CostPaymentResult.success(newState, manaPool, events = events)
        }
        // Every matching permanent, so there is nothing to choose and nothing to auto-pick around.
        is CostAtom.SacrificeAll -> {
            val all = sacrificeAllCandidates(state, atom, controllerId, sourceId)
            if (all.isEmpty()) CostPaymentResult.success(state, manaPool)
            else paySacrificeList(
                state, all, atom.filter,
                requiredCount = all.size, excludeSelf = false, sourceId, controllerId, manaPool
            )
        }
        is CostAtom.Sacrifice -> paySacrificeList(
            state, choices.sacrificeChoices, atom.filter,
            requiredCount = atom.count, excludeSelf = atom.excludeSelf, sourceId, controllerId, manaPool,
            distinctNames = atom.distinctNames
        )
        is CostAtom.VariablePermanents -> payVariablePermanentsList(
            state, atom, choices.variablePermanentChoices, sourceId, controllerId, manaPool
        )
        is CostAtom.Discard -> {
            var workState = state
            val toDiscard: List<EntityId> = if (atom.random) {
                // Engine chooses the discarded cards at random — no player selection.
                val eligible = findMatchingCardsUnified(
                    state, state.getZone(ZoneKey(controllerId, Zone.HAND)), atom.filter, controllerId, sourceId
                )
                if (eligible.size < atom.count) {
                    return CostPaymentResult.failure("Not enough cards to discard at random")
                }
                val (shuffled, advanced) = state.nextRandom { shuffle(eligible) }
                workState = advanced
                shuffled.take(atom.count)
            } else {
                if (choices.discardChoices.size < atom.count) {
                    return CostPaymentResult.failure("Must choose ${atom.count} card(s) to discard")
                }
                // A GameAction is client-supplied: the discards must be distinct cards in the
                // payer's hand that match the cost's filter ("Discard a Mountain card or a red card").
                val chosen = choices.discardChoices.take(atom.count)
                val eligible = findMatchingCardsUnified(
                    state, state.getZone(ZoneKey(controllerId, Zone.HAND)), atom.filter, controllerId, sourceId
                ).toSet()
                if (chosen.distinct().size != chosen.size || chosen.any { it !in eligible }) {
                    return CostPaymentResult.failure("Must choose ${atom.count} matching card(s) in hand to discard")
                }
                if (!SameNameDiscardCost.satisfiedBy(state, atom, chosen)) {
                    return CostPaymentResult.failure(
                        if (atom.distinctNames) "The discarded cards must have different names"
                        else "The discarded cards must have the same name"
                    )
                }
                chosen
            }
            val result = zones.discardCards(workState, controllerId, toDiscard)
            CostPaymentResult.success(result.state, manaPool, result.events)
        }
        is CostAtom.ExileFrom ->
            exileCardsFromZone(state, controllerId, sourceId, atom, choices.exileChoices, manaPool, choices.xValue)
        // Rides `exileChoices`, the same channel the client already fills for a graveyard exile
        // cost. No card carries both an ExileFrom and a CollectEvidence cost, so the two can't be
        // confused for one another.
        is CostAtom.CollectEvidence ->
            when (
                val result = com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver.collect(
                    zones,
                    state, controllerId,
                    com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                        .evaluate(state, atom.amount, choices.xValue),
                    choices.exileChoices,
                    state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Collect evidence",
                    // "Cards exiled with it": an atom that asked to link hands the payment the
                    // permanent whose ability is being activated, so the exiles land in its pile.
                    linkToSourceId = sourceId.takeIf { atom.linkToSource },
                )
            ) {
                is com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver.Result.Success ->
                    CostPaymentResult.success(result.state, manaPool, result.events)
                is com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver.Result.Failure ->
                    CostPaymentResult.failure(result.reason)
            }
        // Rides `exileChoices` like every other graveyard exile cost. The payer's selection is
        // honoured whenever it is legal (including a deliberate overpay); an absent or illegal one
        // falls back to the resolver's own pick, which is what the AI / engine-direct paths use.
        is CostAtom.ExileFromGraveyardForTotal -> {
            val resolver = com.wingedsheep.engine.handlers.costs.GraveyardTotalExileResolver
            val candidates = resolver.candidates(state, controllerId, atom.measure, atom.filter, excludeCardId = sourceId.takeIf { atom.excludeSelf }, predicateEvaluator = predicateEvaluator)
            val toExile = resolver.resolveSelection(candidates, atom.minTotal, choices.exileChoices)
            if (toExile.isEmpty()) {
                CostPaymentResult.failure(
                    "Cannot pay ${atom.description}: matching graveyard cards total only " +
                        "${candidates.total}"
                )
            } else {
                val (exiledState, exileEvents) = resolver.exile(zones, state, toExile)
                CostPaymentResult.success(exiledState, manaPool, exileEvents)
            }
        }
        is CostAtom.Mill -> {
            // Same announcement semantics as the mill effect (GatherCardsExecutor): apply
            // mill ModifyKeywordActionAmount replacements once to the announced count (CR 616.1), then take that
            // many off the top. `take` clamps, so a replacement that enlarges the mill past the
            // library mills as many as possible — the affordability check above already guaranteed
            // the printed count is available. Emits the library→graveyard zone changes plus the
            // CardsMilledEvent mill triggers match on.
            // When the order of those replacements matters the payer chose a count before paying
            // (ActivationChoicePauses); only a count some order produces is accepted.
            val outcomes = KeywordActionAmountModifier.millOutcomes(state, controllerId, atom.count, predicateEvaluator)
            val effectiveCount = outcomes.singleOrNull()?.count
                ?: choices.millCount?.takeIf { chosen -> outcomes.any { it.count == chosen } }
                ?: return CostPaymentResult.failure("Choose the order your mill replacement effects apply in")
            val milled = state.getZone(ZoneKey(controllerId, Zone.LIBRARY)).take(effectiveCount)
            val result = zones.moveToZoneBatch(state, milled, Zone.GRAVEYARD)
            val (millState, milledEvent) = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
                .trackMill(result.state, result.events, milled)
            CostPaymentResult.success(millState, manaPool, result.events + listOfNotNull(milledEvent))
        }
        is CostAtom.ExileTopOfLibrary -> {
            // No mill replacement to apply — exiling from the top is not milling (CR 701.17a), so
            // the announced count is the paid count, and the affordability check above already
            // guaranteed the library holds it. Emits ordinary library→exile zone changes.
            val exiled = state.getZone(ZoneKey(controllerId, Zone.LIBRARY)).take(atom.count)
            val result = zones.moveToZoneBatch(state, exiled, Zone.EXILE)
            CostPaymentResult.success(result.state, manaPool, result.events)
        }
        is CostAtom.TapPermanents -> payTapPermanents(state, atom, sourceId, controllerId, manaPool, choices)
        is CostAtom.ReturnToHand -> payReturnToHand(state, atom, sourceId, controllerId, manaPool, choices)
        is CostAtom.PutOnLibrary -> {
            val eligible = PutOnLibraryCost.candidates(state, controllerId, sourceId, atom, predicateEvaluator)
            // Even when every card must move, two or more still need a chosen order.
            val chosen = choices.putOnLibraryChoices.ifEmpty {
                if (atom.count == 1 && eligible.size == 1) eligible else emptyList()
            }
            if (chosen.size != atom.count || chosen.any { it !in eligible }) {
                return CostPaymentResult.failure("Invalid choice of cards to put into your library")
            }
            val result = PutOnLibraryCost.pay(state, zones, controllerId, atom, chosen)
            if (!result.success) return CostPaymentResult.failure("Choose distinct cards to put into your library")
            CostPaymentResult.success(result.state, manaPool, result.events)
        }
        is CostAtom.RevealFromHand -> {
            val eligible = SharedColorRevealCost.eligible(
                state, atom,
                findMatchingCardsUnified(state, state.getZone(ZoneKey(controllerId, Zone.HAND)), atom.filter, controllerId, sourceId)
            )
            // A pre-chosen selection must be exactly `count` distinct eligible hand cards; with no
            // selection the payment is forced only when exactly `count` candidates qualify
            // (ActivationChoicePauses asks for the choice otherwise). The cards stay in hand
            // (CR 701.20b): paying publishes them and changes no zone.
            val chosen = when {
                atom.entireHand -> state.getHand(controllerId)
                choices.revealChoices.isNotEmpty() -> choices.revealChoices
                eligible.size == atom.count -> eligible
                else -> return CostPaymentResult.failure("Must choose ${atom.count} card(s) to reveal")
            }
            if ((!atom.entireHand && chosen.size != atom.count) ||
                chosen.toSet().size != chosen.size || chosen.any { it !in eligible }
            ) {
                return CostPaymentResult.failure("Invalid choice of cards to reveal")
            }
            if (!SharedColorRevealCost.satisfiedBy(state, atom, chosen)) {
                return CostPaymentResult.failure("The revealed cards must share a color")
            }
            val cards = chosen.map { state.getEntity(it)?.get<CardComponent>() }
            val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name
            CostPaymentResult.success(
                state, manaPool,
                listOf(
                    CardsRevealedEvent(
                        revealingPlayerId = controllerId,
                        cardIds = chosen,
                        cardNames = cards.map { it?.name ?: "Unknown" },
                        imageUris = cards.map { it?.imageUri },
                        source = sourceName
                    )
                )
            )
        }
        is CostAtom.Unattach -> {
            // The shared chokepoint clears both ends of the link and reports the
            // PermanentUnattachedEvent, so a "becomes unattached" trigger sees this payment exactly
            // as it sees the UnattachEquipmentEffect. It no-ops when nothing is attached; the gate
            // above already established that something is, so that only happens if the host left
            // between the two checks — in which case the cost is paid by there being nothing owed.
            val holderId = if (atom.ofGrantingPermanent) {
                choices.granterId ?: return CostPaymentResult.failure("Granting permanent not provided for cost")
            } else sourceId
            val (unattached, events) = com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
                .unattachEmittingEvent(state, holderId)
            CostPaymentResult.success(unattached, manaPool, events)
        }
        is CostAtom.RevealChosenOpponent -> {
            val note = state.getEntity(sourceId)?.get<NotedOpponentComponent>()
                ?.takeIf { it.canReveal(controllerId) }
                ?: return CostPaymentResult.failure("No secret opponent chosen by this player")
            val name = state.getEntity(note.opponentId)
                ?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name ?: "opponent"
            CostPaymentResult.success(
                state.updateEntity(sourceId) { it.with(note.copy(revealed = true)) },
                manaPool,
                events = listOf(com.wingedsheep.engine.core.PlayerActionTakenEvent(controllerId, "Revealed $name")),
            )
        }
        is CostAtom.RevealNotedCreatureType -> {
            // Publishing the note is the whole payment: the types stay where they are and simply
            // stop being secret (CR 702.106c's "doing so will reveal the chosen name"). The
            // affordability gate above already established that this player made the note, so a
            // missing component here means the source left the battlefield between the two checks.
            val noted = state.getEntity(sourceId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.NotedCreatureTypesComponent>()
            if (noted == null || noted.types.isEmpty()) {
                CostPaymentResult.success(state, manaPool)
            } else {
                val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Unknown"
                CostPaymentResult.success(
                    state.updateEntity(sourceId) { c -> c.with(noted.copy(secretTo = null)) },
                    manaPool,
                    events = noted.types.map { type ->
                        CreatureTypeRevealedEvent(
                            playerId = controllerId,
                            sourceId = sourceId,
                            sourceName = sourceName,
                            revealedType = type
                        )
                    }
                )
            }
        }
        is CostAtom.PutCountersOnPermanent ->
            CostPaymentResult.failure("PutCountersOnPermanent is a PayCost, not an activated-ability cost")
        is CostAtom.PutCountersOnSelf -> {
            // Counters put on as a cost are an ordinary counter placement (CR 122.6), so they run
            // through the same chokepoint as the AddCounters effect: the "can't have counters put
            // on it" gate (CR 614.17 / Solemnity), the placement replacements (Hardened Scales,
            // Corpsejack Menace — not Doubling Season, whose "if an effect would put" excludes a
            // cost), and the first-placement-this-turn marker. A permanent that can't receive
            // counters can't pay it at all (CR 614.17b) — canPayAtom keeps the activation from
            // being offered, and this refuses one that slips past it.
            val counterType = atom.counterType
            if (!state.projectedState.canReceiveCounters(sourceId, counterType)) {
                CostPaymentResult.failure("Counters can't be put on this permanent")
            } else {
                val current = state.getEntity(sourceId)?.get<CountersComponent>() ?: CountersComponent()
                val modifiedCount = ReplacementEffectUtils.applyCounterPlacementModifiers(
                    state, sourceId, counterType, atom.count, placerId = controllerId,
                    predicateEvaluator = predicateEvaluator, byEffect = false
                )
                // A replacement or a holder's limit can cut the placement to nothing: then no
                // counter is put on it and nothing is announced, but the cost is still paid.
                if (modifiedCount <= 0) {
                    CostPaymentResult.success(state, manaPool)
                } else {
                    val firstThisTurn = DamageUtils.isFirstCounterThisTurn(state, sourceId)
                    val firstOfTypeThisTurn = DamageUtils.isFirstCounterOfTypeThisTurn(state, sourceId, counterType)
                    val newState = state.updateEntity(sourceId) { c ->
                        c.with(current.withAdded(counterType, modifiedCount))
                    }.let {
                        DamageUtils.markCounterPlacedOnCreature(
                            it, controllerId, sourceId, counterType
                        )
                    }
                    val entityName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: ""
                    CostPaymentResult.success(
                        newState,
                        manaPool,
                        events = listOf(
                            CountersAddedEvent(
                                sourceId, counterType, modifiedCount, entityName,
                                firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn, placedBy = controllerId,
                            )
                        ),
                    )
                }
            }
        }
        is CostAtom.PayPlayerCounters -> {
            val amount = CostAtomAmounts.evaluate(
                state, atom.amount, choices.xValue, choices.targets
            )
            val (paid, events) = PlayerCounterPayment.pay(
                state, controllerId, atom.counterType, amount
            ) ?: return CostPaymentResult.failure("Not enough ${atom.counterType.printed} counters")
            CostPaymentResult.success(paid, manaPool, events)
        }
        is CostAtom.RemoveCounters -> {
            val counterType = atom.counterType
            val requiredCount = getAtomCount(atom.count, choices)
            var newState = state
            val events = mutableListOf<GameEvent>()

            if (atom.self) {
                // Removing zero counters pays the cost without changing state or emitting an event.
                if (requiredCount == 0) return CostPaymentResult.success(state, manaPool)
                // Remove from source permanent (self-cost)
                val counters = state.getEntity(sourceId)?.get<CountersComponent>()
                    ?: return CostPaymentResult.failure("Source has no counters")
                // The permanent's own name, not the literal "Source" — this string is the log line
                // the player reads ("Removed 2 storage counter(s) from Bottomless Vault").
                val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Permanent"
                if (counterType != null) {
                    val current = CounterRemovalPool.countersOn(state, sourceId, counterType)
                    if (current < requiredCount) {
                        return CostPaymentResult.failure("Source has only $current ${counterType.printed} counters, need $requiredCount")
                    }
                    newState = newState.updateEntity(sourceId) { c ->
                        c.with(counters.withRemoved(counterType, requiredCount))
                    }
                    events.add(CountersRemovedEvent(sourceId, counterType, requiredCount, sourceName, removedBy = controllerId))
                } else {
                    // Any kind: the payer says which, unless there is only one kind to give up.
                    val onlyKind = CounterRemovalPool.removable(state, sourceId).keys.singleOrNull()
                    val removals = choices.distributedCounterRemovals.ifEmpty {
                        listOfNotNull(onlyKind?.let { DistributedCounterRemoval(sourceId, it.printed, requiredCount) })
                    }
                    if (removals.sumOf { it.count } != requiredCount) {
                        return CostPaymentResult.failure("Choose $requiredCount counter(s) to remove from $sourceName")
                    }
                    val execution = CostPaymentService.applyDistributedCounterRemovals(
                        newState, controllerId, atom, removals, sourceId, predicateEvaluator = predicateEvaluator
                    )
                    if (!execution.success) return CostPaymentResult.failure("$sourceName doesn't have those counters to remove")
                    newState = execution.state
                    events.addAll(execution.events)
                }
            } else {
                val removals = choices.distributedCounterRemovals
                val totalChosen = removals.sumOf { it.count }
                if (totalChosen != requiredCount) {
                    return CostPaymentResult.failure(
                        "Counter removal total ($totalChosen) does not match required count ($requiredCount)"
                    )
                }
                val execution = CostPaymentService.applyDistributedCounterRemovals(
                    newState, controllerId, atom, removals, sourceId,
                    predicateEvaluator = predicateEvaluator
                )
                if (!execution.success) return CostPaymentResult.failure("Counter removal validation failed")
                newState = execution.state
                events.addAll(execution.events)
            }
            CostPaymentResult.success(newState, manaPool, events)
        }
    }

    /**
     * Sacrifice [requiredCount] permanents from [sacrificeChoices], each validated against [filter]
     * (and excluded from being the source when [excludeSelf]). Shared by the [CostAtom.Sacrifice]
     * atom and the chosen-creature-type sacrifice cost so both go through one cleanup path.
     */
    private fun paySacrificeList(
        state: GameState,
        sacrificeChoices: List<EntityId>,
        filter: GameObjectFilter,
        requiredCount: Int,
        excludeSelf: Boolean,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
        distinctNames: Boolean = false,
    ): CostPaymentResult {
        // When no choice was supplied, auto-pick from the legal candidates — but ONLY when the
        // choice is forced (candidates <= requiredCount). When candidates > requiredCount it's a
        // real choice that ActivateAbilityHandler pauses for; we should never silently take the
        // first N. This mirrors exileCardsFromZone's auto-pick for empty exile choices, and lets
        // the forced case (e.g. exactly one artifact) resolve without a decision while breaking the
        // AI's infinite "Not enough sacrifice targets chosen" loop.
        val toSacrificeList = if (sacrificeChoices.isEmpty()) {
            val candidates = findMatchingCardsUnified(
                state, state.controlledBattlefield(controllerId), filter, controllerId, sourceId
            ).let { if (excludeSelf) it.filter { id -> id != sourceId } else it }
                .let { SacrificeCostLegality.sacrificeableForCost(state, it) }
            if (candidates.size < requiredCount) {
                return CostPaymentResult.failure("Not enough sacrifice targets chosen (need $requiredCount, got ${candidates.size})")
            }
            // "With different names" requires a real choice (ActivateAbilityHandler always pauses
            // for it), so an empty selection here means the cost wasn't paid — never auto-pick.
            if (candidates.size > requiredCount || distinctNames) {
                // A real choice reached the cost path with no selection — fail rather than guess.
                return CostPaymentResult.failure("Not enough sacrifice targets chosen (need $requiredCount, got 0)")
            }
            candidates.take(requiredCount)
        } else {
            sacrificeChoices.take(requiredCount)
        }
        if (toSacrificeList.size < requiredCount) {
            return CostPaymentResult.failure("Not enough sacrifice targets chosen (need $requiredCount, got ${toSacrificeList.size})")
        }
        // "Sacrifice N ... with different names" — the chosen permanents must be pairwise distinct.
        if (distinctNames) {
            val names = toSacrificeList.mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name }
            if (names.size != toSacrificeList.size || names.toSet().size != names.size) {
                return CostPaymentResult.failure("Sacrificed permanents must all have different names")
            }
        }
        // sourceId so a source-relative sacrifice filter (`…attachedToSource()`) validates against
        // the ability's own source, exactly as it was enumerated.
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        val projected = state.projectedState
        // All permanents sacrificed for this one cost leave together, even if a watcher moves first:
        // each is remembered as it was before any left.
        val lookBack = zones.freezeLookBack(state, toSacrificeList)
        var newState = state
        val events = mutableListOf<GameEvent>()
        for (toSacrifice in toSacrificeList) {
            val sacrificeContainer = newState.getEntity(toSacrifice)
                ?: return CostPaymentResult.failure("Sacrifice target not found")
            val sacrificeController = projected.getController(toSacrifice)
                ?: return CostPaymentResult.failure("Sacrifice target has no controller")
            if (sacrificeController != controllerId || toSacrifice !in state.getBattlefield()) {
                return CostPaymentResult.failure("Can only sacrifice permanents you control")
            }
            val sacrificeName = sacrificeContainer.get<CardComponent>()?.name ?: "Unknown"

            if (!predicateEvaluator.matches(state, projected, toSacrifice, filter, context)) {
                return CostPaymentResult.failure("Sacrifice target does not match the required filter")
            }
            if (!SacrificeCostLegality.canSacrificeForCost(state, toSacrifice)) {
                return CostPaymentResult.failure("$sacrificeName can't be sacrificed to pay this cost")
            }
            // Validate excludeSelf: "sacrifice another creature" cannot sacrifice the source.
            if (excludeSelf && toSacrifice == sourceId) {
                return CostPaymentResult.failure("Sacrifice target does not match the required filter")
            }

            // Capture AttachedToComponent before zone transition — needed by effects that
            // read the enchanted creature from the sacrificed aura at resolution time.
            val attachedTo = sacrificeContainer.get<AttachedToComponent>()

            // Track Food sacrifice before zone transition
            newState = ZoneTransitionService.trackPermanentSacrifice(newState, listOf(toSacrifice), sacrificeController)

            // Delegate zone movement to ZoneTransitionService for full cleanup
            val transitionResult = zones.moveToZone(
                newState, toSacrifice, Zone.GRAVEYARD, ZoneEntryOptions(lookBackGrants = lookBack[toSacrifice])
            )
            newState = transitionResult.state

            // Restore AttachedToComponent for effects that need it at resolution time
            if (attachedTo != null) {
                newState = newState.updateEntity(toSacrifice) { c -> c.with(attachedTo) }
            }

            events.add(PermanentsSacrificedEvent(sacrificeController, listOf(toSacrifice), listOf(sacrificeName)))
            events.addAll(transitionResult.events)
        }
        return CostPaymentResult.success(newState, manaPool, events)
    }

    /**
     * Pay a [CostAtom.VariablePermanents] variable-count cost: exile or sacrifice *every* permanent
     * the player chose, re-validating that each matches the atom's filter, is controlled by the
     * activator, and — when `excludeSelf` — isn't the ability's own source. At least `minCount` must
     * be chosen. Unlike the fixed-count sacrifice / exile-from-zone atoms this pays with all
     * selected permanents (the count is the player's choice, CR 601.2b).
     *
     * A `SACRIFICE` atom delegates to the shared [paySacrificeList] so it fires "whenever you
     * sacrifice" triggers and tracks Food/permanent sacrifices exactly like a fixed-count sacrifice
     * cost; only the required count differs (all chosen, rather than a printed N). An `EXILE` atom
     * moves the permanents via [ZoneTransitionService.moveToZone], so attached Auras fall off,
     * tokens cease to exist, and leaves-the-battlefield triggers fire. A `TAP` atom taps them in
     * place (Teamwork N, CR 702.194a) — the permanents stay on the battlefield, so only CR 701.26a's
     * "only untapped permanents can be tapped" applies; summoning sickness (CR 302.6) governs the
     * `{T}` symbol, not a tap cost, exactly as with crew.
     */
    private fun payVariablePermanentsList(
        state: GameState,
        atom: CostAtom.VariablePermanents,
        choices: List<EntityId>?,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
    ): CostPaymentResult {
        val filter = atom.filter
        val minCount = atom.minCount
        val excludeSelf = atom.excludeSelf
        val verb = VariablePermanentsCost.verb(atom.action)
        // With no selection supplied, auto-pick ONLY when the choice is forced (exactly minCount
        // eligible). A real choice (more eligible than minCount) is paused for by
        // ActivateAbilityHandler; never silently guess which permanents to pay with.
        val toPay: List<EntityId> = if (choices == null) {
            val candidates = findMatchingCardsUnified(
                state, state.controlledBattlefield(controllerId), filter, controllerId, sourceId
            ).let { if (excludeSelf) it.filter { id -> id != sourceId } else it }
                .let { if (atom.action == PermanentCostAction.TAP) it.filter { id -> state.canTapForCost(id) } else it }
                .let { if (atom.action == PermanentCostAction.SACRIFICE) SacrificeCostLegality.sacrificeableForCost(state, it) else it }
            if (candidates.size < minCount) {
                return CostPaymentResult.failure("Not enough permanents to $verb (need $minCount, got ${candidates.size})")
            }
            if (candidates.size > minCount) {
                return CostPaymentResult.failure("No permanents chosen to $verb (need at least $minCount)")
            }
            candidates
        } else {
            choices
        }
        // One permanent, one contribution. A repeated id would inflate both floors below — the
        // count check immediately after and the measure check under it — while the permanent is
        // only ever paid with once. Checked here, ahead of both, and for every action: TAP used to
        // reject a duplicate incidentally (its second pass saw the permanent already tapped) but
        // now validates against the pre-payment state, and SACRIFICE/EXILE only ever rejected one
        // by accident (count arithmetic; "not found" on the second move). Mirrors the same guard in
        // `CastSpellHandler.validate`.
        if (toPay.size != toPay.distinct().size) {
            return CostPaymentResult.failure("The same permanent can't be chosen twice to $verb")
        }
        if (toPay.size < minCount) {
            return CostPaymentResult.failure("Not enough permanents chosen to $verb (need $minCount, got ${toPay.size})")
        }
        if (atom.action == PermanentCostAction.SACRIFICE && toPay.any { !SacrificeCostLegality.canSacrificeForCost(state, it) }) {
            return CostPaymentResult.failure("A chosen permanent can't be sacrificed to pay this cost")
        }
        val maxCount = atom.maxCount
        if (maxCount != null && toPay.size > maxCount) {
            return CostPaymentResult.failure("Too many permanents chosen to $verb (at most $maxCount, got ${toPay.size})")
        }
        // A measure floor ("… with total power N or more") is checked instead of, or alongside, the
        // count floor — CR 702.194a's teamwork threshold is on the sum, not the size.
        if (atom.minMeasure > 0) {
            val measured = VariablePermanentsCost.measure(state, atom.xMeasure, toPay)
            if (measured < atom.minMeasure) {
                return CostPaymentResult.failure(
                    "Chosen permanents fall short of the required ${VariablePermanentsCost.measureName(atom.xMeasure)} " +
                        "(need ${atom.minMeasure}, got $measured)"
                )
            }
        }
        // An **activated ability's** TAP variable-permanents cost. This is the only unreached one of
        // the three actions on the activated-ability path today — no printed card pays a TAP
        // `VariablePermanents` cost from an ability — but keeping it honest is what lets the shared
        // helper serve the first one that does.
        //
        // The tap cause ([TapReason]) stays UNSPECIFIED here on purpose: a cause is named by the
        // *mechanic that declared the cost* (see [TapReason.forChoiceSlot]), and an ability cost has
        // no declared cast-choice slot. Teamwork is a spell's additional cost (CR 702.194a) and is
        // stamped on the cast path in `CastSpellHandler`; naming any cause here would be a guess.
        if (atom.action == PermanentCostAction.TAP) {
            // sourceId, so a source-relative filter re-validates exactly as it was enumerated.
            val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
            val projected = state.projectedState
            for (id in toPay) {
                val container = state.getEntity(id)
                    ?: return CostPaymentResult.failure("Permanent to tap not found")
                if (projected.getController(id) != controllerId) {
                    return CostPaymentResult.failure("Can only tap permanents you control")
                }
                if (!state.canTapForCost(id, container)) {
                    return CostPaymentResult.failure(state.tapCostError(id, "Permanent to tap is already tapped"))
                }
                if (!predicateEvaluator.matches(state, projected, id, filter, context)) {
                    return CostPaymentResult.failure("Permanent to tap does not match the required filter")
                }
                if (excludeSelf && id == sourceId) {
                    return CostPaymentResult.failure("Cannot tap the source permanent for this cost")
                }
            }
            val (newState, events) = VariablePermanentsCost.tapAll(state, toPay, TapReason.UNSPECIFIED)
            return CostPaymentResult.success(newState, manaPool, events)
        }
        if (atom.action == PermanentCostAction.SACRIFICE) {
            // "Any number" answered with none sacrifices nothing (paySacrificeList would read an
            // empty list as "not chosen" and refuse).
            if (toPay.isEmpty()) return CostPaymentResult.success(state, manaPool)
            // requiredCount = the whole chosen set: the count is the payer's choice, not a printed N.
            return paySacrificeList(
                state, toPay, filter,
                requiredCount = toPay.size, excludeSelf = excludeSelf,
                sourceId = sourceId, controllerId = controllerId, manaPool = manaPool,
            )
        }
        // EXILE re-validation — same source-relative resolution as the TAP branch above.
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        val projected = state.projectedState
        var newState = state
        val events = mutableListOf<GameEvent>()
        val lookBack = zones.freezeLookBack(state, toPay)
        for (id in toPay) {
            val container = newState.getEntity(id)
                ?: return CostPaymentResult.failure("Permanent to exile not found")
            val itsController = projected.getController(id)
                ?: return CostPaymentResult.failure("Permanent to exile has no controller")
            if (itsController != controllerId) {
                return CostPaymentResult.failure("Can only exile permanents you control")
            }
            if (!predicateEvaluator.matches(state, projected, id, filter, context)) {
                return CostPaymentResult.failure("Permanent to exile does not match the required filter")
            }
            if (excludeSelf && id == sourceId) {
                return CostPaymentResult.failure("Cannot exile the source permanent for this cost")
            }
            val transitionResult = zones.moveToZone(newState, id, Zone.EXILE, ZoneEntryOptions(lookBackGrants = lookBack[id]))
            newState = transitionResult.state
            events.addAll(transitionResult.events)
        }
        return CostPaymentResult.success(newState, manaPool, events)
    }

    /** Pay a [CostAtom.TapPermanents] atom from the chosen tap targets, re-validating each. */
    private fun payTapPermanents(
        state: GameState,
        atom: CostAtom.TapPermanents,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
        choices: CostPaymentChoices,
    ): CostPaymentResult {
        val toTap = choices.tapChoices
        val verb = if (atom.untaps) "untap" else "tap"
        if (toTap.size != atom.count) {
            return CostPaymentResult.failure("Wrong number of permanents chosen to $verb (need ${atom.count}, got ${toTap.size})")
        }
        if (toTap.toSet().size != toTap.size) {
            return CostPaymentResult.failure("Cannot $verb the same permanent twice for one cost")
        }
        if (atom.excludeSelf && sourceId in toTap) {
            return CostPaymentResult.failure("Cannot tap self for this cost")
        }

        // Defense in depth: the enumerator only offers untapped, controlled, matching
        // permanents (CostEnumerationUtils.findAbilityTapTargets), but the chosen ids
        // arrive on the action from the client — re-validate here so a malformed action
        // can't "pay" a tap cost by re-tapping an already-tapped or ineligible permanent
        // (Station, Cryptic Gateway). Filter matching uses projected state (CR 613).
        val projected = state.projectedState
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        for (permanentId in toTap) {
            val entity = state.getEntity(permanentId)
                ?: return CostPaymentResult.failure("Permanent to tap no longer exists")
            if (permanentId !in state.getBattlefield()) {
                return CostPaymentResult.failure("Permanent to tap is not on the battlefield")
            }
            if (!atom.opponentControlled && projected.getController(permanentId) != controllerId) {
                return CostPaymentResult.failure("Can only $verb permanents you control")
            }
            if (atom.untaps) {
                if (!entity.has<TappedComponent>()) {
                    return CostPaymentResult.failure("Permanent to untap is not tapped")
                }
                if (!canBecomeUntappedForCost(state, permanentId)) {
                    return CostPaymentResult.failure("Permanent to untap can't become untapped")
                }
            } else if (!state.canTapForCost(permanentId, entity)) {
                return CostPaymentResult.failure(state.tapCostError(permanentId, "Permanent to tap is already tapped"))
            }
            if (!predicateEvaluator.matches(state, projected, permanentId, atom.filter, context)) {
                return CostPaymentResult.failure("Permanent to $verb does not match ${atom.filter.description}")
            }
        }
        if (!SharedCreatureTypeTapCost.satisfiedBy(state, atom, toTap)) {
            return CostPaymentResult.failure("Permanents to tap must share a creature type")
        }

        var newState = state
        val events = mutableListOf<GameEvent>()
        if (atom.untaps) {
            // The untap atom is the one chokepoint for untapping, so "whenever this becomes
            // untapped" triggers see a cost-paid untap like any other.
            for (permanentId in toTap) {
                val (untappedState, untapEvents) = untapOrConsumeStun(newState, permanentId)
                newState = untappedState
                events.addAll(untapEvents)
            }
            return CostPaymentResult.success(newState, manaPool, events)
        }
        for (permanentId in toTap) {
            // The tap atom emits the TappedEvent so "whenever this becomes tapped" triggers fire
            // when a creature is tapped to pay a cost (Station, Cryptic Gateway). Open-coding the
            // mutation here used to drop the event (cf. the declare-attackers fix in
            // AttackPhaseManager.commitAttackDeclaration).
            val (tappedState, event) = tap(newState, permanentId)
            newState = tappedState
            events.addAll(event)
        }
        return CostPaymentResult.success(newState, manaPool, events)
    }

    /** Pay a [CostAtom.ReturnToHand] atom from the chosen bounce targets, validating each. */
    private fun payReturnToHand(
        state: GameState,
        atom: CostAtom.ReturnToHand,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
        choices: CostPaymentChoices,
    ): CostPaymentResult {
        if (choices.bounceChoices.size < atom.count) {
            return CostPaymentResult.failure("Not enough permanents chosen to bounce (need ${atom.count}, got ${choices.bounceChoices.size})")
        }

        val toBounceList = choices.bounceChoices.take(atom.count)
        var newState = state
        val allEvents = mutableListOf<GameEvent>()

        val lookBack = zones.freezeLookBack(state, toBounceList)
        for (toBounce in toBounceList) {
            newState.getEntity(toBounce)
                ?: return CostPaymentResult.failure("Bounce target not found")

            // Validate against the same candidate set affordability and the prompt used, so an
            // opponent's permanent is rejected for an ordinary "you control" bounce and accepted
            // for a control-agnostic one (Drake Familiar).
            if (toBounce !in findBounceCandidatesUnified(newState, controllerId, atom, sourceId)) {
                return CostPaymentResult.failure("Bounce target does not match the required filter")
            }

            // Delegate zone movement to ZoneTransitionService for full cleanup
            val transitionResult = zones.moveToZone(
                newState, toBounce, Zone.HAND, ZoneEntryOptions(lookBackGrants = lookBack[toBounce])
            )
            newState = transitionResult.state
            allEvents.addAll(transitionResult.events)
        }

        return CostPaymentResult.success(newState, manaPool, allEvents)
    }

    /**
     * Whether [controllerId] could pay the spell additional cost [cost] (CR 118.3) — each cost kind
     * answers for itself; see [com.wingedsheep.engine.mechanics.cost.spell.SpellCostKind.canPay].
     */
    fun canPayAdditionalCost(
        state: GameState,
        cost: AdditionalCost,
        controllerId: EntityId
    ): Boolean = com.wingedsheep.engine.mechanics.cost.spell.SpellCosts.canPay(state, cost, controllerId, this)

    /**
     * Enumerate every entity the caster could legally pick for an
     * [AdditionalCost.ChooseEntity] step. For each (zone, filter) entry in
     * [AdditionalCost.ChooseEntity.zoneFilters], iterate the caster's slice of
     * that zone and apply the filter — projected state for the battlefield,
     * base state for hidden / card zones (matching the Behold convention).
     *
     * Shared so the enumerator, validation, and payment paths all see the same
     * candidate set.
     */
    fun findChooseEntityCandidates(
        state: GameState,
        cost: AdditionalCost.ChooseEntity,
        controllerId: EntityId,
    ): List<EntityId> {
        val projected = state.projectedState
        val ctx = PredicateContext(controllerId = controllerId)
        return cost.zoneFilters.flatMap { (zone, filter) ->
            when (zone) {
                Zone.BATTLEFIELD -> projected.getBattlefieldControlledBy(controllerId)
                    .filter { predicateEvaluator.matches(state, projected, it, filter, ctx) }
                else -> state.getZone(ZoneKey(controllerId, zone))
                    .filter { predicateEvaluator.matches(state, state.projectedState, it, filter, ctx) }
            }
        }
    }

    /**
     * Exile a specified number of cards matching [filter] from the controller's [fromZone].
     * Uses provided exile choices if available, otherwise auto-selects. Ability exile costs are
     * graveyard-only today (Costs.ExileFromGraveyard → CostAtom.ExileFrom(GRAVEYARD)); the zone
     * parameter keeps the helper honest for any future non-graveyard ability exile.
     */
    /**
     * The attached permanent's printed mana cost as a payable atom — the un-lowered form of
     * [AbilityCost.AttachedPermanentManaCost]. An unattached source prices as {0}.
     */
    private fun attachedManaCostAtom(state: GameState, sourceId: EntityId): CostAtom.Mana {
        val attachedTo = state.getEntity(sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
            ?.targetId
        val manaCost = attachedTo
            ?.let { state.getEntity(it)?.get<CardComponent>()?.manaCost }
            ?: com.wingedsheep.sdk.core.ManaCost(emptyList())
        return CostAtom.Mana(manaCost)
    }

    private fun exileCardsFromZone(
        state: GameState,
        controllerId: EntityId,
        sourceId: EntityId,
        atom: CostAtom.ExileFrom,
        exileChoices: List<EntityId>,
        manaPool: ManaPool,
        xValue: Int,
    ): CostPaymentResult {
        val fromZone = atom.zone
        val count = atom.count

        val byOwner = exileCandidatesByOwner(state, atom, controllerId, sourceId, xValue)

        val toExile = if (exileChoices.isNotEmpty()) {
            exileChoices.take(count)
        } else {
            // Auto-selection has to respect the same-zone constraint, or an engine-direct payment
            // could pick a combination the player could not have chosen.
            val autoPool = if (atom.singleZone) {
                byOwner.values.firstOrNull { it.size >= count } ?: emptyList()
            } else {
                byOwner.values.flatten()
            }
            // "With different names": one object per name.
            val distinctPool = if (atom.distinctNames) {
                autoPool.distinctBy { state.getEntity(it)?.get<CardComponent>()?.name }
            } else autoPool
            distinctPool.take(count)
        }
        if (atom.distinctNames && !CostPaymentService.allDistinctNames(state, toExile)) {
            return CostPaymentResult.failure("The exiled ${fromZone.name.lowercase()} objects must have different names")
        }

        if (toExile.size < count) {
            return CostPaymentResult.failure("Not enough cards in ${fromZone.name.lowercase()} to exile")
        }

        // Every chosen card must actually be in the pool, and — for "a single graveyard" — they
        // must all be in the *same* player's copy of it. A GameAction is client-supplied, so both
        // halves are validated here rather than trusted.
        val ownerOf = mutableMapOf<EntityId, EntityId>()
        for (cardId in toExile) {
            val owner = byOwner.entries.firstOrNull { (_, cards) -> cardId in cards }?.key
                ?: return CostPaymentResult.failure("Chosen card is not in a legal ${fromZone.name.lowercase()}")
            ownerOf[cardId] = owner
        }
        if (atom.singleZone && ownerOf.values.distinct().size > 1) {
            return CostPaymentResult.failure(
                "All ${count} cards must come from a single ${fromZone.name.lowercase()}"
            )
        }

        var newState = state
        val events = mutableListOf<GameEvent>()

        val lookBack = if (fromZone == Zone.BATTLEFIELD) zones.freezeLookBack(state, toExile) else emptyMap()
        for (cardId in toExile) {
            val owner = ownerOf.getValue(cardId)
            if (fromZone == Zone.STACK) {
                // Exiled the way "exile target spell" exiles one: off the stack, not countered,
                // so it never resolves; a spell's cast-time rider (bestow, prototype) ends with it.
                val exiled = spellCounterer.exileSpell(newState, cardId, makePlotted = false)
                exiled.error?.let { return CostPaymentResult.failure(it) }
                newState = exiled.state
                events.addAll(exiled.events)
                continue
            }
            if (fromZone == Zone.BATTLEFIELD || !atom.exiles) {
                // A permanent leaving the battlefield is a full zone transition (CR 400.7): its
                // counters and Auras fall off, a copy reverts, and the departure carries the
                // last-known snapshot the resolving ability reads "the exiled creature" from.
                // A processor cost's card goes to its owner's graveyard the same way, so a
                // graveyard replacement (Rest in Peace) still applies to it.
                val transition = zones.moveToZone(newState, cardId, atom.destination, ZoneEntryOptions(lookBackGrants = lookBack[cardId]))
                newState = transition.state
                events.addAll(transition.events)
                continue
            }
            val cardName = newState.getEntity(cardId)?.get<CardComponent>()?.name ?: "Card"
            newState = newState.removeFromZone(ZoneKey(owner, fromZone), cardId)
            val oldObjectRef = newState.objectRef(cardId)
            newState = newState.addToZone(ZoneKey(owner, Zone.EXILE), cardId)
            events.add(
                ZoneChangeEvent(
                    entityId = cardId,
                    entityName = cardName,
                    fromZone = fromZone,
                    toZone = Zone.EXILE,
                    ownerId = owner,
                    oldObject = oldObjectRef,
                    newObject = newState.objectRef(cardId)
                )
            )
        }

        return CostPaymentResult.success(newState, manaPool, events)
    }

    /**
     * Find the combined BF+GY pool of legal Craft materials (CR 702.167a-b):
     * permanents the activator controls **and** cards in their graveyard that match [filter].
     * The source permanent itself is never a valid material — it's exiled separately by the
     * paired self-exile clause.
     */
    private fun findCraftMaterialCandidates(
        state: GameState,
        controllerId: EntityId,
        filter: GameObjectFilter,
        sourceId: EntityId
    ): List<EntityId> {
        val battlefield = findMatchingPermanentsUnified(state, controllerId, filter)
            .filter { it != sourceId }
        val graveyardCards = findMatchingCardsUnified(
            state, state.getZone(ZoneKey(controllerId, Zone.GRAVEYARD)), filter, controllerId
        )
        return battlefield + graveyardCards
    }

    /**
     * Edge predicate for heterogeneous Craft slot matching (CR 702.167): may [materialId] fill a
     * slot whose material filter is [slotFilter]? Uses the same projected-state matcher as the
     * unified candidate gathering, so a battlefield permanent's projected subtypes/type line are
     * honored while a graveyard card falls back to its printed characteristics.
     */
    private fun craftMaterialMatchesSlot(
        state: GameState,
        controllerId: EntityId,
        materialId: EntityId,
        slotFilter: GameObjectFilter
    ): Boolean = predicateEvaluator.matches(
        state, state.projectedState, materialId, slotFilter, PredicateContext(controllerId = controllerId)
    )

    private fun payCraftCost(
        state: GameState,
        cost: AbilityCost.Craft,
        sourceId: EntityId,
        controllerId: EntityId,
        manaPool: ManaPool,
        choices: CostPaymentChoices
    ): CostPaymentResult {
        val candidates = findCraftMaterialCandidates(state, controllerId, cost.filter, sourceId).toSet()
        // Materials are a player choice (CR 702.167a-b): the activator picks which permanents
        // and/or graveyard cards to exile. No silent auto-pick — callers must supply the
        // chosen IDs via CostPaymentChoices.exileChoices (web client routes them through the
        // CraftMaterialOverlay; game-server callers populate the field directly).
        val chosen = choices.exileChoices
        if (chosen.isEmpty()) {
            return CostPaymentResult.failure(
                "Craft requires the activator to choose at least ${cost.minCount} " +
                    "${cost.filter.description}(s) to exile via costPayment.exiledCards"
            )
        }
        if (chosen.size < cost.minCount) {
            return CostPaymentResult.failure(
                "Craft requires at least ${cost.minCount} ${cost.filter.description}(s) to exile"
            )
        }
        val maxCount = cost.maxCount
        if (maxCount != null && chosen.size > maxCount) {
            // Exact-count crafts ("Craft with artifact") exile exactly maxCount materials —
            // costs are paid exactly as written (CR 118.8), no over-payment.
            return CostPaymentResult.failure(
                "Craft accepts at most $maxCount ${cost.filter.description}(s) to exile"
            )
        }
        if (chosen.any { it !in candidates }) {
            return CostPaymentResult.failure("Craft material is not a legal candidate")
        }
        if (chosen.contains(sourceId)) {
            return CostPaymentResult.failure("Craft material cannot include the source permanent")
        }
        if (cost.sharedCardType && com.wingedsheep.engine.handlers.costs.CraftSlotMatching
                .sharedTypes(state, chosen, chosen.size).isEmpty()) {
            return CostPaymentResult.failure("Craft materials must share a card type")
        }
        // Heterogeneous per-slot craft (Throne of the Grim Captain): the chosen set must admit a
        // matching that fills every slot with a distinct material (CR 702.167). min == max ==
        // slots.size is already enforced above, so a full matching here uses each chosen material
        // exactly once. Rejects e.g. four Vampires for a Dinosaur/Merfolk/Pirate/Vampire craft.
        if (cost.slots.isNotEmpty() &&
            !com.wingedsheep.engine.handlers.costs.CraftSlotMatching.canSatisfyAllSlots(
                cost.slots, chosen.toList()
            ) { materialId, slotFilter -> craftMaterialMatchesSlot(state, controllerId, materialId, slotFilter) }
        ) {
            return CostPaymentResult.failure(
                "Chosen Craft materials cannot fill each of the required material slots"
            )
        }

        var newState = state
        val events = mutableListOf<GameEvent>()

        // 1. Exile each chosen material from its zone via the standard zone-transition pipeline
        //    (LTB triggers, attachment cleanup, last-known info — all handled there). Flag the move
        //    as a craft-material exile so a SELF "exiled from the battlefield while you're activating
        //    a craft ability" trigger (Market Gnome) fires on materials that left the battlefield.
        val transition = zones.moveToZoneBatch(
            newState, chosen, Zone.EXILE,
            options = com.wingedsheep.engine.handlers.effects.ZoneEntryOptions(craftMaterial = true)
        )
        newState = transition.state
        events.addAll(transition.events)

        // 2. Exile the source itself. The Craft resolution effect will lift it back to the
        //    battlefield as its back face; the materials remain in exile so the back face's
        //    CDA can keep reading their power.
        val selfTransition = zones.moveToZone(
            newState, sourceId, Zone.EXILE
        )
        newState = selfTransition.state
        events.addAll(selfTransition.events)

        // 3. Record the materials on the source's CraftedFromExiledComponent so the resolution
        //    effect can re-attach the component on battlefield re-entry (it's stripped on
        //    every battlefield entry by applyBattlefieldEntry per Rule 400.7).
        newState = newState.updateEntity(sourceId) { c ->
            c.with(CraftedFromExiledComponent(chosen))
        }

        return CostPaymentResult.success(newState, manaPool, events)
    }

    // Helper functions

    /**
     * Battlefield permanents [controllerId] controls that match [filter].
     *
     * [sourceId] is the permanent the cost belongs to. Passing it lets a **source-relative** filter
     * resolve against that source instead of being source-blind — `…attachedToSource()`
     * ("Sacrifice an Equipment attached to Ronin", "Sacrifice an Aura attached to this creature")
     * is `StatePredicate.IsAttachedToSource`, which is unconditionally false without a source in
     * the [PredicateContext]. Note the opposite direction for *negated* source-relative predicates
     * (`notAttachedToSource()`, `CardPredicate.NotOfSourceChosenType`): those match everything
     * without a source, so supplying one narrows the pool. Null keeps the old source-blind
     * behaviour for callers that genuinely have no source permanent.
     */
    /**
     * The permanents a [CostAtom.ReturnToHand] may be paid with — the payer's own by default, the
     * whole battlefield when the atom's `youControl` axis is off (Drake Familiar's ruling). One
     * helper so affordability and payment validation can't drift apart.
     */
    private fun findBounceCandidatesUnified(
        state: GameState,
        controllerId: EntityId,
        atom: CostAtom.ReturnToHand,
        sourceId: EntityId? = null
    ): List<EntityId> {
        if (atom.youControl) return findMatchingPermanentsUnified(state, controllerId, atom.filter, sourceId)
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        val projected = state.projectedState
        return state.getBattlefield().filter { entityId ->
            predicateEvaluator.matches(state, projected, entityId, atom.filter, context)
        }
    }

    /** Every permanent [controllerId] controls that a [CostAtom.SacrificeAll] would sacrifice. */
    internal fun sacrificeAllCandidates(
        state: GameState,
        atom: CostAtom.SacrificeAll,
        controllerId: EntityId,
        sourceId: EntityId? = null
    ): List<EntityId> =
        findMatchingCardsUnified(state, state.controlledBattlefield(controllerId), atom.filter, controllerId, sourceId)

    /**
     * The permanents [controllerId] controls that a sacrifice cost over [filter] may take: the
     * filter's matches, less those no cost may sacrifice ([SacrificeCostLegality]). Shared by
     * activation affordability and the spell-side sacrifice cost so the two pools can't disagree.
     */
    internal fun findSacrificeCostCandidates(
        state: GameState,
        controllerId: EntityId,
        filter: GameObjectFilter,
        sourceId: EntityId? = null
    ): List<EntityId> =
        SacrificeCostLegality.sacrificeableForCost(state, findMatchingPermanentsUnified(state, controllerId, filter, sourceId))

    /** One [SacrificeCostAssignment.Group] per sacrifice atom in [cost] — [SacrificeCostAssignment.groups]. */
    internal fun sacrificeAtomGroups(
        state: GameState,
        cost: AbilityCost,
        controllerId: EntityId,
        sourceId: EntityId?,
    ): List<SacrificeCostAssignment.Group> =
        SacrificeCostAssignment.groups(state, cost, controllerId, sourceId, predicateEvaluator)

    /**
     * Whether [cost]'s sacrifice atoms can all be paid at once with disjoint permanents. Trivially
     * true for zero or one atom (each atom's own count check covers that); for several — "Sacrifice a
     * Swamp and a Forest" — a lone Swamp Forest dual is not enough.
     */
    fun canPaySacrificeAtomsJointly(
        state: GameState,
        cost: AbilityCost,
        sourceId: EntityId?,
        controllerId: EntityId,
    ): Boolean {
        if (!SacrificeCostAssignment.isJoint(cost)) return true
        return SacrificeCostAssignment.hasDisjointAssignment(sacrificeAtomGroups(state, cost, controllerId, sourceId))
    }

    internal fun findMatchingPermanentsUnified(
        state: GameState,
        controllerId: EntityId,
        filter: GameObjectFilter,
        sourceId: EntityId? = null
    ): List<EntityId> {
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        val projected = state.projectedState
        return state.controlledBattlefield(controllerId).filter { entityId ->
            predicateEvaluator.matches(state, projected, entityId, filter, context)
        }
    }

    /**
     * The permanents [controllerId] may turn to pay [atom]: untapped matches for a tap cost,
     * tapped ones for the untap mirror ([CostAtom.TapPermanents.untaps], Halo Fountain). One
     * definition shared by affordability and the activation enumerator so the two can't disagree.
     */
    internal fun findTapCostCandidates(
        state: GameState,
        controllerId: EntityId,
        atom: CostAtom.TapPermanents,
        sourceId: EntityId? = null
    ): List<EntityId> {
        if (!atom.untaps) return findUntappedMatchingPermanentsUnified(state, controllerId, atom.filter, sourceId)
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        val projected = state.projectedState
        val pool = if (atom.opponentControlled) state.getBattlefield() else state.controlledBattlefield(controllerId)
        return pool.filter { entityId ->
            state.getEntity(entityId)?.has<TappedComponent>() == true &&
                canBecomeUntappedForCost(state, entityId) &&
                predicateEvaluator.matches(state, projected, entityId, atom.filter, context)
        }
    }

    /**
     * A permanent under "can't become untapped" (Blossombind) can't be untapped to pay a cost —
     * CR 118.3, a cost can't be paid without the means to pay it. A stun counter is different: it
     * replaces the untap (CR 122.1d), so the permanent is a legal choice and the counter is spent.
     */
    private fun canBecomeUntappedForCost(state: GameState, entityId: EntityId): Boolean =
        !state.projectedState.hasKeyword(entityId, AbilityFlag.CANT_BECOME_UNTAPPED)

    // `internal` (not private) so the TapXPermanents cost-choice pause in ActivateAbilityHandler
    // can offer the same untapped-permanent candidate set used to enumerate the tap cost. Keeps
    // the pause and the rest of the cost machinery reading one definition of "tappable here".
    internal fun findUntappedMatchingPermanentsUnified(
        state: GameState,
        controllerId: EntityId,
        filter: GameObjectFilter,
        sourceId: EntityId? = null
    ): List<EntityId> {
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId)
        val projected = state.projectedState
        return state.controlledBattlefield(controllerId).filter { entityId ->
            state.canTapForCost(entityId) &&
                predicateEvaluator.matches(state, projected, entityId, filter, context)
        }
    }

    // `internal` (not private) so the activated-ability cost-choice pause in
    /**
     * The cards [controllerId] may exile to pay [atom], keyed by the owner whose copy of the zone
     * holds them — everyone for "from a graveyard" (Night Soil), the payer alone otherwise. The one
     * candidate rule for [CostAtom.ExileFrom], shared by affordability, the activation-time pause in
     * `ActivateAbilityHandler`, and payment validation, so the three can never disagree.
     *
     * [sourceId] is the permanent or card whose ability is being paid for; with
     * [CostAtom.ExileFrom.excludeSelf] it is left out of the pool — "exile **another** creature card
     * from your graveyard" (Gallia, Tragic Host) can't be paid with the card activating from there.
     * Null for a spell's additional cost, which has no source to exclude.
     */
    internal fun exileCandidatesByOwner(
        state: GameState,
        atom: CostAtom.ExileFrom,
        controllerId: EntityId,
        sourceId: EntityId?,
        // Leave X open while enumerating actions, then bind it in the picker and at payment.
        xValue: Int? = null,
    ): Map<EntityId, List<EntityId>> {
        val owners = if (atom.anyPlayersZone) state.turnOrder else listOf(controllerId)
        val excluded = sourceId.takeIf { atom.excludeSelf }
        // "Exile a spell you control": the one stack, narrowed to the payer's spells.
        if (atom.zone == Zone.STACK) {
            return mapOf(
                controllerId to findMatchingCardsUnified(state, state.spellsControlledBy(controllerId), atom.filter, controllerId, sourceId, xValue)
                    .filter { it != excluded }
            )
        }
        return owners.associateWith { owner ->
            // Battlefield zone keys need not follow a change of control.
            val pool = if (atom.zone == Zone.BATTLEFIELD) state.projectedState.getBattlefieldControlledBy(owner)
                else state.getZone(ZoneKey(owner, atom.zone))
            val matching = findMatchingCardsUnified(state, pool, atom.filter, controllerId, sourceId, xValue)
                .filter { it != excluded }
            // Graveyards store the most recent object last. Apply the same rule to
            // automatic payment and validation of client-supplied exile choices.
            if (atom.topOnly) matching.takeLast(atom.count) else matching
        }
    }

    // ActivateAbilityHandler can offer exactly the candidate set this matcher accepts at payment
    // time — see exileCardsFromGraveyard above. Keeps the pause and payment in lockstep instead
    // of re-deriving the filter match in two places.
    /**
     * The hand cards an [AbilityCost.DiscardX] cost may discard: [controllerId]'s hand cards
     * matching the cost's filter, never the ability's own source (a card can't pay for itself
     * while it is the thing being activated).
     */
    internal fun discardXCandidates(
        state: GameState,
        controllerId: EntityId,
        sourceId: EntityId,
        cost: AbilityCost.DiscardX
    ): List<EntityId> = com.wingedsheep.engine.mechanics.cost.CostDefinedX
        .discardCandidates(state, controllerId, sourceId, cost, predicateEvaluator)

    internal fun findMatchingCardsUnified(
        state: GameState,
        cardIds: List<EntityId>,
        filter: GameObjectFilter,
        controllerId: EntityId,
        /** Source permanent of the cost, so source-relative filters resolve. See
         *  [findMatchingPermanentsUnified]. */
        sourceId: EntityId? = null,
        xValue: Int? = null,
    ): List<EntityId> {
        val context = PredicateContext(controllerId = controllerId, sourceId = sourceId, xValue = xValue)
        val projected = state.projectedState
        return cardIds.filter { cardId ->
            predicateEvaluator.matches(state, projected, cardId, filter, context)
        }
    }

    /**
     * Extract the effective count from a [DynamicAmount] in a cost atom.
     * For [DynamicAmount.Fixed], returns the fixed value.
     * For [DynamicAmount.XValue], returns [CostPaymentChoices.xValue] (or 0 when no choices).
     * Scaffolds for other dynamic variants (returns 0 — caller handles zero as "not required").
     */
    private fun getAtomCount(amount: DynamicAmount, choices: CostPaymentChoices? = null): Int = when (amount) {
        is DynamicAmount.Fixed -> amount.amount
        is DynamicAmount.XValue -> choices?.xValue ?: 0
        else -> 0
    }
}

/**
 * Result of paying a cost.
 */
data class CostPaymentResult(
    val success: Boolean,
    val newState: GameState?,
    val newManaPool: ManaPool?,
    val error: String?,
    val events: List<GameEvent> = emptyList()
) {
    companion object {
        fun success(state: GameState, manaPool: ManaPool, events: List<GameEvent> = emptyList()) =
            CostPaymentResult(true, state, manaPool, null, events)

        fun failure(error: String) =
            CostPaymentResult(false, null, null, error)
    }
}

/**
 * Player choices for paying costs.
 */
data class CostPaymentChoices(
    val targets: List<ChosenTarget> = emptyList(),
    val sacrificeChoices: List<EntityId> = emptyList(),
    val discardChoices: List<EntityId> = emptyList(),
    /** Cards chosen for a [CostAtom.PutOnLibrary] cost, in placement order. */
    val putOnLibraryChoices: List<EntityId> = emptyList(),
    /** Hand cards chosen for a [CostAtom.RevealFromHand] cost. Mirrors `AdditionalCostPayment.revealedCards`. */
    val revealChoices: List<EntityId> = emptyList(),
    val exileChoices: List<EntityId> = emptyList(),
    /**
     * Permanents chosen for a [CostAtom.VariablePermanents] variable-count cost, kept apart from
     * [exileChoices] / [sacrificeChoices] so an ability carrying both a fixed and a variable
     * permanent cost stays unambiguous. Mirrors `AdditionalCostPayment.variableCostPermanents`,
     * including its `null` = "not chosen" vs empty = "chose none".
     */
    val variablePermanentChoices: List<EntityId>? = null,
    val tapChoices: List<EntityId> = emptyList(),
    val bounceChoices: List<EntityId> = emptyList(),
    val xValue: Int = 0,
    /**
     * Per-entity counter removals with explicit counter type.
     * Each entry carries the entity, the counter type name, and the count to remove.
     */
    val distributedCounterRemovals: List<DistributedCounterRemoval> = emptyList(),
    val blightChoices: List<EntityId> = emptyList(),
    /**
     * The permanent that granted the activated ability being paid for, when the
     * ability comes from a static grant (e.g., GrantActivatedAbility scoped to the attached creature).
     * Read by the executor for [AbilityCost.ExileGrantingPermanent].
     */
    val granterId: EntityId? = null,
    /**
     * The count a [CostAtom.Mill] cost mills when the payer chose the order of their mill
     * replacements (CR 616.1); `null` when no order mattered. Mirrors `AdditionalCostPayment.millCount`.
     */
    val millCount: Int? = null
)

/**
 * [sourceId]'s printed mana cost as [AbilityCost.OwnManaCost] prices it, or `null` when the object
 * has no mana cost (CR 202.1b: a land, or a card printed without one) — an unpayable cost
 * (CR 118.6). A printed {0} keeps its generic-zero symbol, so it stays payable; an {X} in it is 0
 * (CR 107.3h).
 */
internal fun ownManaCostOrNull(state: GameState, sourceId: EntityId): com.wingedsheep.sdk.core.ManaCost? =
    state.getEntity(sourceId)?.get<CardComponent>()?.manaCost?.takeIf { it.symbols.isNotEmpty() }?.withXAs(0)

/**
 * [sourceId]'s mana value as generic mana, as [AbilityCost.OwnManaValue] prices it — {0} for an
 * object with no mana cost (CR 202.3a: its mana value is 0). On the battlefield an {X} counts as 0
 * (CR 202.3e), which [com.wingedsheep.engine.mechanics.ManaValues] already applies off the stack.
 */
internal fun ownManaValueCost(state: GameState, sourceId: EntityId): com.wingedsheep.sdk.core.ManaCost =
    com.wingedsheep.sdk.core.ManaCost.parse("{${com.wingedsheep.engine.mechanics.ManaValues.of(state, sourceId)}}")
