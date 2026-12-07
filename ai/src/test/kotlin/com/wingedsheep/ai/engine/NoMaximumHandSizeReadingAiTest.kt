package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * "You have no maximum hand size" — Spellbook's and Reliquary Tower's static, Praetor's Counsel's
 * and Enter the Infinite's one-shot grant — reads as [IntentTag.NO_HAND_SIZE_LIMIT]. Unread,
 * Spellbook was "abilities not recognised" and an unreadable permanent.
 *
 * What it changes is valuation, not a choice: the board evaluator prices Spellbook in play as a
 * static effect rather than the unreadable-permanent floor. (Spellbook costs {0}, so the AI casts
 * it with or without the tag; a cast puzzle proves nothing.)
 */
class NoMaximumHandSizeReadingAiTest : ScenarioTestBase() {
    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a no-maximum-hand-size grant reads as lifting the hand size") {
            listOf("Spellbook", "Reliquary Tower", "Praetor's Counsel", "Enter the Infinite").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.NO_HAND_SIZE_LIMIT }
            }
        }

        test("Spellbook is no longer flagged 'abilities not recognised'") {
            AiCardRating.of(card("Spellbook"), listOf("M10")).intent.unrecognised shouldBe false
        }

        test("Spellbook on the battlefield is valued as a static effect, not an unreadable permanent") {
            CardIntentAnalyzer.analyzeInPlay(card("Spellbook")).staticPriorValue shouldBeGreaterThan
                CardIntent.UNKNOWN.staticPriorValue
        }
    }
}
