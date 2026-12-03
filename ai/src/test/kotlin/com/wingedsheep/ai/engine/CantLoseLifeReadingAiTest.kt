package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.PlayersCantLoseLife
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "You can't lose life" ([PlayersCantLoseLife], the loss half of Platinum Emperion's "your life
 * total can't change") shields its controller from burn, drain and combat damage. Unread, the
 * Emperion's static was "abilities not recognised" and the card read as a vanilla 8/8.
 */
class CantLoseLifeReadingAiTest : ScenarioTestBase() {

    init {
        test("a can't-lose-life static over its controller, or every player, reads as protection") {
            CardIntentAnalyzer.staticTags(PlayersCantLoseLife(Player.You)) shouldContain IntentTag.PROTECTION
            CardIntentAnalyzer.staticTags(PlayersCantLoseLife(Player.Each)) shouldContain IntentTag.PROTECTION
            CardIntentAnalyzer.analyze(cardRegistry.getCard("Platinum Emperion")!!).tags shouldContain
                IntentTag.PROTECTION
        }

        test("one over the opponents alone is a price, not a plan") {
            CardIntentAnalyzer.staticTags(PlayersCantLoseLife(Player.EachOpponent)) shouldBe emptySet()
        }
    }
}
