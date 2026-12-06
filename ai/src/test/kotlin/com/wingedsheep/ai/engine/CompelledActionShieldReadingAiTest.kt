package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * "Spells and abilities your opponents control can't cause you to sacrifice permanents" (Tajuru
 * Preserver, Sigarda, Host of Herons): edicts and annihilator aimed at its controller come to
 * nothing — a shield over their permanents. Unread, the static was "abilities not recognised" and
 * the draft heuristic priced Tajuru Preserver as a vanilla 2/1.
 */
class CompelledActionShieldReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("an opponents-can't-make-you-sacrifice static reads as protection") {
            listOf("Tajuru Preserver", "Sigarda, Host of Herons").forEach { name ->
                withClue(name) {
                    CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.PROTECTION
                    card(name).script.staticAbilities
                        .filterIsInstance<com.wingedsheep.sdk.scripting.OpponentsCantCauseYouTo>()
                        .map { IntentTag.PROTECTION in CardIntentAnalyzer.staticTags(it) } shouldBe listOf(true)
                }
            }
        }

        test("the draft heuristic prices Tajuru Preserver's static above its bare body") {
            val terms = LimitedCardRater.explain(card("Tajuru Preserver")).heuristic
            withClue("terms: $terms") {
                terms.single { it.part.startsWith("Static") }.value shouldBeGreaterThan 0.0
            }
        }
    }
}
