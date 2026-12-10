package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * "All permanents are enchantments in addition to their other types" (Enchanted Evening): a
 * board-wide card-type rewrite reads as [IntentTag.RECOLOR], the characteristic-rewriting tag a
 * board-wide recolor already earns. Unread, Enchanted Evening was "abilities not recognised" and
 * an unreadable permanent.
 *
 * A type grant on the source (Invasion of Zendikar's land back face) and an animation
 * (March of the Machines' CREATURE grant) keep their own readings.
 */
class BoardWideTypeGrantReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a board-wide type grant reads as a characteristic rewrite") {
            listOf("Enchanted Evening", "Encroaching Mycosynth").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.RECOLOR }
            }
        }

        test("an animation is not a type rewrite") {
            CardIntentAnalyzer.analyze(card("March of the Machines")).tags shouldNotContain IntentTag.RECOLOR
        }

        test("a land grant is not a type rewrite") {
            CardIntentAnalyzer.analyze(card("Ashaya, Soul of the Wild")).tags shouldNotContain IntentTag.RECOLOR
        }

        test("Enchanted Evening is understood, in hand and on the battlefield") {
            AiCardRating.of(card("Enchanted Evening"), listOf("SHM")).intent.unrecognised shouldBe false
            CardIntentAnalyzer.analyzeInPlay(card("Enchanted Evening")).staticPriorValue shouldBeGreaterThan
                CardIntent.UNKNOWN.staticPriorValue
        }
    }
}
