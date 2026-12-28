package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.scripting.effects.RestrictBlockingToSameSectorEffect
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class UnfinityReadingTest : FunSpec({
    val cards by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }

    test("the sector restriction denies blocks across sectors") {
        val effect = RestrictBlockingToSameSectorEffect
        CardIntentAnalyzer.analyzeEffect(effect).tags shouldContain IntentTag.EVASION_GRANT
        CombatReach.of(effect) shouldContain CombatReach.BLOCK_DENIAL
        val card = cards.getValue("Space Beleren")
        val boost = card.script.activatedAbilities[1]
        CardIntentAnalyzer.analyzeEffect(boost.effect).tags shouldContain IntentTag.PUMP
        AiReadingAudit.read(card).readFully shouldBe true
    }

    test("granting horsemanship to a group provides evasion") {
        val card = cards.getValue("Merry-Go-Round")
        CardIntentAnalyzer.analyzeEffect(card.script.triggeredAbilities.single().effect).tags shouldContain IntentTag.EVASION_GRANT
        AiReadingAudit.read(card).readFully shouldBe true
    }

    test("a text exchange can neutralize a threat with either target slot") {
        val card = cards.getValue("Exchange of Words")
        val trigger = card.script.triggeredAbilities.single()
        val requirements = listOfNotNull(trigger.targetRequirement) + trigger.additionalTargetRequirements
        CardIntentAnalyzer.analyzeEffect(trigger.effect).tags shouldContain IntentTag.NEUTRALIZE
        val sides = TargetPolarityAnalyzer.forRequirements(trigger.effect, requirements)
        sides.toSet() shouldBe setOf(TargetPolarity.FLEXIBLE)
        AiReadingAudit.read(card).readFully shouldBe true
    }
})
