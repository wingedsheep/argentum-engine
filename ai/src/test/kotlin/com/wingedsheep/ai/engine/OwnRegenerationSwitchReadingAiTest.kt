package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "{2}: This creature can't be regenerated this turn. Only your opponents may activate this
 * ability" (Clergy and Knight of the Holy Nimbus): a creature switching off its own regeneration
 * is the handle the card leaves its opponents, never something its controller aims or times — so
 * it needs no intent, and it is never read as removal of ours.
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
    }
}
