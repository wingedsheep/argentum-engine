package com.wingedsheep.engine.mechanics.cost.spell

import com.wingedsheep.engine.core.AdditionalCostSelectionKind
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.tap
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.actions.spell.altAllows
import com.wingedsheep.engine.handlers.costs.ChoiceCostResolver
import com.wingedsheep.engine.handlers.costs.ForageCostResolver
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent
import com.wingedsheep.engine.state.components.stack.captureEntitySnapshots
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.CardCostAction
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction

/*
 * Kinds for the casting-context-specific [AdditionalCost] subtypes — the costs that mean something
 * only while a spell is being cast.
 */

/** Life the caster can pay, and the CR 119.4 rejection when they can't. */
private fun rejectUnaffordableLife(check: SpellCostCheck, required: Int, message: () -> String): String? {
    // CR 119.4 — you can't pay life unless you have at least that much (CR 810.9a — team's shared
    // total); CR 119.8 — nor at all while you can't lose life.
    return if (!check.state.canPayLife(check.playerId, required, LifePaymentPurpose.CAST_SPELL)) message() else null
}

/**
 * Puts [amount] -1/-1 counters on [targetId] as a blight payment, with the first-counter-this-turn
 * record and the counters-added event.
 */
private fun blight(ledger: SpellCostLedger, targetId: EntityId, rawAmount: Int) {
    val targetContainer = ledger.state.getEntity(targetId) ?: return
    // Counters put on as a cost are still a counter placement: the placement replacements apply,
    // except Doubling Season-style "if an effect would put" ones (a cost isn't an effect).
    val amount = com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils.applyCounterPlacementModifiers(
        ledger.state, targetId, CounterType.MINUS_ONE_MINUS_ONE, rawAmount, placerId = ledger.playerId,
        predicateEvaluator = ledger.zones.predicateEvaluator, byEffect = false
    )
    if (amount <= 0) return
    val counters = targetContainer.get<CountersComponent>() ?: CountersComponent()
    val firstThisTurn = DamageUtils.isFirstCounterThisTurn(ledger.state, targetId)
    val firstOfTypeThisTurn =
        DamageUtils.isFirstCounterOfTypeThisTurn(ledger.state, targetId, CounterType.MINUS_ONE_MINUS_ONE)
    ledger.state = ledger.state.updateEntity(targetId) { c ->
        c.with(counters.withAdded(CounterType.MINUS_ONE_MINUS_ONE, amount))
    }
    ledger.state = DamageUtils.markCounterPlacedOnCreature(
        ledger.state, ledger.playerId, targetId, CounterType.MINUS_ONE_MINUS_ONE
    )
    ledger.events.add(CountersAddedEvent(
        entityId = targetId,
        counterType = CounterType.MINUS_ONE_MINUS_ONE,
        amount = amount,
        entityName = targetContainer.get<CardComponent>()?.name ?: "Creature",
        firstThisTurn = firstThisTurn,
        firstOfTypeThisTurn = firstOfTypeThisTurn,
        placedBy = ledger.playerId
    ))
}

/** The creature a blight payment names must be a creature you control that can take counters. */
private fun validateBlightTarget(check: SpellCostCheck, targetId: EntityId): String? {
    val state = check.state
    val projected = state.projectedState
    val container = state.getEntity(targetId)
        ?: return "Blight target not found: $targetId"
    container.get<CardComponent>()
        ?: return "Blight target is not a card: $targetId"
    if (projected.getController(targetId) != check.playerId) {
        return "You can only blight creatures you control"
    }
    if (targetId !in state.getBattlefield()) {
        return "Blight target is not on the battlefield: $targetId"
    }
    if (!projected.isCreature(targetId)) {
        return "Blight target must be a creature"
    }
    if (!projected.canReceiveCounters(targetId, CounterType.MINUS_ONE_MINUS_ONE)) {
        return "Blight target can't have counters put on it"
    }
    return null
}

/** Creatures [EntityId] controls that can take -1/-1 counters — the blight pool. */
private fun blightableCreatures(env: SpellCostEnumeration): List<EntityId> {
    val projected = env.state.projectedState
    return projected.getBattlefieldControlledBy(env.playerId)
        .filter { projected.isCreature(it) && projected.canReceiveCounters(it, CounterType.MINUS_ONE_MINUS_ONE) }
}

/**
 * "This spell costs 3 life more to cast for each target" (Phyrexian Purge). Always payable at
 * enumeration time — a caster with too little life can choose fewer (or zero, when the requirement
 * is optional) targets; the amount is computed from the chosen targets at cast time.
 */
internal object PayLifePerTargetCostKind : SpellCostKind<AdditionalCost.PayLifePerTarget> {
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.PayLifePerTarget, costHandler: CostHandler) = true

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.PayLifePerTarget): String? {
        val required = lifeToPay(check, cost)
        return rejectUnaffordableLife(check, required) {
            "Not enough life to pay $required life for ${check.action.targets.size} targets"
        }
    }

    override fun lifeToPay(check: SpellCostCheck, cost: AdditionalCost.PayLifePerTarget) =
        cost.amountPerTarget * check.action.targets.size
}

/** Whether the card being cast prints an `{X}` in its mana cost, whose X its other costs then share (CR 107.3i). */
private fun manaCostHasX(state: GameState, cardId: EntityId) =
    state.getEntity(cardId)?.get<CardComponent>()?.manaCost?.hasX == true

/**
 * "As an additional cost to cast this spell, pay X life." With no `{X}` in the mana cost, X is the
 * life the payment names, asked for by this cost's own picker. With one (Bond of Agony), it is the
 * X announced for the mana — asked for once, and paid here from the announcement.
 */
internal object PayXLifeCostKind : SpellCostKind<AdditionalCost.PayXLife> {
    // X = 0 is always legal (default minCount = 0); a higher minCount requires enough life to pay it.
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.PayXLife, costHandler: CostHandler) =
        state.canPayLife(payerId, cost.minCount, LifePaymentPurpose.CAST_SPELL)

    // Surface the cap (current life total) so the client can bound the X slider (0..payXLifeMaxX).
    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.PayXLife, offer: SpellCostOffer): Boolean {
        // The mana cost's `{X}` is this X: the offer already asks for it, so there is nothing more to pick.
        if (manaCostHasX(env.state, env.castCardId)) {
            return env.state.canPayLife(env.playerId, env.reservedLife + offer.lifeRequired + cost.minCount, LifePaymentPurpose.CAST_SPELL)
        }
        // CR 119.8 — a player who can't lose life can pay only X = 0.
        val currentLife = if (env.state.isLifePaymentBlocked(env.playerId, LifePaymentPurpose.CAST_SPELL)) 0 else (env.state.lifeTotal(env.playerId) - env.reservedLife - offer.lifeRequired).coerceAtLeast(0)
        offer.payXLifeCost = cost
        offer.payXLifeMaxX = currentLife
        return currentLife >= cost.minCount
    }

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.PayXLife): String? {
        val amount = lifeToPay(check, cost)
        val named = check.payment?.payXLifeAmount ?: 0
        if (named != 0 && named != amount) return "X must match the amount of life paid"
        if (amount < cost.minCount) {
            return "Pay X life: X must be at least ${cost.minCount} (got $amount)"
        }
        if (amount < 0) {
            return "Pay X life: X cannot be negative"
        }
        if (!check.state.canPayLife(check.playerId, amount, LifePaymentPurpose.CAST_SPELL)) {
            val currentLife = check.state.lifeTotal(check.playerId)
            return "Pay X life: can't pay $amount life (life total $currentLife)"
        }
        return null
    }

    override fun lifeToPay(check: SpellCostCheck, cost: AdditionalCost.PayXLife) =
        (if (manaCostHasX(check.state, check.action.cardId)) check.action.xValue else check.payment?.payXLifeAmount) ?: 0

    override fun announceableX(announcement: SpellCostAnnouncement, cost: AdditionalCost.PayXLife): AnnounceableX {
        val state = announcement.env.state
        val payer = announcement.env.playerId
        val life = if (state.isLifePaymentBlocked(payer, LifePaymentPurpose.CAST_SPELL)) 0
            else state.lifeTotal(payer) - announcement.lifeOwedBeside(cost)
        return AnnounceableX(cost.minCount..life.coerceAtLeast(0))
    }

    // Its picker asks for the life, unless the mana cost's `{X}` is the same X.
    override fun offersX(cost: AdditionalCost.PayXLife, manaHasX: Boolean) = manaHasX

    override fun announceX(cost: AdditionalCost.PayXLife, x: Int, payment: AdditionalCostPayment) = payment.copy(payXLifeAmount = x)
}

/** "Pay life equal to this spell's mana value." */
internal object PayLifeEqualToManaValueCostKind : SpellCostKind<AdditionalCost.PayLifeEqualToManaValueOfSpell> {
    // Affordability is per-cast (it depends on the cast card's mana value), so it is checked at
    // validation, not at this generic gate.
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.PayLifeEqualToManaValueOfSpell, costHandler: CostHandler) = true

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.PayLifeEqualToManaValueOfSpell): String? {
        val required = lifeToPay(check, cost)
        return rejectUnaffordableLife(check, required) { "Not enough life to pay $required life (its mana value)" }
    }

    override fun lifeToPay(check: SpellCostCheck, cost: AdditionalCost.PayLifeEqualToManaValueOfSpell) =
        check.state.getEntity(check.action.cardId)?.get<CardComponent>()?.manaCost?.cmc ?: 0
}

/**
 * "Exile X cards from your graveyard" / "discard X cards" — at least
 * [AdditionalCost.VariableCards.minCount]. The number chosen is the spell's X (CR 107.3a: X in an
 * additional cost is chosen as the spell is cast), so a flashback cost of this shape sets X for a
 * spell whose `{X}` it doesn't pay (Summons of Saruman), and a spell with no `{X}` reads it as its
 * X value (Channeled Force).
 *
 * "Discard X cards" is announced like "sacrifice X creatures": X is chosen with the spell (CR
 * 601.2b) — before targets, so "each of up to X target creatures" (Nahiri's Wrath) is sized by it —
 * and the payment must discard exactly that X. A cast that arrives with picks but no announced X
 * lets the discard define it. A cast an effect makes as it resolves has neither, so the handler asks
 * for X within [announceableX], then for the cards.
 *
 * "Discard X cards *at random*" (Devastating Dreams) announces X the same way, but the caster picks
 * nothing: no picker is offered and the engine draws the cards after the mana is paid (CR 601.2h).
 * With no picks to define it, an unannounced X is 0.
 */
internal object VariableCardsCostKind : SpellCostKind<AdditionalCost.VariableCards> {
    private val AdditionalCost.VariableCards.verb get() = if (action == CardCostAction.DISCARD) "discard" else "exile"

    override fun announceableX(announcement: SpellCostAnnouncement, cost: AdditionalCost.VariableCards) =
        AnnounceableX(cost.minCount..announcement.spare(cost, candidates(announcement.env, cost)))

    // An exile whose number isn't also the mana cost's `{X}` says what X is by its picker.
    override fun offersX(cost: AdditionalCost.VariableCards, manaHasX: Boolean) = cost.action == CardCostAction.DISCARD || manaHasX

    override fun selection(announcement: SpellCostAnnouncement, cost: AdditionalCost.VariableCards): SpellCostSelection? {
        val count = maxOf(announcement.action.xValue ?: 0, cost.minCount)
        return when {
            cost.random -> null
            cost.action == CardCostAction.DISCARD -> discardSelection(announcement, count, cost.filter)
            // A submitted cast's picks define its X, which `validate` has already checked.
            !announcement.action.askCostLeg -> null
            else -> SpellCostSelection(
                AdditionalCostSelectionKind.EXILE, count, announcement.unspent(candidates(announcement.env, cost)),
                SpellCostSelection.prompt(count, "exile"),
                hiddenPoolSize = if (cost.fromZone != CostZone.HAND) null
                    else announcement.unspent(announcement.env.state.getHand(announcement.env.playerId)).size,
            )
        }
    }

    /**
     * The X an "exile X cards" cost must match: the one paid for in the spell's own `{X}` (Skeletal
     * Scrying). Null when the exile defines X itself, as in a flashback cost of this shape.
     */
    private fun exileX(action: CastSpell, state: GameState): Int? = when {
        action.useAlternativeCost && action.altAllows(AlternativeCostType.FLASHBACK) -> action.xValue
        manaCostHasX(state, action.cardId) -> action.xValue ?: 0
        else -> null
    }

    // `canPay` has no cast in hand and can't exclude the card being cast; `enumerate` does.
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.VariableCards, costHandler: CostHandler): Boolean {
        val zone = ZoneKey(payerId, cost.fromZone.toZone())
        return costHandler.findMatchingCardsUnified(state, state.getZone(zone), cost.filter, payerId).size >= cost.minCount
    }

    // The card being cast is on the stack before its costs are paid (CR 601.2a), so a flashback
    // spell is never part of its own exile pool, nor a spell cast from hand part of its discard pool.
    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.VariableCards, offer: SpellCostOffer): Boolean {
        val pool = candidates(env, cost)
        if (cost.random) return pool.size >= cost.minCount
        when (cost.action) {
            CardCostAction.EXILE -> {
                offer.exileTargets = pool
                offer.exileMinCount = cost.minCount
                offer.exileCountIsX = manaCostHasX(env.state, env.castCardId)
            }
            CardCostAction.DISCARD -> {
                offer.discardTargets = pool
                offer.discardCount = cost.minCount
                offer.discardMaxCount = pool.size
                offer.discardCountIsX = true
                offer.discardDescription = cost.description
            }
        }
        return pool.size >= cost.minCount
    }

    // Presented on its own when it rides an alternative cost (flashback's bundled cost).
    override fun candidates(env: SpellCostEnumeration, cost: AdditionalCost.VariableCards) = when (cost.action) {
        CardCostAction.EXILE -> env.costUtils.findExileTargets(
            env.state, env.playerId, cost.filter, cost.fromZone.toZone(), excludeSelfId = env.castCardId,
        )
        CardCostAction.DISCARD -> handCandidates(env, cost.filter)
    }

    override fun canPayFrom(env: SpellCostEnumeration, cost: AdditionalCost.VariableCards, candidates: List<EntityId>) =
        candidates.size >= cost.minCount

    override fun present(
        env: SpellCostEnumeration,
        cost: AdditionalCost.VariableCards,
        candidates: List<EntityId>,
    ): Pair<String, AdditionalCostData>? {
        if (cost.random || candidates.isEmpty()) return null
        if (cost.action == CardCostAction.DISCARD) {
            return "Discard" to AdditionalCostData(
                description = cost.description,
                costType = "DiscardCard",
                validDiscardTargets = candidates,
                discardCount = cost.minCount,
                discardMaxCount = candidates.size,
                countIsX = true,
            )
        }
        val costType = when (cost.fromZone) {
            CostZone.GRAVEYARD -> "ExileFromGraveyard"
            CostZone.HAND -> "ExileFromHand"
            else -> return null
        }
        return "Exile from ${cost.fromZone.description}" to AdditionalCostData(
            description = cost.description,
            costType = costType,
            validExileTargets = candidates,
            exileMinCount = cost.minCount,
            exileMaxCount = candidates.size,
        )
    }

    private fun chosen(cost: AdditionalCost.VariableCards, payment: AdditionalCostPayment?): List<EntityId> =
        when (cost.action) {
            CardCostAction.EXILE -> payment?.exiledCards
            CardCostAction.DISCARD -> payment?.discardedCards
        } ?: emptyList()

    override fun selectionSupplied(cost: AdditionalCost.VariableCards, payment: AdditionalCostPayment) =
        !cost.random && chosen(cost, payment).isNotEmpty()

    override fun paysUnprompted(cost: AdditionalCost.VariableCards) = cost.random

    override fun payAfterMana(cost: AdditionalCost.VariableCards) = cost.random

    override fun draws(cost: AdditionalCost.VariableCards): List<Draw> = when {
        cost.random -> RANDOM_DISCARD_DRAWS
        cost.action == CardCostAction.DISCARD -> listOf(mapOf(PaymentChannel.DISCARDED to null))
        else -> listOf(mapOf(PaymentChannel.EXILED to null))
    }

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.VariableCards): String? {
        val state = check.state
        if (cost.random) {
            val x = check.action.xValue ?: 0
            return if (x < cost.minCount) "You must discard at least ${cost.minCount} card(s) to cast this spell"
                else validateRandomDiscard(check, x, cost.filter)
        }
        val picks = chosen(cost, check.payment)
        // "Discard X cards": exactly the announced X (CR 601.2b), which may be 0.
        val announcedX = check.action.xValue
        if (cost.action == CardCostAction.DISCARD && announcedX != null && picks.size != announcedX) {
            return "You must discard exactly $announcedX card(s) to cast this spell (X = $announcedX)"
        }
        if (cost.action == CardCostAction.EXILE) {
            val x = exileX(check.action, state)
            if (x != null && picks.size != x) return "You must exile exactly $x card(s) to cast this spell (X = $x)"
        }
        if (picks.size < cost.minCount) {
            return "You must ${cost.verb} at least ${cost.minCount} ${cost.filter.description}(s) from your ${cost.fromZone.description}"
        }
        val zoneCards = state.getZone(ZoneKey(check.playerId, cost.fromZone.toZone()))
        val context = PredicateContext(controllerId = check.playerId)
        for (cardId in picks) {
            if (cardId == check.action.cardId) {
                return "A spell can't ${cost.verb} itself to pay its own cost"
            }
            if (cardId !in zoneCards) {
                return "Card to ${cost.verb} is not in your ${cost.fromZone.description}"
            }
            if (!check.predicateEvaluator.matches(state, state.projectedState, cardId, cost.filter, context)) {
                val cardName = state.getEntity(cardId)?.get<CardComponent>()?.name ?: "Card"
                return "$cardName doesn't match the required filter: ${cost.filter.description}"
            }
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.VariableCards): String? {
        if (cost.random) {
            val x = ledger.action.xValue ?: 0
            ledger.costDefinedX = x
            return payRandomDiscard(ledger, x, cost.filter)
        }
        val picks = chosen(cost, ledger.payment)
        when (cost.action) {
            CardCostAction.EXILE -> {
                exileFromOwnZone(ledger, picks, cost.fromZone.toZone())
                ledger.exiledAsCostCards.addAll(picks)
                ledger.exiledCardCount = picks.size
            }
            CardCostAction.DISCARD -> discardAsCost(ledger, picks)
        }
        ledger.costDefinedX = picks.size
        return null
    }
}

/**
 * "You may sacrifice / tap / exile from your hand or graveyard any number of …; this spell costs {N}
 * less for each" (Torgaar, Explosive Singularity, the NEO Marches, Gorex). Choosing none is always legal. The discount is
 * part of the total cost (`CastCostTotaller`), priced from the declared picks — [chosen] reads them
 * from the payment channel the action's picker fills.
 */
internal object AnyNumberForCostReductionCostKind : SpellCostKind<AdditionalCost.AnyNumberForCostReduction> {
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.AnyNumberForCostReduction, costHandler: CostHandler) = true

    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.AnyNumberForCostReduction, offer: SpellCostOffer): Boolean {
        offer.reducingCost = cost
        offer.reducingCandidates = candidates(env, cost)
        return true
    }

    override fun candidates(env: SpellCostEnumeration, cost: AdditionalCost.AnyNumberForCostReduction): List<EntityId> =
        when (cost.action) {
            PermanentCostAction.SACRIFICE ->
                env.costUtils.findVariableSacrificeTargets(env.state, env.playerId, cost.filter)
            PermanentCostAction.TAP ->
                env.costUtils.findAbilityTapTargets(env.state, env.playerId, cost.filter)
            // The spell is on its way to the stack (CR 601.2a), so it can't pay for itself.
            PermanentCostAction.EXILE ->
                env.costUtils.findExileTargets(env.state, env.playerId, cost.filter, cost.fromZone.toZone())
                    .filter { it != env.castCardId }
        }

    override fun present(
        env: SpellCostEnumeration, cost: AdditionalCost.AnyNumberForCostReduction, candidates: List<EntityId>,
    ): Pair<String, AdditionalCostData>? =
        data(cost, candidates).takeIf { candidates.isNotEmpty() }?.let { it.description to it }

    /** The objects the caster chose for [cost], from the payment channel its action fills. */
    fun chosen(cost: AdditionalCost.AnyNumberForCostReduction, payment: AdditionalCostPayment?): List<EntityId> =
        when (cost.action) {
            PermanentCostAction.SACRIFICE -> payment?.sacrificedPermanents
            PermanentCostAction.TAP -> payment?.tappedPermanents
            PermanentCostAction.EXILE -> payment?.exiledCards
        } ?: emptyList()

    /**
     * The picker for [cost]: from zero up to every candidate. Its prompt is the choice plus what each
     * pick is worth — "Tap any number of untapped creatures you control — each one makes this spell
     * cost {1} less" — shorter than the printed two sentences, which the cast's card already shows.
     */
    fun data(cost: AdditionalCost.AnyNumberForCostReduction, candidates: List<EntityId>, genericBefore: Int? = null) =
        pickerData(cost, candidates).copy(
            description = "${cost.choice} — each one makes this spell cost {${cost.reductionPerUnit}} less",
            reductionPerPick = cost.reductionPerUnit,
            genericBeforeReduction = genericBefore,
        )

    private fun pickerData(cost: AdditionalCost.AnyNumberForCostReduction, candidates: List<EntityId>) = when (cost.action) {
        PermanentCostAction.SACRIFICE -> AdditionalCostData(
            description = cost.description,
            costType = "SacrificeForCostReduction",
            validSacrificeTargets = candidates,
            sacrificeCount = 0,
        )
        PermanentCostAction.TAP -> AdditionalCostData(
            description = cost.description,
            costType = "TapForCostReduction",
            validTapTargets = candidates,
            tapCount = 0,
        )
        PermanentCostAction.EXILE -> AdditionalCostData(
            description = cost.description,
            costType = if (cost.fromZone == CostZone.GRAVEYARD) "ExileFromGraveyard" else "ExileFromHand",
            validExileTargets = candidates,
            exileMinCount = 0,
            exileMaxCount = candidates.size,
        )
    }

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.AnyNumberForCostReduction): String? {
        val state = check.state
        val projected = state.projectedState
        val picks = chosen(cost, check.payment)
        val context = PredicateContext(controllerId = check.playerId)
        for (id in picks) {
            val card = state.getEntity(id)?.get<CardComponent>() ?: return "Chosen object not found: $id"
            when (cost.action) {
                PermanentCostAction.SACRIFICE, PermanentCostAction.TAP -> {
                    if (id !in state.getBattlefield()) return "${card.name} is not on the battlefield"
                    if (projected.getController(id) != check.playerId) return "You can only choose permanents you control"
                    // CR 701.26a — only an untapped permanent can be tapped.
                    if (cost.action == PermanentCostAction.TAP && state.getEntity(id)?.has<TappedComponent>() == true) {
                        return "${card.name} is already tapped"
                    }
                    if (cost.action == PermanentCostAction.SACRIFICE &&
                        !com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, id)
                    ) {
                        return "${card.name} can't be sacrificed to cast this spell"
                    }
                }
                PermanentCostAction.EXILE -> {
                    if (id == check.action.cardId) return "A spell can't exile itself to pay its own cost"
                    val zone = cost.fromZone.toZone()
                    if (id !in state.getZone(ZoneKey(check.playerId, zone))) {
                        return "${card.name} is not in your ${cost.fromZone.description}"
                    }
                }
            }
            if (!check.predicateEvaluator.matches(state, projected, id, cost.filter, context)) {
                return "${card.name} doesn't match the required filter: ${cost.filter.description}"
            }
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.AnyNumberForCostReduction): String? {
        val picks = chosen(cost, ledger.payment)
        when (cost.action) {
            PermanentCostAction.SACRIFICE -> {
                ledger.sacrificedSnapshots.addAll(ledger.zones.predicateEvaluator.lastKnownInformation(ledger.state, picks))
                ledger.sacrificeEach(picks)
            }
            PermanentCostAction.TAP -> for (permId in picks) {
                val (tappedState, tapEvents) = tap(ledger.state, permId)
                ledger.state = tappedState
                ledger.events.addAll(tapEvents)
                ledger.tappedAsCostPermanents.add(permId)
            }
            PermanentCostAction.EXILE -> {
                ledger.exiledAsCostCards.addAll(picks)
                exileFromOwnZone(ledger, picks, cost.fromZone.toZone())
                // The cards are exiled *with* the spell (CR 607.2q linked abilities) — the permanent it
                // becomes keeps the pile, so "a card exiled with Gorex" reads exactly these.
                if (picks.isNotEmpty()) {
                    ledger.state = ledger.state.updateEntity(ledger.action.cardId) { c ->
                        val existing = c.get<LinkedExileComponent>()?.exiledIds.orEmpty()
                        c.with(LinkedExileComponent(exiledIds = existing + picks))
                    }
                }
            }
        }
        return null
    }
}

/** Forage as an additional cost to cast (Feed the Cycle's forage mode): exile three cards or sacrifice a Food. */
internal object ForageCostKind : SpellCostKind<AdditionalCost.Forage> {
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.Forage, costHandler: CostHandler) =
        ForageCostResolver.canPay(state, payerId)

    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.Forage, offer: SpellCostOffer) =
        ForageCostResolver.canPay(env.state, env.playerId)

    // Three cards from the graveyard, or one Food — what a forage cast's printed costs leave it.
    override fun draws(cost: AdditionalCost.Forage): List<Draw> = listOf(
        mapOf(PaymentChannel.EXILED to ForageCostResolver.EXILE_COUNT),
        mapOf(PaymentChannel.SACRIFICED to 1),
    )

    // A forage cast that arrives with no choice (an engine-direct cast) still forages: [pay] picks a
    // legal payment itself.
    override fun paysUnprompted(cost: AdditionalCost.Forage) = true

    // A submitted choice must be a forage: three other cards from the caster's graveyard, or a Food
    // they control. No choice at all is the engine-direct cast, which [pay] auto-pays.
    override fun validate(check: SpellCostCheck, cost: AdditionalCost.Forage): String? {
        val payment = check.payment ?: return null
        val exiled = payment.exiledCards
        val sacrificed = payment.sacrificedPermanents
        if (exiled.isEmpty() && sacrificed.isEmpty()) return null
        val candidates = ForageCostResolver.candidates(check.state, check.playerId, excludeCardId = check.action.cardId)
        val exiles = exiled.size == ForageCostResolver.EXILE_COUNT && exiled.toSet().size == exiled.size &&
            exiled.all { it in candidates.exileCards }
        val sacrifices = sacrificed.size == 1 && sacrificed.single() in candidates.foods
        return if (exiles || sacrifices) null else "To forage, exile three other cards from your graveyard or sacrifice a Food"
    }

    // Honors the player's mode + card/Food choice, falling back to a legal auto-payment otherwise.
    // The spell being cast (from a graveyard, under Osteomancer Adept) can't be one of the three
    // cards it exiles to pay for itself.
    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.Forage): String? =
        when (val forageResult = ForageCostResolver.pay(
            ledger.zones,
            ledger.state, ledger.playerId,
            exileChoices = ledger.payment.exiledCards,
            sacrificeChoices = ledger.payment.sacrificedPermanents,
            excludeCardId = ledger.action.cardId,
        )) {
            is ForageCostResolver.Result.Success -> {
                ledger.state = forageResult.state
                ledger.events.addAll(forageResult.events)
                null
            }
            is ForageCostResolver.Result.Failure -> forageResult.reason
        }
}

/**
 * "Blight N or pay {M}" — the blight leg puts -1/-1 counters on a creature you control; declining it
 * pays the alternative mana instead.
 */
internal object BlightOrPayCostKind : SpellCostKind<AdditionalCost.BlightOrPay> {
    // Always payable: the caster can always decline the blight leg and pay the mana.
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.BlightOrPay, costHandler: CostHandler) = true

    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.BlightOrPay, offer: SpellCostOffer): Boolean {
        offer.blightOrPayCost = cost
        offer.blightCreatures = blightableCreatures(env)
        return true
    }

    // The caster chose blight if blightTargets is non-empty; otherwise they chose the mana, which is
    // validated with the mana payment.
    override fun validate(check: SpellCostCheck, cost: AdditionalCost.BlightOrPay): String? {
        val blightTargets = check.payment?.blightTargets ?: emptyList()
        return if (blightTargets.isNotEmpty()) validateBlightTarget(check, blightTargets.first()) else null
    }

    // With no blight target the caster took the mana path — already folded into the total cost.
    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.BlightOrPay): String? {
        ledger.payment.blightTargets.firstOrNull()?.let { blight(ledger, it, cost.blightAmount) }
        return null
    }
}

/** "Blight X" — put X -1/-1 counters on a creature you control, X chosen by the caster. */
internal object BlightVariableCostKind : SpellCostKind<AdditionalCost.BlightVariable> {
    // X = 0 is always legal (default minCount = 0); higher minCounts require a creature you control
    // whose toughness >= minCount.
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.BlightVariable, costHandler: CostHandler): Boolean {
        if (cost.minCount <= 0) return true
        val projected = state.projectedState
        return state.getBattlefield().any { permId ->
            projected.getController(permId) == payerId &&
                projected.isCreature(permId) &&
                (projected.getToughness(permId) ?: 0) >= cost.minCount
        }
    }

    // Surface the creature pool + cap so the client can prompt for X and a creature.
    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.BlightVariable, offer: SpellCostOffer): Boolean {
        val projected = env.state.projectedState
        val ownCreatures = blightableCreatures(env)
        val maxToughness = ownCreatures.maxOfOrNull { projected.getToughness(it) ?: 0 } ?: 0
        offer.blightVariableCost = cost
        offer.blightVariableCreatures = ownCreatures
        offer.blightVariableMaxX = maxToughness
        return maxToughness >= cost.minCount
    }

    override fun announceableX(announcement: SpellCostAnnouncement, cost: AdditionalCost.BlightVariable): AnnounceableX {
        val projected = announcement.env.state.projectedState
        val most = blightableCreatures(announcement.env).maxOfOrNull { projected.getToughness(it) ?: 0 } ?: 0
        return AnnounceableX(cost.minCount..most.coerceAtLeast(0))
    }

    // Its picker asks for X beside the creature.
    override fun offersX(cost: AdditionalCost.BlightVariable, manaHasX: Boolean) = false

    override fun announceX(cost: AdditionalCost.BlightVariable, x: Int, payment: AdditionalCostPayment) = payment.copy(blightAmount = x)

    override fun selection(announcement: SpellCostAnnouncement, cost: AdditionalCost.BlightVariable): SpellCostSelection {
        val x = announcement.action.additionalCostPayment?.blightAmount ?: 0
        return SpellCostSelection(
            AdditionalCostSelectionKind.BLIGHT, if (x > 0) 1 else 0, blightableCreatures(announcement.env),
            "Choose a creature you control to blight $x",
        )
    }

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.BlightVariable): String? {
        val projected = check.state.projectedState
        val amount = check.payment?.blightAmount ?: 0
        if (amount < cost.minCount) {
            return "Blight X must be at least ${cost.minCount} (got $amount)"
        }
        if (amount < 0) {
            return "Blight X cannot be negative"
        }
        val maxToughness = check.state.getBattlefield()
            .filter { permId ->
                projected.getController(permId) == check.playerId &&
                    projected.isCreature(permId) &&
                    projected.canReceiveCounters(permId, CounterType.MINUS_ONE_MINUS_ONE)
            }
            .maxOfOrNull { projected.getToughness(it) ?: 0 } ?: 0
        if (amount > maxToughness) {
            return "Blight X ($amount) cannot exceed the greatest toughness among creatures you control ($maxToughness)"
        }
        if (amount > 0) {
            val blightTargets = check.payment?.blightTargets ?: emptyList()
            if (blightTargets.size != 1) {
                return "Blight X must target exactly one creature you control"
            }
            return validateBlightTarget(check, blightTargets.first())
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.BlightVariable): String? {
        val amount = ledger.payment.blightAmount
        if (amount > 0) {
            ledger.payment.blightTargets.firstOrNull()?.let { blight(ledger, it, amount) }
        }
        return null
    }
}

/**
 * "Behold a Dragon" (CR 701.4a) — choose a matching permanent you control or reveal a matching card
 * from your hand. The chosen cards are stored under [AdditionalCost.Behold.storeAs] for a following
 * [AdditionalCost.ExileFromStorage] or the resolving effect.
 */
internal object BeholdCostKind : SpellCostKind<AdditionalCost.Behold> {
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.Behold, costHandler: CostHandler): Boolean {
        val projected = state.projectedState
        val predicateContext = PredicateContext(controllerId = payerId)
        val hasBattlefieldMatch = projected.getBattlefieldControlledBy(payerId).any { permId ->
            costHandler.predicateEvaluator.matches(state, projected, permId, cost.filter, predicateContext)
        }
        val hasHandMatch = state.getHand(payerId).any { cardId ->
            costHandler.predicateEvaluator.matches(state, state.projectedState, cardId, cost.filter, predicateContext)
        }
        return hasBattlefieldMatch || hasHandMatch
    }

    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.Behold, offer: SpellCostOffer): Boolean {
        val allTargets = candidates(env, cost)
        offer.beholdTargets = allTargets
        offer.beholdCount = cost.count
        return allTargets.size >= cost.count
    }

    // Behold spans battlefield (projected — continuous effects matter) *and* hand in one pool; the
    // spell being cast is excluded from its own hand pool.
    override fun candidates(env: SpellCostEnumeration, cost: AdditionalCost.Behold): List<EntityId> {
        val state = env.state
        val projected = state.projectedState
        val predicateContext = PredicateContext(controllerId = env.playerId)
        val evaluator = env.predicateEvaluator
        val battlefieldMatches = projected.getBattlefieldControlledBy(env.playerId).filter { permId ->
            evaluator.matches(state, projected, permId, cost.filter, predicateContext)
        }
        val handMatches = state.getZone(ZoneKey(env.playerId, Zone.HAND))
            .filter { it != env.castCardId }
            .filter { evaluator.matches(state, projected, it, cost.filter, predicateContext) }
        return battlefieldMatches + handMatches
    }

    override fun selectionCount(cost: AdditionalCost.Behold) = cost.count

    override fun present(env: SpellCostEnumeration, cost: AdditionalCost.Behold, candidates: List<EntityId>) =
        "Behold" to AdditionalCostData(
            description = cost.description,
            costType = "Behold",
            validBeholdTargets = candidates,
            beholdCount = cost.count,
        )

    override fun selectionSupplied(cost: AdditionalCost.Behold, payment: AdditionalCostPayment) =
        payment.beheldCards.isNotEmpty()

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.Behold): String? {
        val state = check.state
        val projected = state.projectedState
        val chosen = check.payment?.beheldCards ?: emptyList()
        if (chosen.size < cost.count) {
            return "You must behold ${cost.count} ${cost.filter.description}(s)"
        }
        val handCards = state.getZone(ZoneKey(check.playerId, Zone.HAND))
        val battlefieldCards = state.getBattlefield()
        val context = PredicateContext(controllerId = check.playerId)
        for (cardId in chosen) {
            val inHand = cardId in handCards && cardId != check.action.cardId
            val onBattlefield = cardId in battlefieldCards && projected.getController(cardId) == check.playerId
            if (!inHand && !onBattlefield) {
                return "Beheld card must be a card in your hand or a permanent you control"
            }
            if (!check.predicateEvaluator.matches(state, projected, cardId, cost.filter, context)) {
                val cardName = state.getEntity(cardId)?.get<CardComponent>()?.name ?: "Card"
                return "$cardName doesn't match the required filter: ${cost.filter.description}"
            }
        }
        return null
    }

    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.Behold): String? {
        // Store beheld card IDs in the pipeline for downstream costs/effects
        val chosen = ledger.payment.beheldCards
        ledger.beheldCards.addAll(chosen)
        ledger.costPipelineCollections[cost.storeAs] = chosen

        // Behold reveals the chosen card(s) to all players
        if (chosen.isNotEmpty()) {
            val state = ledger.state
            val cardNames = chosen.mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name }
            val imageUris = chosen.map { id ->
                val defId = state.getEntity(id)?.get<CardComponent>()?.cardDefinitionId
                defId?.let { ledger.cardRegistry.getCard(it)?.metadata?.imageUri }
            }
            val battlefield = state.getBattlefield()
            ledger.events.add(CardsRevealedEvent(
                revealingPlayerId = ledger.playerId,
                cardIds = chosen,
                cardNames = cardNames,
                imageUris = imageUris,
                source = ledger.castCardName,
                // Deliver to the revealing player when the beheld card is on the battlefield
                // (public info) so their client can show the behold pulse. Suppress when revealing
                // from hand — the caster already knows and the reveal overlay would be redundant.
                revealToSelf = chosen.any { it in battlefield }
            ))
        }
        return null
    }
}

/**
 * Exile the cards a preceding cost stored (behold-and-exile). Payability and validation belong to
 * the cost that populated the storage.
 */
internal object ExileFromStorageCostKind : SpellCostKind<AdditionalCost.ExileFromStorage> {
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.ExileFromStorage, costHandler: CostHandler) = true

    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.ExileFromStorage): String? {
        val cardsToExile = ledger.costPipelineCollections[cost.from] ?: emptyList()
        for (cardId in cardsToExile) {
            val cardContainer = ledger.state.getEntity(cardId) ?: continue
            val card = cardContainer.get<CardComponent>() ?: continue

            // Determine source zone (could be battlefield or hand)
            val controllerId = cardContainer.get<ControllerComponent>()?.playerId ?: ledger.playerId
            val ownerId = card.ownerId ?: ledger.playerId
            val sourceZone = if (cardId in ledger.state.getBattlefield()) {
                ZoneKey(controllerId, Zone.BATTLEFIELD)
            } else {
                ZoneKey(ledger.playerId, Zone.HAND)
            }
            val exileZone = ZoneKey(ownerId, Zone.EXILE)

            var state = ledger.state.removeFromZone(sourceZone, cardId)
            val oldObjectRef = state.objectRef(cardId)
            state = state.addToZone(exileZone, cardId)
            // Record the origin zone the way ZoneTransitionService does. This path can exile from the
            // battlefield *or* from hand and (just below) links the result to the spell, so it is the
            // one direct-`addToZone` site that can feed a *linked*-exile pile: without the stamp a
            // later CR 610.3 "return it to its previous zone" would put a hand card onto the
            // battlefield via ToZoneExiledFrom's fallback.
            state = state.updateEntity(cardId) { c -> c.with(ExiledFromZoneComponent(sourceZone.zoneType)) }
            ledger.state = state

            ledger.events.add(ZoneChangeEvent(
                entityId = cardId,
                entityName = card.name,
                fromZone = sourceZone.zoneType,
                toZone = Zone.EXILE,
                ownerId = ownerId,
                oldObject = oldObjectRef,
                newObject = state.objectRef(cardId)
            ))
        }
        // Link exiled cards to the spell entity for leaves-the-battlefield triggers
        if (cost.linkToSource && cardsToExile.isNotEmpty()) {
            ledger.state = ledger.state.updateEntity(ledger.action.cardId) { c ->
                c.with(LinkedExileComponent(exiledIds = cardsToExile))
            }
        }
        return null
    }
}

/**
 * Choose one entity across zones as a cost ("choose a creature card in your graveyard or a creature
 * you control"). Choosing does not change zones.
 */
internal object ChooseEntityCostKind : SpellCostKind<AdditionalCost.ChooseEntity> {
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.ChooseEntity, costHandler: CostHandler) =
        costHandler.findChooseEntityCandidates(state, cost, payerId).isNotEmpty()

    // Search each (zone, filter) pair. Battlefield uses projected state (continuous effects matter);
    // hidden / card zones use base state, mirroring the Behold convention.
    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.ChooseEntity, offer: SpellCostOffer): Boolean {
        val state = env.state
        val projected = state.projectedState
        val predicateContext = PredicateContext(controllerId = env.playerId)
        val evaluator = env.predicateEvaluator
        val allTargets = cost.zoneFilters.flatMap { (zone, filter) ->
            when (zone) {
                Zone.BATTLEFIELD -> projected.getBattlefieldControlledBy(env.playerId)
                    .filter { evaluator.matches(state, projected, it, filter, predicateContext) }
                else -> state.getZone(ZoneKey(env.playerId, zone))
                    .filter { it != env.castCardId } // exclude the spell being cast
                    .filter { evaluator.matches(state, state.projectedState, it, filter, predicateContext) }
            }
        }
        offer.beholdTargets = allTargets
        offer.beholdCount = 1
        return allTargets.isNotEmpty()
    }

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.ChooseEntity): String? {
        val chosen = check.payment?.beheldCards ?: emptyList()
        if (chosen.isEmpty()) {
            return "You must ${cost.description}"
        }
        if (chosen.size > 1) {
            return "You may only choose one entity for: ${cost.description}"
        }
        val entityId = chosen.first()
        if (entityId !in check.costHandler.findChooseEntityCandidates(check.state, cost, check.playerId)) {
            val name = check.state.getEntity(entityId)?.get<CardComponent>()?.name ?: entityId.toString()
            return "$name is not a valid choice for: ${cost.description}"
        }
        return null
    }

    // Record the chosen entity under the shared "chosen-as-additional-cost" storage and in the
    // pipeline under storeAs so the spell effect can reference it. With `captureSnapshot`, freeze a
    // power/toughness/subtype snapshot for battlefield choices so downstream effects can fall back to
    // LKI when the entity leaves between cost-pay and resolution (Rule 113.7a).
    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.ChooseEntity): String? {
        val chosen = ledger.payment.beheldCards
        if (chosen.isNotEmpty()) {
            ledger.beheldCards.addAll(chosen)
            ledger.costPipelineCollections[cost.storeAs] = chosen
            if (cost.captureSnapshot) {
                val battlefieldChosen = chosen.filter { it in ledger.state.getBattlefield() }
                if (battlefieldChosen.isNotEmpty()) {
                    ledger.chosenEntitySnapshots.addAll(
                        captureEntitySnapshots(battlefieldChosen, ledger.state.projectedState, ledger.state)
                    )
                }
            }
        }
        return null
    }
}

/**
 * Cost-vs-cost ("sacrifice a creature or discard a card"). [SpellCosts.reduceAlternatives] replaces
 * it with the option paid before validation and payment, so only the enumeration stages see it.
 */
internal object ChoiceCostKind : SpellCostKind<AdditionalCost.Choice> {
    // Payable if at least one option can be paid.
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.Choice, costHandler: CostHandler) =
        cost.options.any { SpellCosts.canPay(state, it, payerId, costHandler) }

    // Castable only if at least one option is payable. The per-option legal actions are produced in
    // the enumerator's post-processing.
    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.Choice, offer: SpellCostOffer) =
        ChoiceCostResolver.costInfos(env.state, env.playerId, cost, env.costUtils, env.castCardId).isNotEmpty()
}

/**
 * Cost-vs-mana ("sacrifice a creature or pay {3}"). [SpellCosts.reduceAlternatives] replaces it with
 * its leg cost when the caster paid the leg, and drops it otherwise, so validation and payment never
 * see it; the declined leg's mana is priced through its [CostLeg].
 */
internal object OrPayCostKind : SpellCostKind<AdditionalCost.OrPay> {
    // Always payable, because the caster can always decline the non-mana leg and fold the
    // alternative mana into the spell's cost instead. Whether the leg is *available* only decides
    // which cast paths the enumerator offers.
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.OrPay, costHandler: CostHandler) = true

    // Surface the candidates for the leg path, whichever cost it carries.
    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.OrPay, offer: SpellCostOffer): Boolean {
        offer.orPayCost = cost
        offer.orPayTargets = SpellCosts.candidates(env, cost.cost)
        return true
    }
}

/** Several costs paid together (behold-and-exile). Flattened before every stage but affordability. */
internal object CompositeCostKind : SpellCostKind<AdditionalCost.Composite> {
    // All steps must be payable.
    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.Composite, costHandler: CostHandler) =
        cost.steps.all { SpellCosts.canPay(state, it, payerId, costHandler) }
}

/**
 * "Have an opponent gain N life" / "have each other player gain N life" (Invigorate, Reverent
 * Silence) — the non-mana half of a pitch-style alternative cost. A player who can't gain life can't
 * be made to gain it to pay; one whose gain would be replaced (Sulfuric Vortex) still can, and the
 * gain is then replaced as usual (Invigorate ruling, 2020-08-07). The life is gained through the same
 * primitive every gain uses, so gain modifiers and replacements apply.
 */
internal object OthersGainLifeCostKind : SpellCostKind<AdditionalCost.OthersGainLife> {

    /**
     * The opponents the caster may name for an "an opponent gains life" cost — the ones who can gain
     * life. The enumerator offers one cast per entry.
     */
    fun eligibleOpponents(state: GameState, payerId: EntityId): List<EntityId> =
        state.getOpponents(payerId).filter { it in state.activePlayers && !DamageUtils.isLifeGainPrevented(state, it, prohibitionsOnly = true) }

    private fun otherPlayers(state: GameState, payerId: EntityId): List<EntityId> =
        state.activePlayers.filter { it != payerId }

    private fun payable(state: GameState, payerId: EntityId, cost: AdditionalCost.OthersGainLife): Boolean =
        if (cost.eachOtherPlayer) {
            otherPlayers(state, payerId).let { others ->
                others.isNotEmpty() && others.none { DamageUtils.isLifeGainPrevented(state, it, prohibitionsOnly = true) }
            }
        } else {
            eligibleOpponents(state, payerId).isNotEmpty()
        }

    /** Who gains the life, or null when the submitted cast doesn't name a legal recipient. */
    private fun recipients(
        state: GameState,
        payerId: EntityId,
        cost: AdditionalCost.OthersGainLife,
        payment: AdditionalCostPayment?,
    ): List<EntityId>? {
        if (cost.eachOtherPlayer) return otherPlayers(state, payerId)
        val eligible = eligibleOpponents(state, payerId)
        val named = payment?.lifeGainRecipient ?: return eligible.singleOrNull()?.let(::listOf)
        return if (named in eligible) listOf(named) else null
    }

    override fun canPay(state: GameState, payerId: EntityId, cost: AdditionalCost.OthersGainLife, costHandler: CostHandler) =
        payable(state, payerId, cost)

    override fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost.OthersGainLife, offer: SpellCostOffer) =
        payable(env.state, env.playerId, cost)

    // No object is selected, so the alternative-cost rails' candidate count says nothing; payability
    // is whether the life can be gained at all.
    override fun canPayFrom(env: SpellCostEnumeration, cost: AdditionalCost.OthersGainLife, candidates: List<EntityId>) =
        payable(env.state, env.playerId, cost)

    override fun validate(check: SpellCostCheck, cost: AdditionalCost.OthersGainLife): String? {
        if (!payable(check.state, check.playerId, cost)) return "No player can gain the life to pay this cost"
        return if (recipients(check.state, check.playerId, cost, check.payment) == null) {
            "Choose an opponent who can gain life to pay this cost"
        } else null
    }

    override fun paysUnprompted(cost: AdditionalCost.OthersGainLife) = true

    override fun pay(ledger: SpellCostLedger, cost: AdditionalCost.OthersGainLife): String? {
        val players = recipients(ledger.state, ledger.playerId, cost, ledger.action.additionalCostPayment)
            ?: return "Choose an opponent who can gain life to pay this cost"
        for (playerId in players) {
            val (gained, event) = DamageUtils.gainLife(
                ledger.state, playerId, cost.amount, causeControllerId = null, predicateEvaluator = ledger.costHandler.predicateEvaluator
            )
            ledger.state = gained
            event?.let { ledger.events.add(it) }
        }
        return null
    }
}
