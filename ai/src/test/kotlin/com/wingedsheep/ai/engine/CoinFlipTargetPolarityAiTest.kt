package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.m12.cards.GoblinBangchuckers
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Flip a coin. If you win the flip, this creature deals 2 damage to any target. If you lose the
 * flip, this creature deals 2 damage to itself" (Goblin Bangchuckers): the target is only touched
 * by the won branch, so it is read from that branch — burn, aimed at the opponent's side.
 */
class CoinFlipTargetPolarityAiTest : FunSpec({

    test("a target named only by a coin flip's won branch reads from that branch") {
        val ability = GoblinBangchuckers.script.activatedAbilities.single()
        TargetPolarityAnalyzer.forAbility(GoblinBangchuckers, ability) shouldBe listOf(TargetPolarity.HARMFUL)
    }

    test("Goblin Bangchuckers reads fully") {
        val reading = AiReadingAudit.read(GoblinBangchuckers)
        withClue("$reading") { reading.readFully shouldBe true }
    }
})
