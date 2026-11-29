package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "Return two target Zombie cards from your graveyard to your hand" spelled `Effects.ForEachTargetOf`
 * (Ghoulcaller's Chant) visits each pick as `IterationEntity`. Unread against its slot, the move to
 * hand read as a bounce — removal — though every card it moves comes out of our own graveyard.
 */
class ForEachTargetOfRecursionReadingAiTest : ScenarioTestBase() {

    private fun tags(name: String) = CardIntentAnalyzer.analyze(cardRegistry.getCard(name)!!).tags

    init {
        test("a for-each-target-of return from our graveyard is recursion, not removal") {
            tags("Ghoulcaller's Chant") shouldContain IntentTag.RECURSION
            tags("Ghoulcaller's Chant") shouldNotContain IntentTag.REMOVAL
        }
    }
}
