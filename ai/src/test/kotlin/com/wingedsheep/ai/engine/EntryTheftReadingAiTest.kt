package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * A granted creature-entry controller redirect — Gather Specimens' "if a creature would enter
 * under an opponent's control this turn, it enters under your control instead". Read as stealing
 * the opponent's next creature (not their tokens only, and not removal aimed at them), and priced
 * by the draft heuristic rather than scored as an empty instant.
 */
class EntryTheftReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("Gather Specimens reads as stealing entering creatures") {
            val tags = CardIntentAnalyzer.analyze(card("Gather Specimens")).tags
            tags shouldContain IntentTag.ENTRY_THEFT
            withClue("the token-only reading stays Crafty Cutpurse's") { tags shouldNotContain IntentTag.TOKEN_THEFT }
        }

        test("Crafty Cutpurse keeps its token-only reading") {
            val tags = CardIntentAnalyzer.analyze(card("Crafty Cutpurse")).tags
            tags shouldContain IntentTag.TOKEN_THEFT
            tags shouldNotContain IntentTag.ENTRY_THEFT
        }

        test("it has no target, so it is not read as aimed at the opponent") {
            CardIntentAnalyzer.analyze(card("Gather Specimens")).affectsOpponent shouldBe false
        }

        test("the turn-long redirect is read as an entry shield needing no hold window") {
            val leaf = EffectWalker.leaves(card("Gather Specimens").script.spellEffect!!).first()
            ExpiringGrantWindow.stealsEntriesThisTurn(leaf) shouldBe true
        }

        test("Gather Specimens reads fully") {
            val reading = AiReadingAudit.read(card("Gather Specimens"))
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }

        test("the draft heuristic gives the theft a positive term") {
            val terms = LimitedCardRater.explain(card("Gather Specimens")).heuristic
            withClue("terms: $terms") {
                terms.sumOf { it.value } shouldBeGreaterThan 0.0
            }
        }
    }
}
