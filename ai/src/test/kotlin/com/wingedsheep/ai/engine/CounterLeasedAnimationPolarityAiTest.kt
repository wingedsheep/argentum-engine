package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.som.cards.LiegeOfTheTangle
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Put an awakening counter on each of them. Each of those lands is an 8/8 … for as long as it has
 * an awakening counter on it" (Liege of the Tangle): the counter is the animation's lease
 * (`Duration.WhileAffectedHasCounter`), not a second effect on the land, so each target land reads
 * as the gift the animation is — the AI aims it at its own lands.
 */
class CounterLeasedAnimationPolarityAiTest : FunSpec({

    test("a counter-leased land animation over any number of targets reads as a gift") {
        val trigger = LiegeOfTheTangle.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements, source = LiegeOfTheTangle) shouldBe
            listOf(TargetPolarity.BENEFICIAL)
        AiReadingAudit.read(LiegeOfTheTangle).readFully shouldBe true
    }
})
