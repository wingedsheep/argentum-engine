package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.sdk.model.EntityId

/** Prefer a high-value permanent, then cover missing types with as few other cards as possible. */
internal fun SelectCardsDecision.cardTypePayment(): List<EntityId> {
    val floor = minDistinctCardTypes ?: return emptyList()
    val types = options.associateWith { id ->
        cardInfo?.get(id)?.let { com.wingedsheep.sdk.core.TypeLine.parse(it.typeLine).cardTypes }.orEmpty()
    }
    val remaining = options.toMutableSet()
    val chosen = mutableListOf<EntityId>()
    val covered = mutableSetOf<com.wingedsheep.sdk.core.CardType>()
    while (remaining.isNotEmpty() && chosen.size < maxSelections) {
        val pick = remaining.maxBy { id ->
            val kinds = types.getValue(id)
            val value = if (chosen.isEmpty() && kinds.any { it.isPermanent }) {
                10 + (cardInfo?.get(id)?.manaCost?.let { com.wingedsheep.sdk.core.ManaCost.parse(it).cmc } ?: 0)
            } else 0
            value + kinds.count { it !in covered }
        }
        chosen += pick
        covered += types.getValue(pick)
        remaining -= pick
        if (covered.size >= floor && chosen.size >= minSelections) return chosen
    }
    return emptyList()
}

/** An optional sacrifice must either meet the entire power requirement or be declined. */
internal fun SelectCardsDecision.powerPayment(power: (EntityId) -> Int): List<EntityId> {
    val floor = minTotalPower ?: return emptyList()
    val payment = mutableListOf<EntityId>()
    var total = 0
    for (id in options.distinct().sortedByDescending(power).take(maxSelections)) {
        payment.add(id)
        total += power(id)
        if (total >= floor && payment.size >= minSelections) return payment
    }
    return emptyList()
}
