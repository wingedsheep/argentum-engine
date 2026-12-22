package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class MirageCardReadingTest : ScenarioTestBase() {
    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("making an unblocked creature blocked should target the opposing attacker") {
            intents.spellTargetPolarities("Dazzling Beauty") shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("destroying a target and tracking its controller is removal") {
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Kaervek's Purge")!!).tags shouldContain IntentTag.REMOVAL
        }

        test("a separate payment for each card in hand can still force discards") {
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Sirocco")!!).tags shouldContain IntentTag.DISCARD
            intents.spellTargetPolarities("Sirocco") shouldBe listOf(TargetPolarity.HARMFUL)
        }

        test("a growing Aura that eventually destroys the host can enchant either side") {
            intents.spellTargetPolarities("Consuming Ferocity") shouldBe listOf(TargetPolarity.FLEXIBLE)
        }
    }
}
