package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.clu.cards.BorosStrikeCaptain
import com.wingedsheep.mtg.sets.definitions.clu.cards.HeadlinerScarlett
import com.wingedsheep.mtg.sets.definitions.clu.cards.AfterlifeInsurance
import com.wingedsheep.mtg.sets.definitions.clu.cards.CommanderMustard
import com.wingedsheep.mtg.sets.definitions.clu.cards.IncriminatingImpetus
import com.wingedsheep.mtg.sets.definitions.clu.cards.PortalManipulator
import com.wingedsheep.mtg.sets.definitions.tmc.cards.DonatellosScienceLesson
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

class GrantedCombatReadingAiTest : FunSpec({
    test("an attack trigger damaging the defending player rewards attacking") {
        val effect = CommanderMustard.script.activatedAbilities.single().effect
        CardIntentAnalyzer.analyzeEffect(effect).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
    }

    test("afterlife has a combat window even when the spell also draws a card") {
        ExpiringGrantWindow.readsCantripLever(AfterlifeInsurance.script.spellEffect!!) shouldBe true
    }

    test("a targeted player's team losing the ability to block is harmful to that player") {
        val trigger = HeadlinerScarlett.script.triggeredAbilities.first()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements) shouldBe
            listOf(TargetPolarity.HARMFUL)
    }

    test("a play permission unlocked by a qualifying attack gives access to an exiled card") {
        val trigger = BorosStrikeCaptain.script.triggeredAbilities.single()
        CardIntentAnalyzer.analyzeEffect(trigger.effect).tags shouldContain IntentTag.DRAW
    }

    test("the player receiving the attacks is the harmful slot") {
        val trigger = PortalManipulator.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements) shouldBe
            listOf(TargetPolarity.HARMFUL, TargetPolarity.FLEXIBLE)
    }

    test("tapping creatures and drawing for selected players benefit different sides") {
        val script = DonatellosScienceLesson.script
        TargetPolarityAnalyzer.forRequirements(script.spellEffect!!, script.targetRequirements) shouldBe
            listOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL)
    }

    test("suspecting the enchanted creature affects blocking") {
        val effect = IncriminatingImpetus.script.triggeredAbilities.single().effect
        CardIntentAnalyzer.analyzeEffect(effect).tags shouldContain IntentTag.EVASION_GRANT
    }
})
