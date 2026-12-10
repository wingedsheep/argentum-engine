package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

/**
 * Grixis Illusionist's "target land you control becomes the basic land type of your choice until
 * end of turn": a land-type change helps or hurts by whose land it rewrites, so the slot is
 * either-way for the board to settle; on our own land it is colour fixing that needs no intent, and
 * the basic-land-type choice before it is plumbing.
 */
class OwnLandRetypeReadingAiTest : ScenarioTestBase() {
    init {
        test("retyping our own land is read: either-way polarity, no intent needed") {
            val illusionist = cardRegistry.requireCard("Grixis Illusionist")
            TargetPolarityAnalyzer.forAbility(illusionist, illusionist.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
            AiReadingAudit.read(illusionist).readFully shouldBe true
        }

        test("retyping every land we control until end of turn needs no intent either") {
            // Elsewhere Flask: "each land you control becomes that type until end of turn" is the
            // same fixing spread over our lands by a ForEachInGroup — no target, nothing to answer.
            AiReadingAudit.read(cardRegistry.requireCard("Elsewhere Flask")).readFully shouldBe true
        }
    }
}
