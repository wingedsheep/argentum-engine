package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan

/**
 * "Cards in graveyards lose all abilities" (Yixlid Jailer). Read as the battlefield form of
 * `LoseAllAbilities`, it would be an answer to creatures, or nothing; it is graveyard hate.
 */
class GraveyardAbilityRemovalReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")

    init {
        test("Yixlid Jailer reads as graveyard hate, not as an answer to a creature") {
            val tags = CardIntentAnalyzer.analyze(card("Yixlid Jailer")).tags
            tags shouldContain IntentTag.GRAVEYARD_HATE
            tags shouldNotContain IntentTag.NEUTRALIZE
        }

        test("an Aura that strips a creature keeps its reading") {
            val tags = CardIntentAnalyzer.analyze(card("Lignify")).tags
            tags shouldContain IntentTag.NEUTRALIZE
            tags shouldNotContain IntentTag.GRAVEYARD_HATE
        }

        test("Yixlid Jailer is worth more in play than its body alone") {
            val jailer = card("Yixlid Jailer")
            CardIntentAnalyzer.analyze(jailer).staticPriorValue shouldBeGreaterThan
                CardIntentAnalyzer.analyze(card("Grizzly Bears")).staticPriorValue
        }

        test("Yixlid Jailer is drafted above the same body without the ability") {
            val jailer = card("Yixlid Jailer")
            val vanilla = jailer.copy(script = jailer.script.copy(staticAbilities = emptyList()))
            LimitedCardRater.heuristicRate(jailer) shouldBeGreaterThan LimitedCardRater.heuristicRate(vanilla)
        }
    }
}
