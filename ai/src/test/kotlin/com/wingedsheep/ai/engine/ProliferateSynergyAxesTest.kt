package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.mbs.cards.PlaguemawBeast
import com.wingedsheep.mtg.sets.definitions.mbs.cards.SpreadTheSickness
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * Proliferate adds only to counters already down, so it pays off what the +1/+1-counter axis feeds —
 * on a spell (Spread the Sickness) as much as on an activated ability (Plaguemaw Beast).
 */
class ProliferateSynergyAxesTest : FunSpec({

    test("a proliferating spell rewards the +1/+1-counter axis") {
        SynergyAxes.of(SpreadTheSickness).rewards shouldContain SynergyAxis.PLUS_COUNTERS
    }

    test("a proliferating activated ability rewards the +1/+1-counter axis") {
        SynergyAxes.of(PlaguemawBeast).rewards shouldContain SynergyAxis.PLUS_COUNTERS
    }

    test("proliferate is a payoff, not a feeder") {
        SynergyAxes.of(SpreadTheSickness).feeds shouldNotContain SynergyAxis.PLUS_COUNTERS
    }
})
