package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Floodchaser's and Streambed Aquitects' "target land becomes an Island until end of turn": on an
 * opponent's land it opens islandwalk or lifts Floodchaser's own attack restriction, on ours it fixes
 * colours. Either way the payoff is the board the simulation sees, so the slot stays either-way and
 * the retype needs no intent of its own.
 */
class LandRetypeAnyLandReadingAiTest : ScenarioTestBase() {
    init {
        test("retyping any target land to Island is read: either-way polarity, no intent needed") {
            for (name in listOf("Floodchaser", "Streambed Aquitects")) {
                val card = cardRegistry.requireCard(name)
                val retype = card.script.activatedAbilities.last()
                withClue(name) {
                    TargetPolarityAnalyzer.forAbility(card, retype) shouldBe listOf(TargetPolarity.FLEXIBLE)
                    AiReadingAudit.read(card).readFully shouldBe true
                }
            }
        }
    }
}
