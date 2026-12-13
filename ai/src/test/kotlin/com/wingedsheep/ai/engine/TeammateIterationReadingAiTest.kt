package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * A loop over teammates only — "each of your teammates creates a token that's a copy of this
 * enchantment" (Imperial Mask) — rebinds `you` to the teammate visited, so what the body makes is
 * theirs. Read as ours, the Mask was a token maker that fed our sacrifice outlets and was priced for
 * a second body in a two-player draft, where the loop visits nobody.
 */
class TeammateIterationReadingAiTest : ScenarioTestBase() {
    init {
        val mask = cardRegistry.getCard("Imperial Mask") ?: error("Imperial Mask is not registered")

        test("a teammate's tokens are not ours: no token maker tag, no token feed") {
            CardIntentAnalyzer.analyze(mask).tags shouldNotContain IntentTag.TOKEN_MAKER
            SynergyAxes.of(mask).feeds shouldNotContain SynergyAxis.TOKENS
        }

        test("the hexproof it gives us is still read") {
            CardIntentAnalyzer.analyze(mask).tags shouldContain IntentTag.PROTECTION
        }

        test("the draft rating gives the teammate loop no value") {
            LimitedCardRater.effectValue(mask.script.triggeredAbilities.single().effect) shouldBe 0.0
        }

        test("the audit counts the trigger as read: a teammate's gain, not a blank") {
            AiReadingAudit.read(mask).readFully shouldBe true
        }
    }
}
