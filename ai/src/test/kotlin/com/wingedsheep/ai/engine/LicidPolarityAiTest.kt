package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class LicidPolarityAiTest : ScenarioTestBase() {
    init {
        val hosts = mapOf(
            "Leeching Licid" to TargetPolarity.HARMFUL,
            "Stinging Licid" to TargetPolarity.HARMFUL,
            "Enraging Licid" to TargetPolarity.BENEFICIAL,
            "Nurturing Licid" to TargetPolarity.BENEFICIAL,
            "Quickening Licid" to TargetPolarity.BENEFICIAL
        )
        for ((name, polarity) in hosts) {
            test("$name chooses a host according to what it does while attached") {
                val card = cardRegistry.requireCard(name)
                TargetPolarityAnalyzer.forAbility(card, card.activatedAbilities.first()) shouldBe listOf(polarity)
            }
        }
    }
}
