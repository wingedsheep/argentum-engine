package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Re-attaching an Aura that cripples its host ([com.wingedsheep.sdk.scripting.effects.AttachEquipmentEffect]
 * on a card whose statics curse what they enchant) locks the new host down: Prison Term's
 * "whenever a creature an opponent controls enters, you may attach Prison Term to that creature"
 * is a second Arrest, not an unread pipeline.
 */
class CursedAuraRehostReadingAiTest : ScenarioTestBase() {
    init {
        test("Prison Term's re-attach trigger neutralizes the newcomer") {
            val term = cardRegistry.getCard("Prison Term")!!
            val trigger = term.script.triggeredAbilities.single()
            CardIntentAnalyzer.analyzeEffect(trigger.effect, source = term).tags shouldContain IntentTag.NEUTRALIZE
            withClue("without the crippling Aura as source the same attach is no lock") {
                CardIntentAnalyzer.analyzeEffect(trigger.effect).tags shouldNotContain IntentTag.NEUTRALIZE
            }
        }

        test("Prison Term reads fully") {
            val reading = AiReadingAudit.read(cardRegistry.getCard("Prison Term")!!) { cardRegistry.getCard(it) }
            withClue(reading.abilities.flatMap { it.findings }.filterNot { it.read }.joinToString { it.reason }) {
                reading.readFully shouldBe true
            }
        }
    }
}
