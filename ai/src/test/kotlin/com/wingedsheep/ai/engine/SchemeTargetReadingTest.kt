package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.dsc.cards.ChooseYourChampion
import com.wingedsheep.mtg.sets.definitions.dsc.cards.YourPlansMeanNothing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SchemeTargetReadingTest : FunSpec({
    test("an opponent choosing a champion is the opposing decider") {
        val trigger = ChooseYourChampion.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements, source = ChooseYourChampion) shouldBe
            listOf(TargetPolarity.HARMFUL)
        AiReadingAudit.read(ChooseYourChampion).readFully shouldBe true
    }

    test("discarding the targeted players' hands can both disrupt opponents and refill our own hand") {
        val trigger = YourPlansMeanNothing.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements, source = YourPlansMeanNothing) shouldBe
            listOf(TargetPolarity.FLEXIBLE)
        AiReadingAudit.read(YourPlansMeanNothing).readFully shouldBe true
    }
})
