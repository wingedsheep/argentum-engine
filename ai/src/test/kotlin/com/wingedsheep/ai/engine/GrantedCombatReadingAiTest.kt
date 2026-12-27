package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.clu.cards.AfterlifeInsurance
import com.wingedsheep.mtg.sets.definitions.clu.cards.BorosStrikeCaptain
import com.wingedsheep.mtg.sets.definitions.clu.cards.CommanderMustard
import com.wingedsheep.mtg.sets.definitions.clu.cards.HeadlinerScarlett
import com.wingedsheep.mtg.sets.definitions.clu.cards.IncriminatingImpetus
import com.wingedsheep.mtg.sets.definitions.clu.cards.PortalManipulator
import com.wingedsheep.mtg.sets.definitions.tmc.cards.DonatellosScienceLesson
import com.wingedsheep.mtg.sets.definitions.unf.cards.DissatisfiedCustomer
import com.wingedsheep.mtg.sets.definitions.unf.cards.MonoxaMidwayManager
import com.wingedsheep.mtg.sets.definitions.ydmu.cards.WanderingTreefolk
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

    test("rolling for a creature's own combat keywords can improve combat") {
        val card = MonoxaMidwayManager
        val roll = card.script.activatedAbilities.single().effect
        CardIntentAnalyzer.analyzeEffect(roll, source = card).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        AiReadingAudit.audit(card) shouldBe emptyList()
    }

    test("rolling for an entry life loss does not count as damage to the opponent") {
        val card = DissatisfiedCustomer
        val trigger = card.script.triggeredAbilities.single()
        CardIntentAnalyzer.analyzeEffect(trigger.effect, source = card).tags.contains(IntentTag.DAMAGE_TO_PLAYERS) shouldBe false
        AiReadingAudit.audit(card) shouldBe emptyList()
    }

    test("seeking a random creature adds a card without offering a tutor choice") {
        val ability = WanderingTreefolk.script.activatedAbilities.single()
        val intent = CardIntentAnalyzer.analyzeEffect(ability.effect)
        intent.tags shouldContain IntentTag.DRAW
        intent.tags.contains(IntentTag.TUTOR) shouldBe false
    }

    test("suspecting the enchanted creature affects blocking") {
        val effect = IncriminatingImpetus.script.triggeredAbilities.single().effect
        CardIntentAnalyzer.analyzeEffect(effect).tags shouldContain IntentTag.EVASION_GRANT
    }
})
