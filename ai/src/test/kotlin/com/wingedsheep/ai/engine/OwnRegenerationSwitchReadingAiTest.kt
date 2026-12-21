package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.sdk.core.Keyword

/**
 * "{2}: This creature can't be regenerated this turn. Only your opponents may activate this
 * ability" (Clergy and Knight of the Holy Nimbus): a creature switching off its own regeneration
 * is the handle the card leaves its opponents, never something its controller aims or times — so
 * it needs no intent, and it is never read as removal of ours. What the body is worth in play
 * does read the static regeneration it switches off (and Mossbridge Troll's, which has no switch),
 * and the Knight's flanking.
 */
class OwnRegenerationSwitchReadingAiTest : ScenarioTestBase() {
    private fun card(name: String) = cardRegistry.getCard(name) ?: error("'$name' is not in the corpus")

    init {
        test("its own can't-be-regenerated switch is read, and is no removal") {
            for (name in listOf("Knight of the Holy Nimbus", "Clergy of the Holy Nimbus")) {
                val reading = AiReadingAudit.read(card(name))
                withClue("$name: $reading") { reading.readFully shouldBe true }
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldNotContain IntentTag.REMOVAL }
            }
        }

        test("regenerating whenever it would be destroyed is worth more than the bare body in play") {
            for (name in listOf("Knight of the Holy Nimbus", "Clergy of the Holy Nimbus", "Mossbridge Troll")) {
                withClue(name) {
                    CardIntentAnalyzer.analyzeInPlay(card(name)).staticPriorValue shouldBeGreaterThan
                        CardIntent.UNKNOWN.staticPriorValue
                }
            }
        }

        test("flanking adds to the body's value") {
            BoardPresence.creatureBodyValue(2, 2, setOf(Keyword.FLANKING.name), diminishingReturns = true) shouldBeGreaterThan
                BoardPresence.creatureBodyValue(2, 2, emptySet(), diminishingReturns = true)
        }
    }
}
