package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.handlers.actions.spell.MAX_OPTIONAL_COST_REPEATS
import com.wingedsheep.engine.handlers.actions.spell.hasSplitRepeatableCost
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Enumerate repeatable additional costs in increasing total payment count. Extend only affordable
 * plans, in ability order, so each split is visited once. Equal replicate costs can be grouped
 * unless paying costs could remove an ability before its trigger fires.
 */
internal class OptionalCostMenu(
    private val costs: List<KeywordAbility.OptionalAdditionalCost>,
    context: EnumerationContext,
    cardId: EntityId,
    card: CardDefinition,
) {
    private val repeatable = costs.any { it.multi }
    private val slots = if (costs.hasSplitRepeatableCost()) costs.size else 1
    private val replicate = costs.first().declaredSlot == ChoiceSlot.REPLICATED
    private val sources = if (replicate && slots > 1 && (card.script.additionalCosts.isNotEmpty() ||
        context.availableManaSources.any { it.requiresSacrifice || it.colorsRequiringSacrifice.isNotEmpty() })
    ) {
        GrantedKeywordResolver(context.cardRegistry).replicateSources(context.state, context.playerId, card, cardId)
            .mapIndexed { index, source ->
                val name = source?.visit?.let { context.state.getEntity(it.entityId)?.get<CardComponent>()?.name }
                "${name ?: "Instance"} #${index + 1}"
            }
    } else null
    private val previous = IntArray(slots) { index ->
        if (replicate && sources == null) (index - 1 downTo 0).firstOrNull {
            costs[it].manaCost == costs[index].manaCost && costs[it].additionalCost == costs[index].additionalCost
        } ?: -1 else -1
    }
    private val pending = ArrayDeque<Plan>()
    private var mixedOffers = 0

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
            // Keep every affordable count at each distinct rate. Bound only the extra ways
            // of splitting it, so a free spell with several grants cannot exhaust the menu
            // before a player can choose the desired number of copies.
            val mixed = replicate && plan.amounts[index] < plan.total
            if (mixed && mixedOffers >= MAX_OPTIONAL_COST_REPEATS) break
            val prior = previous[index]
            if (prior >= 0 && plan.amounts[index] >= plan.amounts[prior]) continue
            pending += Plan(plan.amounts.toMutableList().apply { this[index]++ })
            if (mixed) mixedOffers++
        }
    }

    fun label(name: String, plan: Plan): String {
        if (slots == 1) return if (repeatable) "$name ×${plan.total}" else name
        val prefix = if (replicate) "Replicate " else ""
        return prefix + plan.amounts.mapIndexedNotNull { index, count ->
            if (count == 0) return@mapIndexedNotNull null
            val cost = costs[index]
            val source = sources?.getOrNull(index)?.let { "$it " }.orEmpty()
            "$source${cost.manaCost?.toString() ?: cost.additionalCost?.description} ×$count"
        }.joinToString(" + ")
    }
}
