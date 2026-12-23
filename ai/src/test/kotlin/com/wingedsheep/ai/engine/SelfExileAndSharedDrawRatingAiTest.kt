package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan

/**
 * What an effect does to our own side or to everyone is no one-sided payoff: "exile Norin" removes
 * our own creature, and "each player … draws seven cards" (Wheel of Fate) refills the opponent too.
 * A drain is the reverse case, a clock as well as a life gain.
 */
class SelfExileAndSharedDrawRatingAiTest : ScenarioTestBase() {

    private fun rate(name: String) = LimitedCardRater.heuristicRate(cardRegistry.requireCard(name))

    init {
        test("Norin the Wary exiling itself is not drafted as removal") {
            val card = cardRegistry.requireCard("Norin the Wary")
            val terms = LimitedCardRater.explain(card).heuristic
            withClue("$terms") {
                terms.filter { it.part.startsWith("Triggered ability") }.sumOf { it.value } shouldBeLessThan 0.4
            }
        }

        test("seven cards for each player are worth less than three for us alone") {
            val wheel = rate("Wheel of Fate")
            val concentrate = rate("Concentrate")
            withClue("Wheel of Fate $wheel, Concentrate $concentrate") {
                concentrate shouldBeGreaterThan wheel
            }
        }

        test("Urborg Syphon-Mage's drain is a clock and a life gain") {
            val intent = CardIntentAnalyzer.analyze(cardRegistry.requireCard("Urborg Syphon-Mage"))
            intent.tags shouldContainAll setOf(IntentTag.LIFEGAIN, IntentTag.DAMAGE_TO_PLAYERS)
        }
    }
}
