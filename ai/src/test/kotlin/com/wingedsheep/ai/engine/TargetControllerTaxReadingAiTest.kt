package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.arb.cards.VectisDominator
import com.wingedsheep.mtg.sets.definitions.fem.cards.ThrullWizard
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * An unless-clause the *target's* controller pays — "tap target creature unless its controller pays
 * 2 life" (Vectis Dominator), "counter target black spell unless its controller pays {B} or {3}"
 * (Thrull Wizard). Paid or not, the suffer is what the ability does to the target, so the slot reads
 * as the suffer reads it (aimed at the opponent's side) and the ability is for the suffer — a tapper,
 * a counterspell. Unread, the slot was UNKNOWN and the ability had no intent at all.
 */
class TargetControllerTaxReadingAiTest : FunSpec({

    test("tap target creature unless its controller pays 2 life reads as a harmful tapper") {
        val ability = VectisDominator.script.activatedAbilities.single()
        TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements, source = VectisDominator) shouldBe
            listOf(TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyzeEffect(ability.effect).tags shouldContain IntentTag.TAPPER
        AiReadingAudit.read(VectisDominator).readFully shouldBe true
    }

    test("counter target spell unless its controller pays reads as a harmful counterspell") {
        val ability = ThrullWizard.script.activatedAbilities.single()
        TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements, source = ThrullWizard) shouldBe
            listOf(TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyzeEffect(ability.effect).tags shouldContain IntentTag.COUNTERSPELL
        AiReadingAudit.read(ThrullWizard).readFully shouldBe true
    }
})
