package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

class ExileAndProtectionIntentReadingAiTest : ScenarioTestBase() {
    init {
        test("a basic land for the target's controller does not undo permanent exile") {
            val card = cardRegistry.getCard("Winds of Abandon")!!
            val tags = CardIntentAnalyzer.analyzeEffect(card.script.spellEffect!!, card.script.targetRequirements).tags
            tags shouldContain IntentTag.REMOVAL
            tags shouldContain IntentTag.EXILE_REMOVAL
            tags shouldNotContain IntentTag.RAMP
        }

        test("suspending a target removes it temporarily") {
            val card = cardRegistry.getCard("Suspend")!!
            val tags = CardIntentAnalyzer.analyzeEffect(card.script.spellEffect!!, card.script.targetRequirements).tags
            tags shouldContain IntentTag.REMOVAL
            tags shouldNotContain IntentTag.EXILE_REMOVAL
            tags shouldNotContain IntentTag.FREE_SPELL
        }

        test("protection can shield a creature from a colorless source") {
            val ability = cardRegistry.getCard("Giver of Runes")!!.script.activatedAbilities.single()
            CardIntentAnalyzer.analyzeEffect(ability.effect).tags shouldContain IntentTag.PROTECTION
        }
    }
}
