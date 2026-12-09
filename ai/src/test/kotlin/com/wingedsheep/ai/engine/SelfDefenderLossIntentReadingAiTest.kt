package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Whenever you cast a white spell, this creature loses defender until end of turn" (Loyal
 * Gyrfalcon): the source shedding its own defender opens an attack it didn't have — read as a
 * combat enhancement, as a granted haste is. Unread, the trigger had no intent at all ("the AI
 * doesn't know what this effect is for") and the card's whole plan read as "abilities not recognised".
 */
class SelfDefenderLossIntentReadingAiTest : ScenarioTestBase() {

    init {
        test("a creature losing its own defender reads as a combat enhancement") {
            val gyrfalcon = cardRegistry.requireCard("Loyal Gyrfalcon")
            val trigger = gyrfalcon.script.triggeredAbilities.single()

            CardIntentAnalyzer.analyzeEffect(trigger.effect, emptyList()).tags shouldContain
                IntentTag.COMBAT_ENHANCEMENT
            val reading = AiReadingAudit.read(gyrfalcon)
            withClue("$reading") { reading.readFully shouldBe true }
        }
    }
}
