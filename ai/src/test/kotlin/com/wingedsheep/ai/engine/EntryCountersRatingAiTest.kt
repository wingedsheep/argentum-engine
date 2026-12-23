package com.wingedsheep.ai.engine

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

/**
 * "This creature enters with four +1/+1 counters on it" (Phantom Wurm, a printed 2/0): the draft
 * heuristic rates the 6/4 it is in play, and its counter-spending damage shield on top. Unread, it
 * was priced as two stats for six mana, below any vanilla body.
 */
class EntryCountersRatingAiTest : ScenarioTestBase() {

    private fun terms(name: String) = LimitedCardRater.explain(cardRegistry.requireCard(name)).heuristic

    private fun shield(name: String) =
        terms(name).filter { it.part.startsWith("Replacement effect") }.sumOf { it.value }

    init {
        test("Phantom Wurm is drafted over the same body without the shield") {
            val phantom = terms("Phantom Wurm")
            val craw = terms("Craw Wurm")
            withClue("Phantom Wurm: $phantom, Craw Wurm: $craw") {
                phantom.first { it.part == "Base" }.value shouldBe craw.first { it.part == "Base" }.value
                phantom.sumOf { it.value } shouldBeGreaterThan craw.sumOf { it.value }
            }
        }

        test("-1/-1 and +1/+0 counters change the body too, each by their own amounts") {
            fun body(name: String) = terms(name).first { it.part == "Base" }.toString()
            // A 6/6 that enters with four -1/-1 counters, and a 0/4 with seven +1/+0 counters.
            body("Voracious Hatchling") shouldContain "4 stats"
            body("Clockwork Beast") shouldContain "11 stats"
        }

        test("a shield that spends as many counters as the damage is only toughness") {
            shield("Phantom Wurm") shouldBeGreaterThan 0.0
            shield("Magma Pummeler") shouldBe 0.0
        }
    }
}
