package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Other creatures have base power and toughness 1/1" (Godhead of Awe): a battlefield-wide shrink
 * that reaches the opponent's creatures reads as [IntentTag.NEUTRALIZE] — every threat across the
 * table is left a 1/1. Unread, Godhead was "abilities not recognised", a 4/4 flier and nothing more.
 *
 * A shrink kept to our own side is a drawback, not an answer, and stays unread; the Aura form
 * (Frogify) keeps its reading.
 */
class BoardWideBaseShrinkReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a board-wide 1/1 base that reaches their creatures neutralizes them") {
            listOf("Godhead of Awe", "Frogify").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.NEUTRALIZE }
            }
            withClue("a whole board at once, never a one-card answer") {
                CardIntentAnalyzer.analyze(card("Godhead of Awe")).tags shouldContain IntentTag.SWEEPER
                CardIntentAnalyzer.analyze(card("Frogify")).tags shouldNotContain IntentTag.SWEEPER
            }
        }

        test("a 1/1 base kept to our own creatures is no answer") {
            val ownSide = card("Own Side Shrink Probe") {
                manaCost = "{2}"
                typeLine = "Enchantment"
                staticAbility {
                    ability = SetBasePowerToughnessStatic(1, 1, GroupFilter.OtherCreaturesYouControl)
                }
            }
            CardIntentAnalyzer.analyze(ownSide).tags shouldNotContain IntentTag.NEUTRALIZE
        }

        test("Godhead of Awe is no longer flagged 'abilities not recognised'") {
            AiCardRating.of(card("Godhead of Awe"), listOf("SHM")).intent.unrecognised shouldBe false
        }
    }
}
