package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.arb.cards.MarrowChomper
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain

/**
 * Devour (CR 702.82) sacrifices creatures as the permanent enters, so a devour creature is a
 * sacrifice outlet: it feeds the death axis the way a "sacrifice a creature" cost does, and the
 * deckbuilder sees its fodder and its death payoffs beside it.
 */
class DevourSynergyAxesTest : FunSpec({

    test("a printed creature devour feeds the death axis") {
        SynergyAxes.of(MarrowChomper).feeds shouldContain SynergyAxis.DEATH
    }
})
