package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.handlers.actions.spell.MAX_OPTIONAL_COST_REPEATS
import com.wingedsheep.engine.handlers.actions.spell.hasSplitRepeatableCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Enumerate repeatable additional costs in increasing total payment count. Extend only affordable
 * plans, in ability order, so each split is visited once. Equal replicate costs are interchangeable:
 * paying one twice and paying two once each have different triggers, but swapping two identical
 * grants never needs an extra menu entry.
 */
internal class OptionalCostMenu(private val costs: List<KeywordAbility.OptionalAdditionalCost>) {
    private val repeatable = costs.any { it.multi }
    private val slots = if (costs.hasSplitRepeatableCost()) costs.size else 1
    private val replicate = costs.first().declaredSlot == ChoiceSlot.REPLICATED
    private val previous = IntArray(slots) { index ->
        if (replicate) (index - 1 downTo 0).firstOrNull {
            costs[it].manaCost == costs[index].manaCost && costs[it].additionalCost == costs[index].additionalCost
        } ?: -1 else -1
    }
    private val pending = ArrayDeque<Plan>()
    private var offered = 0

    init {
        offerMore(Plan(List(slots) { 0 }))
    }

    class Plan(val amounts: List<Int>) {
        val total = amounts.sum()
        val second = if (amounts.size == 2) amounts[1] else 0
        val counts = if (amounts.size > 2) amounts else emptyList()
        val extra = if (counts.isEmpty()) null else AdditionalCostPayment(replicatePayments = counts)
    }

    fun next(): Plan? = pending.removeFirstOrNull()

    fun offerMore(plan: Plan) {
        if ((!repeatable && plan.total > 0) || plan.total >= MAX_OPTIONAL_COST_REPEATS) return
        val start = plan.amounts.indexOfLast { it > 0 }.coerceAtLeast(0)
        for (index in start until slots) {
            // Bound menu growth even if all replicate payments are free.
            if (replicate && offered >= MAX_OPTIONAL_COST_REPEATS) break
            val prior = previous[index]
            if (prior >= 0 && plan.amounts[index] >= plan.amounts[prior]) continue
            pending += Plan(plan.amounts.toMutableList().apply { this[index]++ })
            offered++
        }
    }

    fun label(name: String, plan: Plan): String {
        if (slots == 1) return if (repeatable) "$name ×${plan.total}" else name
        val prefix = if (replicate) "Replicate " else ""
        return prefix + plan.amounts.mapIndexedNotNull { index, count ->
            if (count == 0) return@mapIndexedNotNull null
            val cost = costs[index]
            "${cost.manaCost?.toString() ?: cost.additionalCost?.description} ×$count"
        }.joinToString(" + ")
    }
}
