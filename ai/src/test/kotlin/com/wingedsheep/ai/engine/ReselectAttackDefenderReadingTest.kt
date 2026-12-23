package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.c17.cards.PortalMage
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

class ReselectAttackDefenderReadingTest : FunSpec({
    test("the defender can change for a friendly or opposing attacker") {
        val trigger = PortalMage.script.triggeredAbilities.single()
        val effect = trigger.effect
        CardIntentAnalyzer.analyzeEffect(effect).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
        TargetPolarityAnalyzer.forRequirements(effect, listOfNotNull(trigger.targetRequirement)) shouldBe listOf(TargetPolarity.FLEXIBLE)
        LimitedCardRater.effectValue(effect) shouldBeGreaterThan 0.0
    }
})
