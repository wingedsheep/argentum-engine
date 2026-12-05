package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeLessThan

/**
 * "You can't win the game and your opponents can't lose the game" (Abyssal Persecutor) — the
 * can't-lose / can't-win statics pointed at the wrong players. Read as Platinum Angel's shield they
 * would have priced the drawback as protection; read as nothing, the card was "abilities not
 * recognised" and its pick a vanilla 6/6 flier's.
 */
class GameEndDenialReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("Abyssal Persecutor reads as denying its controller the game, not as protection") {
            val tags = CardIntentAnalyzer.analyze(card("Abyssal Persecutor")).tags
            tags shouldContain IntentTag.GAME_END_DENIAL
            tags shouldNotContain IntentTag.PROTECTION
        }

        test("Platinum Angel's same statics, pointed the usual way, stay a shield") {
            val tags = CardIntentAnalyzer.analyze(card("Platinum Angel")).tags
            tags shouldContain IntentTag.PROTECTION
            tags shouldNotContain IntentTag.GAME_END_DENIAL
        }

        test("the draft heuristic prices the drawback below the bare body") {
            val terms = LimitedCardRater.explain(card("Abyssal Persecutor")).heuristic
            val statics = terms.filter { it.part.startsWith("Static") }
            withClue("terms: $terms") {
                statics.sumOf { it.value } shouldBeLessThan 0.0
            }
        }
    }
}
