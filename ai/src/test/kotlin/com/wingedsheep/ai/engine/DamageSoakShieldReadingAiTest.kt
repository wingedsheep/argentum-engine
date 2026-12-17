package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * An "instead" over damage to us whose whole rest is counters on the shield itself — Force Bubble's
 * "if damage would be dealt to you, put that many depletion counters on this enchantment instead" —
 * keeps the damage off us like a prevention shield, so it reads as protection. A rest that costs us
 * something else (Dralnu's "sacrifice that many permanents") and one over a creature's own damage
 * (Phytohydra — the combat simulation sees its body) are not a shield over us.
 */
class DamageSoakShieldReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("counters put on the shield instead of damage to us read as protection") {
            CardIntentAnalyzer.analyze(card("Force Bubble")).tags shouldContain IntentTag.PROTECTION
        }

        test("a damage replacement over the creature itself is no shield over us") {
            listOf("Phytohydra", "Dralnu, Lich Lord").forEach { name ->
                withClue(name) {
                    CardIntentAnalyzer.analyze(card(name)).tags shouldNotContain IntentTag.PROTECTION
                }
            }
        }
    }
}
