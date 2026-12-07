package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.collections.shouldContainAll

/**
 * Sen Triplets' turn-long grants, read by [CardIntentAnalyzer]: the activation ban and the hand
 * reveal granted onto the target opponent, and the "play lands and cast spells from that player's
 * hand" permission granted to its controller — their cards played as ours, read as card draw.
 */
class OpponentHandHijackReadingAiTest : ScenarioTestBase() {

    private fun tags(name: String) = CardIntentAnalyzer.analyze(cardRegistry.getCard(name)!!).tags

    init {
        test("Sen Triplets reads as cast ban, activation lock, hidden information and extra cards") {
            tags("Sen Triplets") shouldContainAll listOf(
                IntentTag.CAST_BAN, IntentTag.ACTIVATION_LOCK, IntentTag.HIDDEN_INFO, IntentTag.DRAW,
            )
        }
    }
}
