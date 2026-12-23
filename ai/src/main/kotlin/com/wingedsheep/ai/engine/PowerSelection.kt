package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.sdk.model.EntityId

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
