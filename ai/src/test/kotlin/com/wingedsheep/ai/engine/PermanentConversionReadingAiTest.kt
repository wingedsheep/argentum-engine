package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.unf.cards.CaptainRexNebula
import com.wingedsheep.mtg.sets.definitions.unf.cards.MagarOfTheMagicStrings
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PermanentConversionReadingAiTest : FunSpec({
    test("turning our permanent into a crewable Vehicle serves its controller") {
        val trigger = CaptainRexNebula.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements) shouldBe
            listOf(TargetPolarity.BENEFICIAL)
        AiReadingAudit.audit(CaptainRexNebula) shouldBe emptyList()
    }

    test("a face-down body carrying the spell's name for a free copy rewards returning a good spell") {
        val card = MagarOfTheMagicStrings
        val ability = card.script.activatedAbilities.single()
        TargetPolarityAnalyzer.forAbility(card, ability) shouldBe listOf(TargetPolarity.BENEFICIAL)
        AiReadingAudit.audit(card) shouldBe emptyList()
    }
})
