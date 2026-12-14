package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeLessThan

/**
 * "This creature can't attack if it attacked during your last turn" (Giant Turtle): a creature's own
 * attack restriction is a drawback. Unread, the card was "abilities not recognised" and its draft
 * heuristic priced it as the same body without the clause.
 */
class SelfAttackRestrictionReadingAiTest : ScenarioTestBase() {

    init {
        test("a creature's own can't-attack clause reads as a drawback and costs it draft value") {
            val turtle = cardRegistry.requireCard("Giant Turtle")
            val intent = CardIntentAnalyzer.analyze(turtle)
            intent.tags shouldContain IntentTag.COMBAT_RESTRICTION

            val vanilla = turtle.copy(script = turtle.script.copy(staticAbilities = emptyList()))
            LimitedCardRater.heuristicRate(turtle) shouldBeLessThan LimitedCardRater.heuristicRate(vanilla)
        }
    }
}
