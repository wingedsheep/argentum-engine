package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Look at the top card of your library. You may exile that card" (Puresight Merrow): a pick off
 * our own library top whose chosen card is binned and whose rest stays put — scry's card flow,
 * [IntentTag.CARD_SELECTION], so the AI cashes it at the opponent's end step like a scry
 * activation instead of treating it as an ability with no purpose.
 */
class ExilePickFromOwnTopReadingAiTest : ScenarioTestBase() {
    init {
        test("Puresight Merrow's activation is card selection") {
            val ability = cardRegistry.getCard("Puresight Merrow")!!.activatedAbilities.single()
            CardIntentAnalyzer.analyzeEffect(ability.effect, ability.targetRequirements).tags shouldContain
                IntentTag.CARD_SELECTION
        }

        test("Puresight Merrow reads fully") {
            val reading = AiReadingAudit.read(cardRegistry.getCard("Puresight Merrow")!!) { cardRegistry.getCard(it) }
            withClue(reading.abilities.flatMap { it.findings }.filterNot { it.read }.joinToString { it.reason }) {
                reading.readFully shouldBe true
            }
        }
    }
}
