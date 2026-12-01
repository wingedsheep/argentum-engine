package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.DamageToYouAsThoughInfect
import com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "You don't lose the game for having 0 or less life" (Phyrexian Unlife, Lich) shields its
 * controller from damage and drain finishing them off. Unread, Phyrexian Unlife's statics were
 * "abilities not recognised" and the card read as a blank enchantment.
 */
class CantLoseFromLifeReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("the don't-lose-for-0-life static reads as protection") {
            CardIntentAnalyzer.staticTags(GrantCantLoseGameFromLife) shouldContain IntentTag.PROTECTION
            listOf("Phyrexian Unlife", "Lich").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.PROTECTION }
            }
        }

        test("damage as though it had infect is the shield's price, not a plan of its own") {
            CardIntentAnalyzer.staticTags(DamageToYouAsThoughInfect) shouldBe emptySet()
        }
    }
}
