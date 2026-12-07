package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.mtg.sets.definitions.m10.cards.CapriciousEfreet
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Choose target nonland permanent you control and up to two target nonland permanents you don't
 * control. Destroy one of them at random" (Capricious Efreet): a random pick out of the chosen
 * targets, then a destroy of the pick. No player chooses which, so every target may be the one
 * destroyed — each slot is harmful (our own one is the cheapest permanent we can risk) and the
 * ability is removal aimed at the slot that reaches other players' permanents.
 */
class RandomChosenTargetRemovalReadingTest : FunSpec({

    test("a random destroy among the chosen targets harms every slot and reads as removal") {
        val trigger = CapriciousEfreet.script.triggeredAbilities.single()
        val requirements = listOfNotNull(trigger.targetRequirement) + trigger.additionalTargetRequirements
        TargetPolarityAnalyzer.forRequirements(trigger.effect, requirements, source = CapriciousEfreet) shouldBe
            listOf(TargetPolarity.HARMFUL, TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyze(CapriciousEfreet).tags shouldContain IntentTag.REMOVAL
        AiReadingAudit.read(CapriciousEfreet).readFully shouldBe true
    }
})
