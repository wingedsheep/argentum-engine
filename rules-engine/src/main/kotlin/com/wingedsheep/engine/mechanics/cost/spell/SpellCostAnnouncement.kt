package com.wingedsheep.engine.mechanics.cost.spell

import com.wingedsheep.engine.core.AdditionalCostSelectionKind
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction

/**
 * A cast whose costs are still being announced (CR 601.2b): what each cost needs to say which X it
 * allows ([SpellCostKind.announceableX]) and what its player still has to choose
 * ([SpellCostKind.selection]).
 */
class SpellCostAnnouncement(
    val env: SpellCostEnumeration,
    val action: CastSpell,
    costs: List<AdditionalCost>,
    /** Prices the life other costs take; an offer, which bounds no life by it, has none. */
    private val costHandler: CostHandler? = null,
) {
    /** Every additional cost the cast owes, composites opened. */
    val owed: List<AdditionalCost> = SpellCosts.flattenComposites(costs)

    private val payment get() = action.additionalCostPayment ?: AdditionalCostPayment.NONE

    private fun others(leaf: Any) = owed.filterNot { it === leaf || (it is AdditionalCost.Atom && it.atom === leaf) }

    /** Life the costs other than [cost] take: what is left of the life total is all [cost] can have (CR 119.4). */
    fun lifeOwedBeside(cost: Any): Int {
        val handler = costHandler ?: return 0
        val check = SpellCostCheck(env.state, action, handler, env.predicateEvaluator)
        return others(cost).sumOf { SpellCosts.lifeToPay(check, it) }
    }

    /**
     * How many of [pool] can go to [cost] when every fixed selection the cast also owes is paid (CR
     * 601.2h): one object can't be discarded, sacrificed, exiled or returned twice, nor tapped twice,
     * so what the other costs can't take from outside [pool] comes off.
     */
    fun spare(cost: Any, pool: List<EntityId>, taps: Boolean = false): Int {
        val inPool = pool.toSet()
        return pool.size - others(cost).sumOf { other ->
            val takes = SpellCosts.draws(other).singleOrNull().orEmpty()
                .filterKeys { (it == PaymentChannel.TAPPED) == taps }.values.sumOf { it ?: 0 }
            if (takes == 0) 0
            else (takes - SpellCosts.candidates(env, other).count { it !in inPool }).coerceAtLeast(0)
        }
    }

    /** [pool] without the spell itself (CR 601.2a) and what has already been chosen for this cast's costs. */
    fun unspent(pool: List<EntityId>, taps: Boolean = false): List<EntityId> {
        val variableTaps = owed.any { ((it as? AdditionalCost.Atom)?.atom as? CostAtom.VariablePermanents)?.action == PermanentCostAction.TAP }
        val spent = with(payment) {
            if (taps) tappedPermanents
            else sacrificedPermanents + discardedCards + exiledCards + bouncedPermanents
        } + payment.variableCostPermanents.orEmpty().takeIf { variableTaps == taps }.orEmpty()
        return pool.filter { it != env.castCardId && it !in spent }
    }
}

/**
 * The values of X a cost lets the caster announce: every number in [range], or only those in [only]
 * ("sacrifice a permanent with mana value X"). None at all when the cost can't be paid.
 */
class AnnounceableX(private val range: IntRange, private val only: Set<Int>? = null) {
    val isEmpty: Boolean get() = only?.none { it in range } ?: range.isEmpty()
    val min: Int get() = values?.minOrNull() ?: range.first
    val max: Int get() = values?.maxOrNull() ?: range.last

    /** The values one by one, when they aren't simply every number from [min] to [max]. */
    val values: List<Int>? get() = only?.filter { it in range }?.sorted()

    operator fun contains(x: Int) = x in range && (only == null || x in only)

    fun atMost(cap: Int) = AnnounceableX(range.first..minOf(range.last, cap), only)

    infix fun intersect(other: AnnounceableX) = AnnounceableX(
        maxOf(range.first, other.range.first)..minOf(range.last, other.range.last),
        if (only != null && other.only != null) only intersect other.only else only ?: other.only,
    )

    companion object {
        fun of(values: Set<Int>) = AnnounceableX(0..Int.MAX_VALUE, values)
    }
}

/**
 * What the caster of a spell an effect casts still has to choose to pay one of its costs: between
 * [min] and [max] of [options], recorded in the payment field of [kind].
 */
class SpellCostSelection(
    val kind: AdditionalCostSelectionKind,
    val min: Int,
    val max: Int,
    val options: List<EntityId>,
    /** What is asked, before "for <the spell>": "Choose 2 cards to discard". */
    val prompt: String,
    /** The size of the hidden zone [options] come from: skipping the question would give away which of its cards fit. */
    val hiddenPoolSize: Int? = null,
    /** For counters: what each option can give up, by kind. An option is then chosen once for each counter it gives. */
    val counters: Map<EntityId, Map<CounterType, Int>>? = null,
    /** What the chosen cards' mana values must add up to at least. */
    val minTotalManaValue: Int? = null,
) {
    constructor(
        kind: AdditionalCostSelectionKind, count: Int, options: List<EntityId>, prompt: String, hiddenPoolSize: Int? = null,
    ) : this(kind, count, count, options, prompt, hiddenPoolSize)

    companion object {
        /** "Choose 2 cards to [verb]". */
        fun prompt(count: Int, verb: String) = "Choose $count ${if (count > 1) "cards" else "card"} to $verb"
    }
}
