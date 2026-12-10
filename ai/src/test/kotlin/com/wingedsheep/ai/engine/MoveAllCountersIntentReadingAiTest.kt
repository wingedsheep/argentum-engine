package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.collections.shouldContain

/**
 * Moving every counter a permanent holds onto a creature
 * ([com.wingedsheep.sdk.scripting.effects.MoveAllCountersEffect]) is a pump where they land; when
 * the source is a chosen target too (Fate Transfer), its -1/-1 counters can be pushed onto an
 * opposing creature, and the spell is removal as well. The Ozolith only ever hands on its own
 * stored counters, so it stays a pump.
 *
 * Unread, Fate Transfer's intent was "nothing to read".
 */
class MoveAllCountersIntentReadingAiTest : ScenarioTestBase() {
    init {
        test("Fate Transfer reads as a pump and as removal") {
            val card = cardRegistry.getCard("Fate Transfer")!!
            CardIntentAnalyzer.analyzeEffect(card.script.spellEffect!!, card.script.targetRequirements).tags shouldContainAll
                listOf(IntentTag.PUMP, IntentTag.REMOVAL)
        }

        test("The Ozolith's combat move is a pump, not removal") {
            val trigger = cardRegistry.getCard("The Ozolith")!!.script.triggeredAbilities.last()
            val tags = CardIntentAnalyzer.analyzeEffect(trigger.effect, listOfNotNull(trigger.targetRequirement)).tags
            tags shouldContain IntentTag.PUMP
            tags shouldNotContain IntentTag.REMOVAL
        }
    }
}
