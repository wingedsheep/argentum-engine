package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain

/**
 * Proliferate adds one more of each kind of counter already there (Viral Drake's activation): with
 * no +1/+1 counters down it grows nothing, so it cashes in the deck's +1/+1 counters the way
 * doubling or moving them does.
 */
class ProliferateCountersSynergyTest : FunSpec({

    fun card(name: String) = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == name }

    test("a proliferate ability rewards the +1/+1 counters axis") {
        SynergyAxes.of(card("Viral Drake")).rewards shouldContain SynergyAxis.PLUS_COUNTERS
    }
})
