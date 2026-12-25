package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

class ConjureReadingAiTest : ScenarioTestBase() {
    private fun tags(name: String) = CardIntentAnalyzer.analyze(cardRegistry.requireCard(name)).tags

    init {
        test("immediate hand advantage depends on the destination of a conjured card") {
            val jet = tags("Jet Collector")
            jet shouldContain IntentTag.CONJURE
            jet shouldContain IntentTag.DRAW
            jet shouldNotContain IntentTag.TOKEN_MAKER

            val oracle = tags("Oracle of the Alpha")
            oracle shouldContain IntentTag.CONJURE
            oracle shouldNotContain IntentTag.DRAW
            oracle shouldNotContain IntentTag.TOKEN_MAKER
        }
    }
}
