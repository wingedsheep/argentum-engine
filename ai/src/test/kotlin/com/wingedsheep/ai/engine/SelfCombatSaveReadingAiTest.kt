package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Whenever this creature becomes blocked, you may untap it and remove it from combat" (Gustcloak
 * Runner, Gustcloak Cavalier) and "whenever a creature you control becomes blocked, you may untap
 * that creature and remove it from combat" (Gustcloak Savior): our own creature pulled out of a
 * fight it drew — a save with no target and nothing to hold, which needs no intent. Removing an
 * opponent's attacker from combat stays read as neutralizing it.
 */
class SelfCombatSaveReadingAiTest : ScenarioTestBase() {
    private fun card(name: String) = cardRegistry.getCard(name) ?: error("'$name' is not in the corpus")

    init {
        test("a creature of ours leaving combat after it is blocked is read, and is no answer") {
            for (name in listOf("Gustcloak Runner", "Gustcloak Cavalier", "Gustcloak Savior")) {
                val reading = AiReadingAudit.read(card(name))
                withClue("$name: $reading") { reading.readFully shouldBe true }
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldNotContain IntentTag.NEUTRALIZE }
            }
        }

        test("removing the creature that attacks us from combat still neutralizes it") {
            CardIntentAnalyzer.analyze(card("Lost in the Woods")).tags shouldContain IntentTag.NEUTRALIZE
        }
    }
}
