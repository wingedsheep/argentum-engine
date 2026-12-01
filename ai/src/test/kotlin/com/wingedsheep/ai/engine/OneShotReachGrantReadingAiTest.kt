package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "This creature gains reach until end of turn" (Death-Hood Cobra, Wall of Tanglecord): the AI
 * reads the one-shot reach grant as more blocks open to the creature — fliers it otherwise
 * couldn't block — not as an attacker's combat enhancement and not as nothing.
 */
class OneShotReachGrantReadingAiTest : ScenarioTestBase() {

    init {
        test("Death-Hood Cobra's reach activation reads as extra blocking") {
            val tags = CardIntentAnalyzer.analyze(cardRegistry.requireCard("Death-Hood Cobra")).tags
            tags shouldContain IntentTag.EXTRA_BLOCKING
            // Its deathtouch activation is still the combat edge it was.
            tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        }

        test("Wall of Tanglecord's reach activation reads as extra blocking, not a combat enhancement") {
            val tags = CardIntentAnalyzer.analyze(cardRegistry.requireCard("Wall of Tanglecord")).tags
            tags shouldContain IntentTag.EXTRA_BLOCKING
            tags shouldNotContain IntentTag.COMBAT_ENHANCEMENT
        }
    }
}
