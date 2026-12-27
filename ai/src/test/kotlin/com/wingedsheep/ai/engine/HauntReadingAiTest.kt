package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class HauntReadingAiTest : ScenarioTestBase() {
    init {
        test("haunt can choose either side while the payoff still aims at opposing enchantments") {
            val card = cardRegistry.requireCard("Absolver Thrull")
            card.script.triggeredAbilities.map { ability ->
                TargetPolarityAnalyzer.forRequirements(ability.effect, ability.allTargetRequirements, source = card).single()
            } shouldBe listOf(TargetPolarity.HARMFUL, TargetPolarity.FLEXIBLE, TargetPolarity.HARMFUL)
            AiReadingAudit.read(card).readFully shouldBe true
        }
    }
}
