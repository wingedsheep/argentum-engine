package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan

/**
 * A standing "damage can't be prevented" — Leyline of Punishment, Sunspine Lynx — reads as
 * [IntentTag.PREVENTION_LOCK]: the opponent's fogs and damage shields stop blunting our damage.
 * Unread, Leyline of Punishment was "nothing to read" and sat on the board at the flat value of a
 * permanent nothing reads.
 */
class PreventionLockReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("damage can't be prevented reads as a prevention lock") {
            listOf("Leyline of Punishment", "Sunspine Lynx").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.PREVENTION_LOCK }
            }
        }

        test("in play, Leyline of Punishment is priced above a permanent nothing reads") {
            CardIntentAnalyzer.analyzeInPlay(card("Leyline of Punishment")).staticPriorValue shouldBeGreaterThan
                CardIntent.UNKNOWN.staticPriorValue
        }

        test("the draft heuristic gives the lock a replacement term") {
            val terms = LimitedCardRater.explain(card("Leyline of Punishment")).heuristic
            withClue("terms: $terms") {
                terms.filter { it.part.startsWith("Replacement effect") }.sumOf { it.value } shouldBeGreaterThan 0.0
            }
        }
    }
}
