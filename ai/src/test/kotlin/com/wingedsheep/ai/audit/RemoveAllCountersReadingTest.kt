package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Vampire Hexmage's "Sacrifice this creature: Remove all counters from target permanent": every
 * counter kind at once, so what it is worth is the counters on the chosen permanent — a
 * planeswalker's loyalty lost, a creature's -1/-1 counters shed. The audit reads it as the board's
 * call and the target stays open (FLEXIBLE) for the simulation to weigh each candidate.
 */
class RemoveAllCountersReadingTest : FunSpec({

    test("removing every counter from a target is read, with the target left to the board") {
        val hexmage = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == "Vampire Hexmage" }
        AiReadingAudit.read(hexmage).readFully shouldBe true
        val ability = hexmage.script.activatedAbilities.single()
        TargetPolarityAnalyzer.forAbility(hexmage, ability) shouldBe listOf(TargetPolarity.FLEXIBLE)
    }
})
