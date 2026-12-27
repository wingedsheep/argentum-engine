package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.dis.cards.ElementalResonance
import com.wingedsheep.mtg.sets.definitions.dis.cards.HitRun
import com.wingedsheep.mtg.sets.definitions.dis.cards.KillSuitCultist
import com.wingedsheep.mtg.sets.definitions.dis.cards.NettlingCurse
import com.wingedsheep.mtg.sets.definitions.dis.cards.PsychicPossession
import com.wingedsheep.mtg.sets.definitions.dis.cards.ResearchDevelopment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class DissensionReadingTest : FunSpec({
    test("the opponent-only Aura and the mana-cost Aura have different host choices") {
        TargetPolarityAnalyzer.forSpell(PsychicPossession) shouldBe listOf(TargetPolarity.HARMFUL)
        TargetPolarityAnalyzer.forSpell(ElementalResonance) shouldBe listOf(TargetPolarity.FLEXIBLE)
        CardIntentAnalyzer.analyze(NettlingCurse).tags shouldContain IntentTag.FORCED_ATTACK
    }

    test("turning the next damage into destruction threatens the target") {
        val ability = KillSuitCultist.script.activatedAbilities.single()
        TargetPolarityAnalyzer.forAbility(KillSuitCultist, ability) shouldBe listOf(TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyze(KillSuitCultist).tags shouldContain IntentTag.REMOVAL
    }

    test("Run is a team combat trick and Research replenishes the library") {
        CardIntentAnalyzer.analyzeFace(HitRun, HitRun.cardFaces.last()).expiringGroupPump shouldBe true
        CardIntentAnalyzer.analyzeFace(ResearchDevelopment, ResearchDevelopment.cardFaces.first()).tags shouldContain IntentTag.RECURSION
    }

    for (card in listOf(PsychicPossession, ElementalResonance, NettlingCurse, KillSuitCultist, HitRun, ResearchDevelopment)) {
        test("the AI reads all of ${card.name}") {
            AiReadingAudit.audit(card).shouldBeEmpty()
        }
    }
})
