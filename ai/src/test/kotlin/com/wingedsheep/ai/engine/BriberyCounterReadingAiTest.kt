package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

/**
 * Gwafa Hazid's "put a bribery counter on target creature you don't control. Its controller draws a
 * card": creatures with bribery counters can't attack or block, so the counter is a lock aimed at
 * an opponent's creature, and the draw handed to its controller is the price.
 */
class BriberyCounterReadingAiTest : ScenarioTestBase() {
    init {
        test("a bribery counter is a curse on the creature that bears it") {
            val gwafa = cardRegistry.requireCard("Gwafa Hazid, Profiteer")
            TargetPolarityAnalyzer.forAbility(gwafa, gwafa.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.HARMFUL)
            AiReadingAudit.read(gwafa).readFully shouldBe true
        }
    }
}
