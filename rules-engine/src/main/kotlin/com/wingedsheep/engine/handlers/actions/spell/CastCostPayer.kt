package com.wingedsheep.engine.handlers.actions.spell


import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ManaSpentEvent
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.tap
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.ZoneEntryOptions
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.bend.BendEvents
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.legalactions.utils.CastPermissionUtils
import com.wingedsheep.engine.mechanics.EmergeCasts
import com.wingedsheep.engine.mechanics.SneakWindow
import com.wingedsheep.engine.mechanics.WebSlinging
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostCheck
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostLedger
import com.wingedsheep.engine.mechanics.cost.spell.SpellCosts
import com.wingedsheep.engine.mechanics.mana.AlternativePaymentHandler
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.LifePayableMana
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.ManaSourceRestrictedPayment
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.spellPaymentContextFor
import com.wingedsheep.engine.mechanics.mana.spellSubtypesOf
import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.mechanics.withCastingCostsOf
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.state.PendingOneSpellAnyManaType
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.activeManaSpendingScope
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.ManaSpentOnSpellsThisTurnComponent
import com.wingedsheep.engine.state.permissions.activeMayPlayFor
import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.text.replaceColorWords

/** What paying a cast's costs produced, for the stages after it. */
internal class CastPayment(
    val payment: PaymentResult,
    /** Total mana spent on this cast — Expend's running total and the stack object's record. */
    val manaSpent: Int,
    /** The first mana-spent event, carrying the per-colour breakdown mana-spent triggers read. */
    val manaSpentEvent: ManaSpentEvent?,
)

/** The alternative costs whose non-mana portion returns a creature you control to hand. */
internal class ReturnedForAlternativeCost(
    val wasSneaked: Boolean,
    /** The player or planeswalker the sneak-returned creature was attacking (CR 702.190b). */
    val sneakAttackDefenderId: EntityId?,
    val wasWebSlung: Boolean,
    /** The web-slinging-returned creature's own mana value (CR 118.9c). */
    val webSlungReturnedManaValue: Int,
)

/**
 * The "pay the total cost" stage of casting a spell (CR 601.2g–h), and the affordability check
 * validation makes against the same terms.
 *
 * Also owns the cast's *owed* additional costs — which ones the declared modes, optional costs,
 * alternative cost and cast permission add up to — since both validation and payment read them.
 */
internal class CastCostPayer(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val costHandler: CostHandler,
    private val costCalculator: CostCalculator,
    private val manaSolver: ManaSolver,
    private val alternativePaymentHandler: AlternativePaymentHandler,
    private val paymentProcessor: CastPaymentProcessor,
    private val castCostTotaller: CastCostTotaller,
    private val zoneResolver: CastZoneResolver,
    private val castPermissionUtils: CastPermissionUtils,
    private val conditionEvaluator: ConditionEvaluator,
    private val predicateEvaluator: PredicateEvaluator,
) {

    // ---------------------------------------------------------------------------------------------
    // Owed additional costs (CR 601.2b / 601.2f)
    // ---------------------------------------------------------------------------------------------

    private val additionalCosts = CastAdditionalCosts(cardRegistry, costCalculator, zoneResolver, predicateEvaluator)

    fun additionalCostsForModes(cardDef: CardDefinition, action: CastSpell): List<AdditionalCost> =
        additionalCosts.additionalCostsForModes(cardDef, action)

    fun declaredSlotCost(state: GameState, action: CastSpell, cardDef: CardDefinition?): AdditionalCost? =
        additionalCosts.declaredSlotCost(state, action, cardDef)

    fun owedAdditionalCosts(state: GameState, action: CastSpell, cardDef: CardDefinition?): List<AdditionalCost> =
        additionalCosts.owedAdditionalCosts(state, action, cardDef)

    // ---------------------------------------------------------------------------------------------
    // Paying (CR 601.2g–h)
    // ---------------------------------------------------------------------------------------------

    /**
     * Pays everything the cast owes into [ledger], in the order the rules put it: the additional
     * costs and optional additional costs, the tap/exile payments that reduce the mana (delve,
     * convoke, harmonize, waterbend, improvise), the mana itself, then the costs paid as the mana is
     * (returning permanents, sacrificing all, discarding the hand, emerge's sacrifice and life
     * taxes). Returns the payment on success,
     * or why it can't be paid.
     */
    fun pay(
        ledger: SpellCostLedger,
        cardComponent: CardComponent,
        cardDef: CardDefinition?,
        totalCost: ManaCost,
        owedCosts: List<AdditionalCost>,
        playForFree: Boolean,
    ): CastPaymentOutcome {
        val action = ledger.action
        // Fixed before any cost is paid: a granted emerge must survive the granter leaving or
        // changing control during payment (Herigast's ruling).
        val isEmergeCast = action.useAlternativeCost && action.altAllows(AlternativeCostType.EMERGE) &&
            EmergeCasts.effectiveEmerge(
                ledger.state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator
            ) != null
        // Mana abilities precede payment of costs (CR 601.2g–h). Let automatic payment tap
        // permanents before they leave. Keep the relative order within each payment group.
        val (afterMana, beforeMana) = owedCosts.partition(SpellCosts::payAfterMana)
        val lifePerCast = cardDef?.script?.commanderTaxLife
        if (lifePerCast != null && action.cardId in ledger.state.getZone(ZoneKey(action.playerId, Zone.COMMAND))) {
            val casts = ledger.state.getEntity(action.cardId)?.get<CommanderComponent>()?.castsFromCommandZone ?: 0
            val life = lifePerCast * casts
            if (life > 0) {
                if (!ledger.state.canPayLife(action.playerId, life, LifePaymentPurpose.CAST_SPELL)) {
                    return CastPaymentOutcome.Failed("Cannot pay the commander tax")
                }
                val (paid, events) = LifePaymentService.pay(zones, ledger.state, action.playerId, life)
                    ?: return CastPaymentOutcome.Failed("Cannot pay the commander tax")
                ledger.state = paid
                ledger.events.addAll(events)
            }
        }
        payAdditionalCosts(ledger, beforeMana)?.let { return CastPaymentOutcome.Failed(it) }
        payConspire(ledger)
        payCasualty(ledger, cardDef)

        // The X charged as mana (see CastCostTotaller.paymentXValue); action.xValue — the effect's
        // X — is untouched.
        val paymentXValue = castCostTotaller.paymentXValue(ledger.state, action, cardDef, totalCost)
        var cost = payWithPermanentsAndCards(ledger, totalCost, cardDef, playForFree)

        // "Mana of any type can be spent" / "as though it were mana of any color" — relax the
        // requirements the cast permission waives (Taster of Wares, Stolen Strategy). A one-spell
        // rider (North Star) that this payment needs is spent here, so it can't serve another spell.
        val (relaxedCost, spentRider) = relaxation(ledger.state, action, cost, paymentXValue, allowOneSpellRider = true)
        cost = relaxedCost
        if (spentRider != null) {
            ledger.state = ledger.state.copy(pendingAnyManaTypeSpells = ledger.state.pendingAnyManaTypeSpells - spentRider)
        }
        // "Pay 2 life rather than pay that {B}" (K'rrik) over the *whole* mana owed — including
        // mana added after pricing (kicker, X) that the cost calculator never saw.
        cost = LifePayableMana.apply(ledger.state, cardRegistry, action.playerId, cost)
        val substitutedPips = LifePayableMana.substitutedPipCount(
            ledger.state, cardRegistry, action.playerId, cardComponent.manaCost
        )
        // "Spend only mana produced by <sources> to cast it this way" (Security Rhox): pay inside
        // the restricted view, then hand the mana it couldn't touch back to the pool.
        val restricted = manaSourceRestriction(ledger.state, action, cardDef)
        val paymentState = restricted?.state ?: ledger.state
        val spellCtx = spellPaymentContext(ledger.state, action, cardComponent)
        val restriction = xManaRestriction(ledger.state, action, cardDef)
        val distinct = DistinctColorX.amountOwed(action, cardDef, cost)
        if (distinct > 0) {
            cost = DistinctColorX.payment(cost, distinct) {
                validatePricedPayment(paymentState, action, it, paymentXValue, spellCtx, restriction) == null
            } ?: return CastPaymentOutcome.Failed("Spend only distinct colors on the mana owed for X")
        }
        val rawProcessed = paymentProcessor.processPayment(
            paymentState, action, cost, cardComponent.name, paymentXValue, spellCtx, restriction
        )
        if (rawProcessed.error != null) {
            return CastPaymentOutcome.Failed(rawProcessed.error)
        }
        val processed = if (restricted == null) rawProcessed
            else rawProcessed.copy(state = restricted.restore(rawProcessed.state))
        // Compleated (CR 702.150a) counts only *Phyrexian* symbols paid with life. A pip that is
        // life-payable only through a substitution isn't one, and the payer chooses which pip each
        // life payment covers, so those absorb the life payments first.
        val paymentResult = if (substitutedPips == 0) processed
            else processed.copy(phyrexianLifePips = (processed.phyrexianLifePips - substitutedPips).coerceAtLeast(0))
        ledger.state = paymentResult.state
        ledger.events.addAll(paymentResult.events)

        if (afterMana.isNotEmpty()) {
            payAdditionalCosts(ledger, afterMana)?.let { return CastPaymentOutcome.Failed(it) }
        }
        if (isEmergeCast) payEmergeSacrifice(ledger, EmergeCasts.printedEmerge(cardDef)?.offeringType != null)
        val manaSpent = recordManaSpent(ledger, paymentResult)

        payGraveyardLifeCost(ledger)
        payTargetLifeTaxes(ledger)?.let { return CastPaymentOutcome.Failed(it) }

        return CastPaymentOutcome.Paid(
            CastPayment(
                payment = paymentResult,
                manaSpent = manaSpent,
                manaSpentEvent = paymentResult.events.filterIsInstance<ManaSpentEvent>().firstOrNull(),
            )
        )
    }

    /**
     * Pays [costs] into [ledger]: first the life every life cost takes — fixed by the cast, so it is
     * paid whether or not the client sent a payment object — then each cost in order: from the
     * submitted selection, or — for a cost that selects nothing — unprompted. Returns an error to
     * abort the cast.
     */
    private fun payAdditionalCosts(ledger: SpellCostLedger, costs: List<AdditionalCost>): String? {
        for (cost in costs) {
            val lifeToPay = SpellCosts.lifeToPay(SpellCostCheck(ledger.state, ledger.action, costHandler, predicateEvaluator), cost)
            if (lifeToPay == 0) continue
            if (!ledger.state.canPayLife(ledger.playerId, lifeToPay, LifePaymentPurpose.CAST_SPELL)) return "Cannot pay additional life cost"
            val (afterPayment, paymentEvents) =
                LifePaymentService.pay(zones, ledger.state, ledger.playerId, lifeToPay)
                    ?: return "Cannot pay additional life cost"
            ledger.state = afterPayment
            ledger.events.addAll(paymentEvents)
        }
        val submitted = ledger.action.additionalCostPayment != null
        // Split before anything is paid: which objects a cost accepts is judged on the board the
        // payment was chosen on.
        val shares = SpellCosts.shares(SpellCostCheck(ledger.state, ledger.action, costHandler, predicateEvaluator), costs)
        for ((i, cost) in costs.withIndex()) {
            if (!submitted && !SpellCosts.paysUnprompted(cost)) continue
            ledger.share = shares[i]
            val error = SpellCosts.pay(ledger, cost)
            ledger.share = null
            error?.let { return it }
        }
        return null
    }

    /**
     * Conspire's optional additional cost: tap the two chosen creatures (CR 702.78). Validated in
     * validate(); emits TappedEvent so "becomes tapped" self-triggers fire.
     */
    private fun payConspire(ledger: SpellCostLedger) {
        for (creatureId in ledger.action.conspiredCreatures) {
            val (tappedState, tapEvent) = tap(ledger.state, creatureId)
            ledger.state = tappedState
            ledger.events.addAll(tapEvent)
        }
    }

    /**
     * Casualty's optional additional cost: sacrifice the chosen creature (CR 702.153). Routes through
     * the shared cost sacrifice so the leave-the-battlefield events are emitted for dies/leaves
     * triggers; the pre-sacrifice snapshot feeds the spell's own effect context (CR 608.2h / 113.7a).
     *
     * Casualty X defines the spell's X as it's paid: the announced X, or — unannounced — the
     * sacrificed creature's power, read before it leaves. Only a printed casualty can be X.
     */
    private fun payCasualty(ledger: SpellCostLedger, cardDef: CardDefinition?) {
        val permId = ledger.action.casualtyCreature ?: return
        val variable = cardDef?.keywordAbilities
            ?.any { it is KeywordAbility.Casualty && it.isVariable } == true
        if (variable) {
            ledger.costDefinedX = ledger.action.xValue ?: (ledger.state.projectedState.getPower(permId) ?: 0)
        }
        ledger.sacrificedSnapshots.addAll(ledger.zones.predicateEvaluator.lastKnownInformation(ledger.state, listOf(permId)))
        if (ledger.state.getEntity(permId) != null) {
            ledger.sacrifice(permId)
        }
    }

    /**
     * The payments that take mana off [cost] by tapping or exiling things — delve, convoke and
     * harmonize; waterbend, bounded by the waterbend amount; improvise — and the "whenever you
     * waterbend" record. Returns the mana still owed.
     */
    private fun payWithPermanentsAndCards(
        ledger: SpellCostLedger,
        totalCost: ManaCost,
        cardDef: CardDefinition?,
        playForFree: Boolean,
    ): ManaCost {
        val action = ledger.action
        var cost = totalCost
        val alternativePayment = action.alternativePayment

        // Delve / convoke / harmonize
        if (alternativePayment != null && !alternativePayment.isEmpty && cardDef != null) {
            val result = alternativePaymentHandler.apply(
                ledger.state, cost, alternativePayment, action.playerId, cardDef, action.cardId
            )
            cost = result.reducedCost
            ledger.state = result.newState
            ledger.events.addAll(result.events)
            ledger.convokedCreatures.putAll(result.convokedCreatures)
            ledger.delvedCards.putAll(result.delvedCards)
        }

        // Waterbend (Avatar): tap the chosen artifacts/creatures, each paying {1} of the waterbend
        // generic, bounded by the waterbend amount. Sums the spell-level `waterbend {N}` additional
        // cost and Hama's fixed-alternative waterbend cost (only one is ever non-zero). > 0 exactly
        // when a waterbend cost is actually being paid on this cast (an optional "you may
        // waterbend" that was declined yields 0).
        val waterbendPaidAmount = (if (cardDef != null) castCostTotaller.spellWaterbendAmount(cardDef, action) else 0) +
            castCostTotaller.fixedAltWaterbendAmount(ledger.state, action, playForFree)
        if (waterbendPaidAmount > 0 && alternativePayment != null && alternativePayment.tapForGenericPermanents.isNotEmpty()) {
            val result = alternativePaymentHandler.applyWaterbendForSpell(
                ledger.state, cost, alternativePayment, action.playerId, waterbendPaidAmount
            )
            cost = result.reducedCost
            ledger.state = result.newState
            ledger.events.addAll(result.events)
        }

        // Improvise (CR 702.126a): tap the chosen artifacts, each paying {1} of the generic in the
        // spell's total cost. Unlike waterbend there is no separate amount to cap at — improvise is
        // not a cost of its own (CR 702.126b) — so it runs only when no waterbend cost claimed the
        // taps, and the handler re-checks the keyword before tapping anything.
        if (waterbendPaidAmount == 0 && cardDef != null &&
            alternativePayment != null && alternativePayment.tapForGenericPermanents.isNotEmpty()
        ) {
            val result = alternativePaymentHandler.applyImproviseForSpell(
                ledger.state, cost, alternativePayment, action.playerId, cardDef, action.cardId,
                xGeneric = (action.xValue ?: 0) * cost.xCount
            )
            cost = result.reducedCost
            ledger.state = result.newState
            ledger.events.addAll(result.events)
        }

        // CR 701.67c: paying a spell's waterbend cost (however paid — taps above and/or plain mana)
        // fires "whenever you waterbend". A later payment failure rolls the cast (and this event)
        // back, so emitting here is safe.
        if (waterbendPaidAmount > 0) {
            val (bendState, bendEvent) = BendEvents.record(ledger.state, action.playerId, BendType.WATER)
            ledger.state = bendState
            ledger.events.add(bendEvent)
        }
        return cost
    }

    /**
     * Emerge (CR 702.119a/c): the chosen creature is sacrificed *as the total cost is paid*
     * (CR 601.2h), which is why this runs after the mana payment rather than with the additional
     * costs — mana abilities are activated first (CR 601.2f–g), so the creature can legally be
     * tapped for mana toward its own emerge cost before it dies. Its mana value was already taken
     * off the generic portion of the total cost while it was on the battlefield.
     */
    private fun payEmergeSacrifice(ledger: SpellCostLedger, offering: Boolean) {
        val action = ledger.action
        val emergeSacrifice = action.additionalCostPayment?.sacrificedPermanents?.firstOrNull() ?: return
        if (ledger.state.getEntity(emergeSacrifice) == null) return
        // Besides last-known P/T this freezes the creature's *name*, which is
        // what lets the stack card and the game log say which body paid for this cast once it is
        // gone (a sacrificed token leaves no entity to read a name off). The snapshot feeds "as it
        // last existed on the battlefield" reads (CR 608.2h) exactly like a scripted sacrifice cost.
        ledger.sacrificedSnapshots.addAll(ledger.zones.predicateEvaluator.lastKnownInformation(ledger.state, listOf(emergeSacrifice)))
        // Stamped so "when you sacrifice this while casting a spell with emerge" (Foul Emissary)
        // can tell this sacrifice from any other.
        ledger.sacrifice(emergeSacrifice, ZoneEntryOptions(emergeSacrifice = !offering))
    }

    /** Adds this cast's mana to the player's running total for the turn (Expend). */
    private fun recordManaSpent(ledger: SpellCostLedger, paymentResult: PaymentResult): Int {
        val manaSpent = paymentResult.events.filterIsInstance<ManaSpentEvent>().sumOf { it.total }
        if (manaSpent > 0) {
            ledger.state = ledger.state.updateEntity(ledger.playerId) { container ->
                val existing = container.get<ManaSpentOnSpellsThisTurnComponent>() ?: ManaSpentOnSpellsThisTurnComponent()
                container.with(existing.copy(totalSpent = existing.totalSpent + manaSpent))
            }
        }
        return manaSpent
    }

    /**
     * The life a graveyard-cast permission charges (e.g., Festival of Embers) — a life payment, so
     * it goes through [LifePaymentService] like every other one: Ashiok can replace it and "whenever
     * you pay life" sees it.
     */
    private fun payGraveyardLifeCost(ledger: SpellCostLedger) {
        val lifeCost = ledger.action.graveyardLifeCost
        if (lifeCost <= 0) return
        LifePaymentService.pay(zones, ledger.state, ledger.playerId, lifeCost)
            ?.let { (afterPayment, paymentEvents) ->
                ledger.state = afterPayment
                ledger.events.addAll(paymentEvents)
            }
    }

    /**
     * Life owed to opponents' ModifySpellCost abilities for what this spell targets (e.g. Terror of
     * the Peaks: "Spells your opponents cast that target this creature cost an additional 3 life to
     * cast."). Returns an error when the caster can't pay it (CR 119.4): validation judged only the
     * targets the caster chose, not one an opponent picked afterwards.
     */
    private fun payTargetLifeTaxes(ledger: SpellCostLedger): String? {
        val action = ledger.action
        if (action.targets.isEmpty()) return null
        val additionalLifeCost = costCalculator.calculateAdditionalLifeCost(ledger.state, action.playerId, action.targets)
        if (additionalLifeCost <= 0) return null
        if (!ledger.state.canPayLife(action.playerId, additionalLifeCost, LifePaymentPurpose.CAST_SPELL)) {
            return "Cannot pay additional life cost"
        }
        val (afterPayment, paymentEvents) =
            LifePaymentService.pay(zones, ledger.state, action.playerId, additionalLifeCost)
                ?: return "Cannot pay additional life cost"
        ledger.state = afterPayment
        ledger.events.addAll(paymentEvents)
        return null
    }

    /**
     * The non-mana portion of sneak and web-slinging: return a creature you control to its owner's
     * hand. The mana was paid with the rest of the cost.
     *
     * - Sneak (CR 702.190a) returns an unblocked attacker; the defender it was attacking is captured
     *   first so a resolving permanent spell can enter attacking the same player or planeswalker
     *   (CR 702.190b). Printed sneak, or a granted graveyard sneak (Ninja Teen). The card may
     *   already be on the stack, so the grant is detected via the player's battlefield
     *   (zone-independent) rather than the card's current zone.
     * - Web-slinging (CR 702.188a) returns a tapped creature; its own mana value is captured first
     *   (CR 118.9c — Scarlet Spider, Ben Reilly reads it).
     */
    fun returnForAlternativeCost(ledger: SpellCostLedger, cardDef: CardDefinition?): ReturnedForAlternativeCost {
        val action = ledger.action
        val wasSneaked = action.useAlternativeCost && cardDef != null &&
            action.altAllows(AlternativeCostType.SNEAK) &&
            (cardDef.keywordAbilities.any { it is com.wingedsheep.sdk.scripting.KeywordAbility.Sneak } ||
                SneakWindow.graveyardSneakGrantCost(ledger.state, action.playerId, cardRegistry) != null)
        var sneakAttackDefenderId: EntityId? = null
        if (wasSneaked) {
            action.additionalCostPayment?.bouncedPermanents?.firstOrNull()?.let { bounceId ->
                sneakAttackDefenderId = ledger.state.getEntity(bounceId)?.get<AttackingComponent>()?.defenderId
                returnToHand(ledger, bounceId)
            }
        }

        val wasWebSlung = action.useAlternativeCost && cardDef != null &&
            action.altAllows(AlternativeCostType.WEB_SLINGING) &&
            WebSlinging.effectiveWebSlinging(ledger.state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator) != null
        var webSlungReturnedManaValue = 0
        if (wasWebSlung) {
            action.additionalCostPayment?.bouncedPermanents?.firstOrNull()?.let { bounceId ->
                webSlungReturnedManaValue = ledger.state.getEntity(bounceId)?.get<CardComponent>()?.manaValue ?: 0
                returnToHand(ledger, bounceId)
            }
        }
        return ReturnedForAlternativeCost(wasSneaked, sneakAttackDefenderId, wasWebSlung, webSlungReturnedManaValue)
    }

    private fun returnToHand(ledger: SpellCostLedger, permId: EntityId) {
        val bounceResult = zones.moveToZone(ledger.state, permId, Zone.HAND)
        ledger.state = bounceResult.state
        ledger.events.addAll(bounceResult.events)
    }

    // ---------------------------------------------------------------------------------------------
    // The mana terms, shared with validation
    // ---------------------------------------------------------------------------------------------

    /**
     * What conditional mana is judged against when it pays for this spell. A face-down cast
     * (CR 708.2) is a nameless 2/2 creature spell regardless of what the card says, so it gets its
     * own context rather than the printed card's.
     */
    fun spellPaymentContext(state: GameState, action: CastSpell, cardComponent: CardComponent?): SpellPaymentContext? =
        if (action.castFaceDown) {
            SpellPaymentContext.faceDownCast(isFromHand = isCastFrom(state, action.cardId, Zone.HAND))
        } else if (cardComponent != null) {
            spellPaymentContextFor(cardComponent, caster = action.playerId, subtypes = spellSubtypesOf(state, action.playerId, cardComponent),
                colors = state.projectedState.colorSetOf(action.cardId),
                hasGrantedAbility = {
                    val definition = cardRegistry.getCard(cardComponent.cardDefinitionId)
                    definition != null && com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver(cardRegistry)
                        .findGrant(state, action.playerId, definition, null, action.cardId) != null
                },
                isKicked = action.declaredCostSlot == ChoiceSlot.KICKED,
                spellCard = state.objectRef(action.cardId),
                isOwnCommander = state.getEntity(action.cardId)?.get<CommanderComponent>()?.ownerId == action.playerId,
                isFromExile = isCastFrom(state, action.cardId, Zone.EXILE),
                isFromHand = isCastFrom(state, action.cardId, Zone.HAND),
                // "your graveyard" — the caster's own, not an opponent's (CastFromGraveyardOnly).
                isFromGraveyard = action.cardId in state.getZone(ZoneKey(action.playerId, Zone.GRAVEYARD)),
                isFromAnyGraveyard = isCastFrom(state, action.cardId, Zone.GRAVEYARD),
                isDisturbCast = action.useAlternativeCost && action.altAllows(AlternativeCostType.DISTURB),
                isFlashbackCast = action.useAlternativeCost && action.altAllows(AlternativeCostType.FLASHBACK),
            ).copy(spendAsAnyColor = castSpendAsAnyColor(state, action))
        } else null

    /** A graveyard cast through another route cannot borrow a may-play grant's mana riders. */
    private fun usesMayPlayPermission(state: GameState, action: CastSpell): Boolean {
        if (isCastFrom(state, action.cardId, Zone.EXILE)) return true
        if (!isCastFrom(state, action.cardId, Zone.GRAVEYARD)) return false
        val card = state.getEntity(action.cardId)?.get<CardComponent>() ?: return false
        return zoneResolver.graveyardCastRoute(state, action, card) == CastSourceRoute.EXILE_PERMISSION
    }

    /**
     * Which mana may be spent as though it were mana of any color on this spell (CR 609.4b), when
     * the cast permission that authorises it carries the narrow rider — colorless mana ("you may
     * spend colorless mana as though it were mana of any color to cast that spell", Abstruse
     * Appropriation) or mana from snow sources (Draugr Necromancer). Per-card like
     * [isCastWithAnyManaType]'s permission half, so the card must be in a zone a may-play
     * permission grants casting from.
     */
    fun castSpendAsAnyColor(state: GameState, action: CastSpell): com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor? {
        if (!usesMayPlayPermission(state, action)) return null
        // Two overlapping narrow riders (colorless from one grant, snow from another) aren't
        // modelled: no printed pair of them can cover the same card today, so the first one wins.
        return state.activeMayPlayFor(action.cardId, action.playerId, conditionEvaluator, cardRegistry)
            .firstNotNullOfOrNull { it.spendAsAnyColor }
    }

    /**
     * "Spend only [colors] on X" (Soul Burn). Uses the cast face's script for split/adventure cards,
     * otherwise the card's own. The card is a spell by the time it is paid for, so its text changes reach
     * these color words.
     */
    fun xManaRestriction(state: GameState, action: CastSpell, cardDef: CardDefinition?): Set<Color> {
        val printed = (action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.script } ?: cardDef?.script)
            ?.xManaRestriction ?: return emptySet()
        if (printed.isEmpty()) return printed
        return TextChanges.forSpell(state, action.cardId)?.let(printed::replaceColorWords) ?: printed
    }

    /**
     * True if mana of any type may be spent on this spell's mana cost (CR 118.14 / 609.4b). Two
     * independent sources:
     *
     * 1. A [com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells] static controlled by the
     *    caster whose filter matches the card — the blanket "you can spend mana of any type to cast
     *    [these] spells" (Vizier of the Menagerie). Zone-agnostic, so it is checked first and covers
     *    hand and top-of-library casts too.
     * 2. A [com.wingedsheep.engine.state.permissions.MayPlayPermission] carrying the
     *    `withAnyManaType` rider. That is a *per-card* grant, so the card must currently be in a
     *    zone a may-play permission can grant casting from — exile (the card's owner's, which may be
     *    an opponent — e.g. Taster of Wares leaves the exiled card in the revealing player's exile)
     *    or a graveyard (per-card grants that leave the card in the graveyard — e.g. Tinybones, the
     *    Pickpocket lets you cast a targeted nonland permanent card from the damaged player's
     *    graveyard). An active permission must be granted to the casting player with its condition
     *    gate open, and the `withAnyManaType` flag must be set on at least one of them.
     */
    fun isCastWithAnyManaType(state: GameState, action: CastSpell): Boolean {
        if (staticRelaxation(state, action) == com.wingedsheep.engine.legalactions.utils.SpellManaRelaxation.ANY_TYPE
        ) {
            return true
        }
        if (!usesMayPlayPermission(state, action)) return false
        if (state.activeMayPlayFor(action.cardId, action.playerId, conditionEvaluator, cardRegistry)
                .any { it.withAnyManaType }
        ) {
            return true
        }
        // 3. A linked-exile cast grant ([com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile])
        //    carrying the same rider — "you may cast the exiled card, and mana of any type can be
        //    spent to cast that spell" (Null Summoner). Only exile hosts a linked pile.
        return isCastFrom(state, action.cardId, Zone.EXILE) &&
            zoneResolver.findLinkedExileGranter(state, action.playerId, action.cardId)?.withAnyManaType == true
    }

    /** By now X is chosen, so a cast that names none has X = 0. */
    private fun staticRelaxation(state: GameState, action: CastSpell) = castPermissionUtils.staticSpellManaRelaxation(
        state, action.playerId, action.cardId, if (action.xValue == null) action.copy(xValue = 0) else action
    )

    /**
     * True if mana may be spent **as though it were mana of any color** on this spell (CR 609.4b):
     * a [com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells] static with `asThoughAnyColor`
     * matches it (Oath of Nissa), the may-play permission authorising the cast carries the rider
     * (Stolen Strategy), or the library-top permission does (Xanathar, Guild Kingpin). Narrower
     * than [isCastWithAnyManaType] — a `{C}` pip still needs colorless mana.
     */
    fun isCastWithAnyManaColor(state: GameState, action: CastSpell): Boolean {
        // A blanket static (Oath of Nissa: "you may spend mana as though it were mana of any color
        // to cast planeswalker spells") — zone-agnostic, like the any-type one.
        if (staticRelaxation(state, action) == com.wingedsheep.engine.legalactions.utils.SpellManaRelaxation.ANY_COLOR
        ) {
            return true
        }
        // A library-top permission carrying the rider (Xanathar, Guild Kingpin: "you may spend mana
        // as though it were mana of any color to cast spells this way").
        if (zoneResolver.topOfLibraryAlternativeGrant(state, action.playerId, action.cardId)?.withAnyManaColor == true) {
            return true
        }
        val fromGraveyard = isCastFrom(state, action.cardId, Zone.GRAVEYARD)
        if (fromGraveyard) {
            // Only the graveyard permission actually used supplies the mana rider. As with
            // CastRecords.captureAuthorization, a spell's own route can bypass the grant.
            val card = state.getEntity(action.cardId)?.get<CardComponent>() ?: return false
            when (zoneResolver.graveyardCastRoute(state, action, card)) {
                CastSourceRoute.GRAVEYARD_PERMISSION ->
                    return zoneResolver.selectedGraveyardGrant(state, action, card)?.withAnyManaColor == true
                CastSourceRoute.EXILE_PERMISSION -> Unit
                else -> return false
            }
        }
        if (isCastFrom(state, action.cardId, Zone.EXILE) &&
            zoneResolver.findLinkedExileGranter(state, action.playerId, action.cardId)?.withAnyManaColor == true
        ) return true
        val inGrantableZone = fromGraveyard || isCastFrom(state, action.cardId, Zone.EXILE)
        return inGrantableZone && state.activeMayPlayFor(action.cardId, action.playerId, conditionEvaluator, cardRegistry)
            .any { it.withAnyManaColor }
    }

    /**
     * [cost] with the requirements this cast's permissions waive relaxed: every colored and
     * colorless pip for "mana of any type" ([isCastWithAnyManaType]), only the colored ones for
     * "as though it were mana of any color" ([isCastWithAnyManaColor]). The one place payment,
     * validation and the payment window derive the payable cost from.
     *
     * Failing both, a pending one-spell rider (North Star: "for one spell this turn, you may spend
     * mana as though it were mana of any type to pay that spell's mana cost") relaxes the pips of
     * the spell's own mana cost — but only when [cost] can't be paid without it, [paymentXValue]
     * being the X paid in mana. The player picks the spell the rider serves, and a spell they pay
     * with the right types doesn't need it, so it stays for a later one; [pay] spends it.
     */
    fun relaxForCastPermission(state: GameState, action: CastSpell, cost: ManaCost, paymentXValue: Int = action.xValue ?: 0): ManaCost =
        relaxation(state, action, cost, paymentXValue, allowOneSpellRider = true).first

    /** [relaxForCastPermission], with the one-spell rider it would spend (null when none). */
    private fun relaxation(
        state: GameState,
        action: CastSpell,
        cost: ManaCost,
        paymentXValue: Int,
        allowOneSpellRider: Boolean,
    ): Pair<ManaCost, PendingOneSpellAnyManaType?> {
        if (isCastWithAnyManaType(state, action)) return relaxKeepingLifePaidPips(action, cost, ManaCost::relaxColors) to null
        // "As though any color" leaves a {C} pip demanding colorless, so a waiting any-type rider
        // can still be what makes the spell payable: fall through to it when this alone can't.
        val colorRelaxed = if (isCastWithAnyManaColor(state, action))
            relaxKeepingLifePaidPips(action, cost, ManaCost::relaxColoredRequirements) else cost
        if (!allowOneSpellRider) return colorRelaxed to null
        val rider = castPermissionUtils.oneSpellAnyManaTypeRider(state, action.playerId, action.cardId)
            ?: return colorRelaxed to null
        if (validateManaPayment(state, action, cost, paymentXValue, allowOneSpellRider = false) == null) return colorRelaxed to null
        return relaxManaCostPips(state, action, cost) to rider
    }

    /**
     * [relax] applied to [cost] except for the Phyrexian pips the caster chose to pay with life
     * (`PaymentStrategy.Explicit.phyrexianLifePayments`): spending mana as though it were another
     * colour or type changes only how *mana* pays (CR 609.4b), so a `{U/P}` stays payable with 2
     * life. Relaxing it to generic first would leave nothing for the life payment to remove.
     */
    private fun relaxKeepingLifePaidPips(action: CastSpell, cost: ManaCost, relax: (ManaCost) -> ManaCost): ManaCost {
        val lifePayments = (action.paymentStrategy as? PaymentStrategy.Explicit)?.phyrexianLifePayments.orEmpty()
        if (lifePayments.isEmpty()) return relax(cost)
        val manaPart = cost.withPhyrexianPaidByLife(lifePayments) ?: return relax(cost)
        val unclaimed = manaPart.symbols.toMutableList()
        val lifePaidPips = cost.symbols.filterNot { unclaimed.remove(it) }
        return ManaCost(relax(manaPart).symbols + lifePaidPips)
    }

    /**
     * [cost] with mana-of-any-type relaxing only the pips of the spell's own mana cost (CR 202.1):
     * each colored, hybrid, Phyrexian or colorless pip of [cost] that the cast face's printed cost
     * also carries becomes generic, one for one; pips added by additional costs (kicker, a mode's
     * cost) keep their type — North Star's "(Additional costs are still paid normally.)".
     */
    private fun relaxManaCostPips(state: GameState, action: CastSpell, cost: ManaCost): ManaCost {
        val card = state.getEntity(action.cardId)?.get<CardComponent>() ?: return cost
        val printed = com.wingedsheep.engine.mechanics.CastCharacteristics
            .definitionForCast(cardRegistry.getCard(card.cardDefinitionId), action)?.manaCost ?: card.manaCost
        val budget = printed.symbols.toMutableList()
        val (manaCostPips, rest) = cost.symbols.partition { symbol ->
            symbol !is ManaSymbol.Generic && symbol !is ManaSymbol.X && budget.remove(symbol)
        }
        if (manaCostPips.isEmpty()) return cost
        return ManaCost(ManaCost(manaCostPips).relaxColors().symbols + rest)
    }

    private fun isCastFrom(state: GameState, cardId: EntityId, zone: Zone): Boolean =
        state.turnOrder.any { ownerId -> cardId in state.getZone(ZoneKey(ownerId, zone)) }

    /**
     * The restricted payment a cast opens when it is paying a `selfAlternativeCost` that says
     * "spend only mana produced by <sources> to cast it this way" (Security Rhox), or for a card whose
     * [com.wingedsheep.sdk.model.CardScript.castManaSources] restricts every cast (Myr Superion), or
     * null when mana from any source may pay. Gated exactly like that alternative's bundled additional costs
     * in [owedAdditionalCosts], so the mana restriction and the rest of the cost travel together.
     */
    fun manaSourceRestriction(state: GameState, action: CastSpell, cardDef: CardDefinition?): ManaSourceRestrictedPayment? {
        val altSources = if (action.useAlternativeCost && action.altAllows(AlternativeCostType.SELF_ALTERNATIVE))
            cardDef?.script?.selfAlternativeCost?.manaSources else null
        // "Spend only mana produced by <sources> to cast this spell" (Myr Superion) binds every cast.
        // No card prints both restrictions; were one to, the alternative's would take precedence here.
        val sources = altSources ?: cardDef?.script?.castManaSources ?: return null
        return ManaSourceRestrictedPayment.open(
            state, action.playerId, sources,
            com.wingedsheep.engine.handlers.EffectContext(sourceId = action.cardId, controllerId = action.playerId),
            predicateEvaluator,
        )
    }

    /**
     * Whether the caster can pay [cost] (with [paymentXValue] as the X paid in mana) the way their
     * [CastSpell.paymentStrategy] says they will; null when they can. A cast restricted to mana from
     * certain sources ([manaSourceRestriction]) is judged inside that restriction.
     */
    fun validateManaPayment(
        state: GameState,
        action: CastSpell,
        cost: ManaCost,
        paymentXValue: Int = action.xValue ?: 0,
        allowOneSpellRider: Boolean = true,
    ): String? {
        val cardDef = state.getEntity(action.cardId)?.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId)?.withCastingCostsOf(state, action.cardId) }
        val restricted = manaSourceRestriction(state, action, cardDef)
        return validateManaPaymentIn(restricted?.state ?: state, action, cost, paymentXValue, allowOneSpellRider)
    }

    private fun validateManaPaymentIn(state: GameState, action: CastSpell, cost: ManaCost, paymentXValue: Int, allowOneSpellRider: Boolean): String? {
        val xValue = paymentXValue
        val cardComponent = state.getEntity(action.cardId)?.get<CardComponent>()
        val spellCtx = spellPaymentContext(state, action, cardComponent)

        // "Mana of any type can be spent" — relax colored requirements when the cast permission
        // carries that flag (e.g. Taster of Wares, Cruelclaw's Heist).
        val effectiveCost = LifePayableMana.apply(
            state, cardRegistry, action.playerId,
            relaxation(state, action, cost, xValue, allowOneSpellRider).first
        )

        // "Spend only [colors] on X" restriction (Soul Burn) — limits which mana can pay X.
        val cardDef = cardComponent?.let { cardRegistry.getCard(it.cardDefinitionId)?.withCastingCostsOf(state, action.cardId) }
        val xManaRestriction = xManaRestriction(state, action, cardDef)

        val distinct = DistinctColorX.amountOwed(action, cardDef, effectiveCost)
        if (distinct > 0) {
            return if (DistinctColorX.payment(effectiveCost, distinct) {
                    validatePricedPayment(state, action, it, xValue, spellCtx, xManaRestriction) == null
                } != null) null else "Spend only distinct colors on the mana owed for X"
        }
        return validatePricedPayment(state, action, effectiveCost, xValue, spellCtx, xManaRestriction)
    }

    private fun validatePricedPayment(
        state: GameState,
        action: CastSpell,
        effectiveCost: ManaCost,
        xValue: Int,
        spellCtx: SpellPaymentContext?,
        xManaRestriction: Set<Color>
    ): String? {
        val validationCost = when (val strategy = action.paymentStrategy) {
            is PaymentStrategy.Explicit -> effectiveCost.withPhyrexianPaidByLife(strategy.phyrexianLifePayments)
                ?: return "Invalid Phyrexian mana payment"
            else -> effectiveCost
        }

        return when (action.paymentStrategy) {
            is PaymentStrategy.AutoPay -> {
                if (!manaSolver.canPay(state, action.playerId, validationCost, xValue, spellContext = spellCtx, xManaRestriction = xManaRestriction)) {
                    "Not enough mana to cast this spell"
                } else null
            }
            is PaymentStrategy.FromPool -> {
                if (!floatingPool(state, action.playerId).canPay(validationCost, spellCtx)) {
                    "Insufficient mana in pool to cast this spell"
                } else null
            }
            is PaymentStrategy.Explicit -> {
                for (sourceId in action.paymentStrategy.manaAbilitiesToActivate) {
                    val sourceContainer = state.getEntity(sourceId)
                        ?: return "Mana source not found: $sourceId"
                    if (sourceContainer.has<TappedComponent>()) {
                        return "Mana source is already tapped: $sourceId"
                    }
                }
                if (state.activeManaSpendingScope(action.playerId) != null) {
                    val chosen = action.paymentStrategy.manaAbilitiesToActivate.toSet()
                    val excluded = state.getBattlefield().filter { it !in chosen }.toSet()
                    return if (manaSolver.canPay(state, action.playerId, validationCost, xValue,
                            spellContext = spellCtx, xManaRestriction = xManaRestriction, excludeSources = excluded,
                            phyrexianLifePipsCommitted = action.paymentStrategy.phyrexianLifePayments.size,
                            allowPhyrexianLife = false))
                        null else "Selected mana sources cannot pay this spell's cost"
                }
                // Mirror what [CastPaymentProcessor.autoPay] actually does: pay from the floating
                // pool first, then verify the chosen sources can cover the rest. Otherwise a player
                // who has already floated mana before clicking cast gets a false "Selected mana
                // sources cannot pay this spell's cost" because the validator demands the chosen
                // sources alone cover the full (post-convoke/delve) cost.
                val partial = floatingPool(state, action.playerId).payPartial(validationCost, spellCtx)
                val remainingCost = partial.remainingCost
                // Floating mana also covers the {X} portion (execution — explicitPay → autoPay —
                // spends it before tapping anything), so only ask the chosen sources for the X the
                // pool can't pay. Eligible restricted mana counts via ManaPool.xCoverage.
                val xSymbolCount = validationCost.xCount.coerceAtLeast(1)
                val totalXMana = xValue * xSymbolCount
                val xRemaining = totalXMana - partial.newPool.xCoverage(totalXMana, xManaRestriction, spellCtx)
                if (remainingCost.isEmpty() && xRemaining == 0) {
                    null
                } else {
                    val chosen = action.paymentStrategy.manaAbilitiesToActivate.toSet()
                    val excluded = manaSolver.findAvailableManaSources(state, action.playerId)
                        .map { it.entityId }
                        .filter { it !in chosen }
                        .toSet()
                    if (manaSolver.solve(state, action.playerId, remainingCost, xRemaining, excludeSources = excluded, spellContext = spellCtx, xManaRestriction = xManaRestriction) == null) {
                        "Selected mana sources cannot pay this spell's cost"
                    } else null
                }
            }
        }
    }

    private fun floatingPool(state: GameState, playerId: EntityId): ManaPool {
        val poolComponent = state.getEntity(playerId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
        return ManaPool(
            white = poolComponent.white,
            blue = poolComponent.blue,
            black = poolComponent.black,
            red = poolComponent.red,
            green = poolComponent.green,
            colorless = poolComponent.colorless,
            restrictedMana = poolComponent.restrictedMana,
            snowMana = poolComponent.snowMana,
            manaUnits = poolComponent.manaUnits,
            snowColorless = poolComponent.snowColorless
        ).withSpendingColors(state, playerId)
    }
}

/** How paying a cast's costs went. */
internal sealed interface CastPaymentOutcome {
    class Paid(val payment: CastPayment) : CastPaymentOutcome

    /** The costs couldn't be paid; [reason] rejects the cast. */
    class Failed(val reason: String) : CastPaymentOutcome
}
