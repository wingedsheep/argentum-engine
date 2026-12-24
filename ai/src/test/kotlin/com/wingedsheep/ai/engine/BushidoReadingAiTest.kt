package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan

/**
 * Bushido, with a printed number (Numai Outcast) or a computed one (Fumiko the Lowblood), and "creatures
 * your opponents control attack each combat if able" used to read as nothing at all.
 */
class BushidoReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("bushido reads as a combat edge and lifts the draft rating") {
            listOf("Numai Outcast", "Fumiko the Lowblood").forEach { name ->
                val definition = card(name)
                CardIntentAnalyzer.analyze(definition).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
                LimitedCardRater.heuristicRate(definition) shouldBeGreaterThan
                    LimitedCardRater.heuristicRate(definition.copy(keywords = emptySet(), keywordAbilities = emptyList()))
            }
        }

        test("forcing the opponents' creatures to attack reads as a forced attack, forcing its own does not") {
            CardIntentAnalyzer.analyze(card("Fumiko the Lowblood")).tags shouldContain IntentTag.FORCED_ATTACK
            CardIntentAnalyzer.analyze(card("Juggernaut")).tags shouldNotContain IntentTag.FORCED_ATTACK
        }
    }
}
