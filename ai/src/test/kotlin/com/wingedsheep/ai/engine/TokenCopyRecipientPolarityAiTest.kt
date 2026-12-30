package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.sld.cards.LucyMacLeanPositivelyArmed
import com.wingedsheep.mtg.sets.definitions.sld.cards.PrincessIrulanCorrino
import com.wingedsheep.mtg.sets.definitions.sld.cards.StardewValley
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TokenCopyRecipientPolarityAiTest : FunSpec({
    test("Lucy can give a token copy away even when its controller is the AI") {
        val trigger = LucyMacLeanPositivelyArmed.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements) shouldBe
            listOf(TargetPolarity.FLEXIBLE)
        AiReadingAudit.read(LucyMacLeanPositivelyArmed).readFully shouldBe true
    }
    test("a player offered control can decline, so the AI weighs what to give away") {
        val card = StardewValley
        TargetPolarityAnalyzer.forAbility(card, card.activatedAbilities.last()) shouldBe listOf(TargetPolarity.FLEXIBLE)
        AiReadingAudit.read(card).readFully shouldBe true
    }
    test("Irulan can offer the shared draw to an opponent in turn order") {
        val card = PrincessIrulanCorrino
        TargetPolarityAnalyzer.forAbility(card, card.activatedAbilities.single()) shouldBe listOf(TargetPolarity.FLEXIBLE)
        AiReadingAudit.read(card).readFully shouldBe true
    }
})
