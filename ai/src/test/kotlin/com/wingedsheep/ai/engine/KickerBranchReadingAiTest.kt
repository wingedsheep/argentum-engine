package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * A kicker spell whose kicked cast replaces its effect wholesale (`kickerEffect`) does what that
 * branch does when paid for: Unstable Footing kicked deals 5 damage to target player or
 * planeswalker. Unread, the branch was invisible and the card was "nothing to read". Damage to a
 * "target player or planeswalker" slot (Skullcrack too) is a clock on the player, never creature
 * removal.
 */
class KickerBranchReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("the kicked branch of Unstable Footing is read") {
            val tags = CardIntentAnalyzer.analyze(card("Unstable Footing")).tags
            tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
            withClue("5 damage to a player or planeswalker can't answer a creature") {
                tags shouldNotContain IntentTag.REMOVAL
            }
        }

        test("damage to target player or planeswalker reads as damage to players") {
            withClue("Skullcrack") {
                CardIntentAnalyzer.analyze(card("Skullcrack")).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
            }
        }
    }
}
