package com.wingedsheep.engine.mechanics.cost.spell

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.costs.CostAtom
import kotlin.reflect.KClass

/**
 * The single dispatch point from a spell [AdditionalCost] to its [SpellCostKind], one function per
 * stage of the casting procedure. Callers never `when` over the cost vocabulary themselves.
 *
 * The registry is keyed by the dispatch leaf's class (the cost itself, or the atom an
 * [AdditionalCost.Atom] wraps) and `SpellCostKindCoverageTest` walks both sealed hierarchies, so a
 * new subtype without a kind fails the build instead of silently doing nothing.
 */
object SpellCosts {
    /** Resolve proportional costs into ordinary fixed payments for the picker and the validator. */
    fun resolveCounts(
        costs: List<AdditionalCost>, state: GameState, payer: EntityId, evaluator: PredicateEvaluator,
    ): List<AdditionalCost> {
        if (costs.none { ((it as? AdditionalCost.Atom)?.atom as? CostAtom.Sacrifice)?.halfRoundedUp == true }) return costs
        val projected = state.projectedState
        val context = PredicateContext(controllerId = payer)
        return costs.mapNotNull { cost ->
            val atom = (cost as? AdditionalCost.Atom)?.atom as? CostAtom.Sacrifice
            if (atom?.halfRoundedUp != true) return@mapNotNull cost
            val total = projected.getBattlefieldControlledBy(payer).count {
                evaluator.matches(state, projected, it, atom.filter, context)
            }
            if (total == 0) null else AdditionalCost.Atom(atom.copy(count = (total + 1) / 2, halfRoundedUp = false))
        }
    }

    private val kinds: Map<KClass<*>, SpellCostKind<*>> = buildMap {
        // Shared atoms carried by AdditionalCost.Atom.
        put(CostAtom.Sacrifice::class, SacrificeCostKind)
        put(CostAtom.Discard::class, DiscardCostKind)
        put(CostAtom.DiscardHand::class, DiscardHandCostKind)
        put(CostAtom.SacrificeAll::class, SacrificeAllCostKind)
        put(CostAtom.ExileFrom::class, ExileFromCostKind)
        put(CostAtom.CollectEvidence::class, CollectEvidenceCostKind)
        put(CostAtom.ExileFromGraveyardForTotal::class, ExileFromGraveyardForTotalCostKind)
        put(CostAtom.TapPermanents::class, TapPermanentsCostKind)
        put(CostAtom.ReturnToHand::class, ReturnToHandCostKind)
        put(CostAtom.VariablePermanents::class, VariablePermanentsCostKind)
        put(CostAtom.RevealFromHand::class, RevealFromHandCostKind)
        put(CostAtom.PayPlayerCounters::class, PlayerCountersCostKind)
        put(CostAtom.RemoveCounters::class, RemoveCountersCostKind)
        put(CostAtom.PayLife::class, PayLifeCostKind)
        put(CostAtom.Mana::class, AbilityOnlyAtomCostKind)
        put(CostAtom.Mill::class, AbilityOnlyAtomCostKind)
        put(CostAtom.ExileTopOfLibrary::class, AbilityOnlyAtomCostKind)
        put(CostAtom.PutCountersOnSelf::class, AbilityOnlyAtomCostKind)
        put(CostAtom.PutCountersOnPermanent::class, PutCountersOnPermanentCostKind)
        put(CostAtom.RevealNotedCreatureType::class, AbilityOnlyAtomCostKind)
        put(CostAtom.RevealChosenOpponent::class, AbilityOnlyAtomCostKind)
        put(CostAtom.Unattach::class, AbilityOnlyAtomCostKind)
        put(CostAtom.PutOnLibrary::class, AbilityOnlyAtomCostKind)

        // Casting-context-specific costs.
        put(AdditionalCost.PayLifePerTarget::class, PayLifePerTargetCostKind)
        put(AdditionalCost.PayXLife::class, PayXLifeCostKind)
        put(AdditionalCost.PayLifeEqualToManaValueOfSpell::class, PayLifeEqualToManaValueCostKind)
        put(AdditionalCost.OthersGainLife::class, OthersGainLifeCostKind)
        put(AdditionalCost.VariableCards::class, VariableCardsCostKind)
        put(AdditionalCost.AnyNumberForCostReduction::class, AnyNumberForCostReductionCostKind)
        put(AdditionalCost.Forage::class, ForageCostKind)
        put(AdditionalCost.BlightOrPay::class, BlightOrPayCostKind)
        put(AdditionalCost.BlightVariable::class, BlightVariableCostKind)
        put(AdditionalCost.Behold::class, BeholdCostKind)
        put(AdditionalCost.ExileFromStorage::class, ExileFromStorageCostKind)
        put(AdditionalCost.ChooseEntity::class, ChooseEntityCostKind)
        put(AdditionalCost.Choice::class, ChoiceCostKind)
        put(AdditionalCost.OrPay::class, OrPayCostKind)
        put(AdditionalCost.Composite::class, CompositeCostKind)
    }

    /** Every leaf class with a registered kind — read by the coverage test. */
    fun registeredLeafTypes(): Set<KClass<*>> = kinds.keys

    private fun leafOf(cost: AdditionalCost): Any = if (cost is AdditionalCost.Atom) cost.atom else cost

    @Suppress("UNCHECKED_CAST")
    private fun kindOf(leaf: Any): SpellCostKind<Any> =
        kinds[leaf::class] as SpellCostKind<Any>?
            ?: error("No SpellCostKind registered for ${leaf::class.qualifiedName} — register one in SpellCosts")

    private inline fun <R> dispatch(cost: AdditionalCost, block: (SpellCostKind<Any>, Any) -> R): R {
        val leaf = leafOf(cost)
        return block(kindOf(leaf), leaf)
    }

    // ---------------------------------------------------------------------------------------------
    // Stages
    // ---------------------------------------------------------------------------------------------

    fun canPay(state: GameState, cost: AdditionalCost, payerId: EntityId, costHandler: CostHandler): Boolean =
        dispatch(cost) { kind, leaf -> kind.canPay(state, payerId, leaf, costHandler) }

    fun enumerate(env: SpellCostEnumeration, cost: AdditionalCost, offer: SpellCostOffer): Boolean =
        dispatch(cost) { kind, leaf -> kind.enumerate(env, leaf, offer) }

    /**
     * Enumerates every cost in [costs] into one [SpellCostOffer] — composites flattened one level,
     * as a spell's printed list is — and reports whether all of them are payable. Every cost is
     * visited even after one fails, so the offer is complete either way.
     */
    fun enumerateAll(env: SpellCostEnumeration, costs: List<AdditionalCost>, offer: SpellCostOffer): Boolean {
        var payable = com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment.canAffordSpell(env.state, env.playerId, costs, env.castCardId)
        val counted = resolveCounts(costs, env.state, env.playerId, env.predicateEvaluator)
        for (cost in counted.flatMap { if (it is AdditionalCost.Composite) it.steps else listOf(it) }) {
            if (!enumerate(env, cost, offer)) payable = false
        }
        return payable
    }

    fun candidates(env: SpellCostEnumeration, cost: AdditionalCost): List<EntityId> =
        dispatch(cost) { kind, leaf -> kind.candidates(env, leaf) }

    fun selectionCount(cost: AdditionalCost): Int =
        dispatch(cost) { kind, leaf -> kind.selectionCount(leaf) }

    fun canPayFrom(env: SpellCostEnumeration, cost: AdditionalCost, candidates: List<EntityId>): Boolean =
        dispatch(cost) { kind, leaf -> kind.canPayFrom(env, leaf, candidates) }

    fun present(env: SpellCostEnumeration, cost: AdditionalCost, candidates: List<EntityId>): Pair<String, AdditionalCostData>? =
        dispatch(cost) { kind, leaf -> kind.present(env, leaf, candidates) }

    fun selectionSupplied(cost: AdditionalCost, payment: AdditionalCostPayment?): Boolean =
        payment != null && dispatch(cost) { kind, leaf -> kind.selectionSupplied(leaf, payment) }

    /**
     * The ways [cost] can be paid, as what each takes from the payment lists ([PaymentChannel]). An
     * either/or offers its mana half (taking nothing) first, then its non-mana half's draws; a
     * composite takes what all its steps take.
     */
    fun draws(cost: AdditionalCost): List<Draw> = when (cost) {
        is AdditionalCost.OrPay -> NO_DRAWS + draws(cost.cost).filter { it.isNotEmpty() }
        is AdditionalCost.Composite -> cost.steps.fold(NO_DRAWS) { acc, step ->
            acc.flatMap { a -> draws(step).map { b -> merge(a, b) } }
        }
        is AdditionalCost.Choice -> NO_DRAWS
        else -> dispatch(cost) { kind, leaf -> kind.draws(leaf) }
    }

    private fun merge(a: Draw, b: Draw): Draw = (a.keys + b.keys).associateWith { channel ->
        val x = a[channel]
        val y = b[channel]
        when {
            channel !in a -> y
            channel !in b -> x
            x == null || y == null -> null
            else -> x + y
        }
    }

    /**
     * Whether each [AdditionalCost.OrPay] in [costs] (flattened) is paid by its non-mana half. When
     * the half draws from a payment list another of [costs] also fills (an escape exile beside
     * "exile two cards … or pay {1}{W}", a forage Food beside "sacrifice a creature or pay {3}"),
     * the half is taken only if the list holds its objects on top of everyone else's
     * ([SharedPayment.interpret]); otherwise, as ever, when the payment fills its field at all.
     */
    fun orPayHalvesTaken(costs: List<AdditionalCost>, payment: AdditionalCostPayment?): Map<Int, Boolean> {
        val flat = flattenComposites(costs)
        val choice = SharedPayment.interpret(flat.map(::draws), payment)
        return flat.withIndex().filter { it.value is AdditionalCost.OrPay }.associate { (i, cost) ->
            val half = (cost as AdditionalCost.OrPay).cost
            // A half that fills no shared list ("pay 2 life") has nothing to count: its field says.
            val counted = choice != null && draws(half).any { it.isNotEmpty() }
            i to if (counted) choice!![i] > 0 else selectionSupplied(half, payment)
        }
    }

    /**
     * Each of [costs]' share of [payment] ([SharedPayment.apportion]): the whole payment for a cost
     * no other cost shares a payment list with, else only the objects it pays with. [check] judges
     * which objects a cost accepts.
     */
    fun shares(check: SpellCostCheck, costs: List<AdditionalCost>): List<AdditionalCostPayment?> =
        SharedPayment.apportion(costs, costs.map(::draws), check.payment) { cost, share ->
            validate(check.sharing(share), cost) == null
        }

    /**
     * The values of X the caster can announce for the costs [announcement] owes, or null when none of
     * them has an X. All of a spell's X are one number (CR 107.3), so they must agree on it.
     */
    fun announceableX(announcement: SpellCostAnnouncement): AnnounceableX? =
        announcement.owed.mapNotNull { cost -> dispatch(cost) { kind, leaf -> kind.announceableX(announcement, leaf) } }
            .reduceOrNull(AnnounceableX::intersect)

    /** [payment] with the announced [x] recorded for those of [costs] that are paid by an amount. */
    fun announceX(costs: List<AdditionalCost>, x: Int, payment: AdditionalCostPayment?): AdditionalCostPayment? {
        val recorded = flattenComposites(costs).fold(payment ?: AdditionalCostPayment.NONE) { acc, cost ->
            dispatch(cost) { kind, leaf -> kind.announceX(leaf, x, acc) }
        }
        return recorded.takeIf { payment != null || it != AdditionalCostPayment.NONE }
    }

    fun selection(announcement: SpellCostAnnouncement, cost: AdditionalCost): SpellCostSelection? =
        dispatch(cost) { kind, leaf -> kind.selection(announcement, leaf) }

    fun validate(check: SpellCostCheck, cost: AdditionalCost): String? =
        dispatch(cost) { kind, leaf -> kind.validate(check, leaf) }

    fun lifeToPay(check: SpellCostCheck, cost: AdditionalCost): Int =
        dispatch(cost) { kind, leaf -> kind.lifeToPay(check, leaf) }

    fun pay(ledger: SpellCostLedger, cost: AdditionalCost): String? =
        dispatch(cost) { kind, leaf -> kind.pay(ledger, leaf) }

    fun payAfterMana(cost: AdditionalCost): Boolean =
        dispatch(cost) { kind, leaf -> kind.payAfterMana(leaf) }

    fun paysUnprompted(cost: AdditionalCost): Boolean =
        dispatch(cost) { kind, leaf -> kind.paysUnprompted(leaf) }

    // ---------------------------------------------------------------------------------------------
    // The cost tree: composites and the costs that offer the caster a choice of legs
    // ---------------------------------------------------------------------------------------------

    /** Reject forged branch identities before reduction can fall back to another cost. */
    fun validateChoiceDeclarations(
        costs: List<AdditionalCost>,
        choices: Map<com.wingedsheep.sdk.scripting.ChoiceSlot, Int>,
    ): String? {
        if (choices.isEmpty()) return null
        val declared = flattenComposites(costs).filterIsInstance<AdditionalCost.Choice>()
        for ((slot, index) in choices) {
            val choice = declared.singleOrNull { it.choiceSlot == slot }
                ?: return "Unknown or ambiguous additional-cost choice: $slot"
            if (index !in choice.options.indices) return "Invalid additional-cost branch: $index"
        }
        return null
    }

    /**
     * The X ceiling [costs] put on an offer to cast [castCardId] when they themselves read X — "pay X
     * energy", "remove X counters from among …", "sacrifice X creatures", "discard X cards" —
     * independent of any `{X}` in the mana cost; null when none does.
     */
    fun additionalCostMaxX(
        env: SpellCostEnumeration,
        costs: List<AdditionalCost>,
        /** Whether this cast's mana cost has an `{X}`, which an "exile X cards" cost then shares. */
        manaHasX: Boolean,
        /** The spell's own additional costs, when its mana cost prints an `{X}` this cast doesn't pay ([xIsZero]). */
        beside: List<AdditionalCost>? = null,
    ): Int? {
        val asked = flattenComposites(costs).filter { cost -> dispatch(cost) { kind, leaf -> kind.offersX(leaf, manaHasX) } }
        if (asked.isEmpty()) return null
        val announcement = SpellCostAnnouncement(env, CastSpell(env.playerId, env.castCardId), costs)
        val x = asked.mapNotNull { cost -> dispatch(cost) { kind, leaf -> kind.announceableX(announcement, leaf) } }
            .reduceOrNull(AnnounceableX::intersect) ?: return null
        return if (beside != null && xIsZero(announcement, beside)) 0 else x.max.coerceAtLeast(0)
    }

    /**
     * Whether X can only be 0 for a cast that doesn't pay the `{X}` in the spell's mana cost (CR
     * 107.3b): it can, unless the cost paid instead has an X itself ("Flashback—Remove X loyalty
     * counters"). [own] are the additional costs the spell prints, which aren't that cost.
     */
    fun xIsZero(announcement: SpellCostAnnouncement, own: List<AdditionalCost>): Boolean {
        val printed = flattenComposites(own)
        return announcement.owed.none { cost ->
            cost !in printed && dispatch(cost) { kind, leaf -> kind.announceableX(announcement, leaf) } != null
        }
    }

    /** Expand [AdditionalCost.Composite] wrappers so every cost in the list stands on its own. */
    fun flattenComposites(costs: List<AdditionalCost>): List<AdditionalCost> =
        costs.flatMap { if (it is AdditionalCost.Composite) flattenComposites(it.steps) else listOf(it) }

    /**
     * Reduce each cost that offers the caster a *choice of legs* to the leg they actually took, so
     * every downstream stage handles a plain cost with no alternatives awareness.
     *
     * Cost-vs-cost ([AdditionalCost.Choice]) reduces to the single option being paid:
     *  1. the explicitly declared branch for a named choice (validated before reduction); else
     *  2. the option whose [AdditionalCostPayment] field the client populated — a normal cast, where
     *     each option surfaced as its own legal action so exactly one field is filled; else
     *  3. the first option payable from the current board — server-initiated free/AI casts arrive with
     *     no payment (mirrors `ForageCostResolver`'s engine-direct fallback); else
     *  4. the first option (nothing payable — downstream validation/selection then rejects the cast).
     *
     * Cost-vs-mana ([AdditionalCost.OrPay]) reduces to its leg cost when the caster populated that
     * cost's payment field — or, when another cost fills the same field, when the field holds the
     * leg's objects on top of the others' ([orPayHalvesTaken]) — and to *nothing* otherwise: declining the leg means they took the pay
     * path, whose only consequence — the extra mana — is already part of the spell's cost: the
     * totaller prices the [CostLeg] the payment announces ([CostLegs.paidBy]). Paying the leg then runs through that cost's ordinary kind, so the
     * or-pay shape needs no validation or payment code of its own.
     *
     * Composite steps are flattened on the way in and out, so an alternative nested inside a
     * composite is reduced (and priced) like a top-level one.
     *
     * An announced [leg] (`CastSpell.costLeg`) decides every either/or by itself: its Choice
     * options and the or-pay halves it takes instead of mana, before anything is paid.
     */
    fun reduceAlternatives(
        costs: List<AdditionalCost>,
        state: GameState,
        playerId: EntityId,
        payment: AdditionalCostPayment?,
        costHandler: CostHandler,
        choices: Map<com.wingedsheep.sdk.scripting.ChoiceSlot, Int> = emptyMap(),
        leg: CostLeg? = null,
    ): List<AdditionalCost> {
        val declared = if (leg == null) choices else leg.choices + choices
        val withChoices = flattenComposites(flattenComposites(costs).map { cost ->
            if (cost !is AdditionalCost.Choice) cost
            else cost.choiceSlot?.let { declared[it] }?.let { cost.options.getOrNull(it) }
                ?: leg?.let { l -> cost.options.firstOrNull { it in l.options } }
                ?: cost.options.firstOrNull { selectionSupplied(it, payment) }
                ?: cost.options.firstOrNull { canPay(state, it, playerId, costHandler) }
                ?: cost.options.first()
        })
        val taken = orPayHalvesTaken(withChoices, payment)
        return withChoices.flatMapIndexed { i, cost ->
            when (cost) {
                is AdditionalCost.OrPay ->
                    if (leg?.let { cost.cost in it.insteadOfMana } ?: (taken[i] == true)) listOf(cost.cost) else emptyList()
                else -> listOf(cost)
            }
        }.let(::flattenComposites)
    }
}
