package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.definitions.gn2.cards.HighcliffFelidar
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

class OpponentSelectionReadingAiTest : FunSpec({
    test("choosing one victim from each opponent's strongest creatures is spot removal") {
        val trigger = HighcliffFelidar.script.triggeredAbilities.single()
        val tags = CardIntentAnalyzer.analyzeEffect(trigger.effect).tags
        tags shouldContain IntentTag.REMOVAL
        tags shouldNotContain IntentTag.SWEEPER
    }
})
