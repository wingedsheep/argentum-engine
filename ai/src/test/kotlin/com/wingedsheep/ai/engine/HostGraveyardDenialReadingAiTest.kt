package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * A graveyard redirect scoped to an Aura's host — Wheel of Sun and Moon's "if a card would be put
 * into enchanted player's graveyard from anywhere, instead that card is … put on the bottom of that
 * player's library". Unread, its enchant-player slot was UNKNOWN and the card read "abilities not
 * recognised".
 */
class HostGraveyardDenialReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")

    init {
        test("Wheel of Sun and Moon's enchant-player slot is aimed at an opponent") {
            TargetPolarityAnalyzer.forSpell(card("Wheel of Sun and Moon")) shouldBe listOf(TargetPolarity.HARMFUL)
        }

        test("Wheel of Sun and Moon reads as graveyard hate") {
            CardIntentAnalyzer.analyze(card("Wheel of Sun and Moon")).tags shouldContain IntentTag.GRAVEYARD_HATE
        }
    }
}
