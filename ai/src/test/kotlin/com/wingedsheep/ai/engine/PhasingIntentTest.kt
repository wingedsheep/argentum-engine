package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class PhasingIntentTest : ScenarioTestBase() {
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("self phasing protects the creature") {
            (IntentTag.PROTECTION in intents.forName("Rainbow Efreet")!!.tags) shouldBe true
        }

        test("Vanishing protects the creature its controller chooses to enchant") {
            intents.spellTargetPolarities("Vanishing") shouldBe listOf(TargetPolarity.BENEFICIAL)
        }

        test("a temporary ban on attacks protects the player") {
            (IntentTag.PROTECTION in intents.forName("Peace Talks")!!.tags) shouldBe true
        }
    }
}
