package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Whenever you cast a Vampire creature spell, it gains bloodthirst 3" (Bloodlord of Vaasgoth) — a
 * self-scoped `EntersWithCounters` granted to the cast spell on the stack — reads as the growth it
 * gives the creature it rides in on ([IntentTag.PUMP]), like counters put on the spell (Runadi),
 * and feeds the +1/+1-counter axis.
 */
class SpellEntryReplacementGrantReadingAiTest : ScenarioTestBase() {

    private val bloodlord by lazy { cardRegistry.requireCard("Bloodlord of Vaasgoth") }

    init {
        test("the granted bloodthirst reads as growth for the cast creature") {
            val ability = bloodlord.script.triggeredAbilities.single()
            CardIntentAnalyzer.analyzeEffect(ability.effect, source = bloodlord).tags shouldContain
                IntentTag.PUMP
            val reading = AiReadingAudit.read(bloodlord)
            withClue("$reading") { reading.readFully shouldBe true }
        }

        test("the granted bloodthirst feeds the +1/+1 counters axis") {
            SynergyAxes.of(bloodlord).feeds shouldContain SynergyAxis.PLUS_COUNTERS
        }
    }
}
