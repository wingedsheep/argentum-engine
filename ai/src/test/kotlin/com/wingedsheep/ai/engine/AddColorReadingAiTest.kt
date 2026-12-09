package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Target permanent becomes blue in addition to its other colors until end of turn" (Indigo
 * Faerie): like a colour change ([ChangeColorReadingAiTest]), an added colour fights nothing of
 * its own, so the slot is [TargetPolarity.FLEXIBLE] — both sides open to the simulation — and the
 * effect needs no hold window of its own: what it exposes or enables is on the board as it resolves.
 *
 * Unread, the slot was UNKNOWN, the effect had no intent and no end-of-turn timing.
 */
class AddColorReadingAiTest : ScenarioTestBase() {
    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("an added colour keeps both sides open") {
            val faerie = card("Indigo Faerie")
            TargetPolarityAnalyzer.forAbility(faerie, faerie.script.activatedAbilities.first()) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
        }

        test("Indigo Faerie reads fully") {
            val reading = AiReadingAudit.read(card("Indigo Faerie"))
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }
    }
}
