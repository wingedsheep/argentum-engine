package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.wwk.cards.BrinkOfDisaster
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "When enchanted permanent becomes tapped, destroy it" (Brink of Disaster): the tapped host is the
 * triggering entity, so destroying it is removal — the Aura is cast on an opponent's permanent.
 */
class HostTapDestroyPolarityAiTest : FunSpec({

    test("an Aura destroying its host when it becomes tapped reads harmful") {
        TargetPolarityAnalyzer.forSpell(BrinkOfDisaster) shouldBe listOf(TargetPolarity.HARMFUL)
    }

    test("Brink of Disaster reads fully") {
        val reading = AiReadingAudit.read(BrinkOfDisaster)
        withClue("$reading") { reading.readFully shouldBe true }
    }
})
