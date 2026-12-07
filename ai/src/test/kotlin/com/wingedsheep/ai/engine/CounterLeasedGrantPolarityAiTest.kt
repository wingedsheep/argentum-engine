package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.arb.cards.AvenMimeomancer
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Put a feather counter on target creature. If you do, that creature has base power and toughness
 * 3/1 and has flying for as long as it has a feather counter on it" (Aven Mimeomancer): the feather
 * counter is the lease of the base P/T and flying (`Duration.WhileAffectedHasCounter`), not a step of
 * its own, so the slot reads as what it leases — flying, a gift — and the AI aims it at its own
 * creatures. Unread, the marker counter left the slot UNKNOWN.
 */
class CounterLeasedGrantPolarityAiTest : FunSpec({

    test("a counter that leases a base P/T and flying reads as the gift it leases") {
        val trigger = AvenMimeomancer.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, trigger.allTargetRequirements, source = AvenMimeomancer) shouldBe
            listOf(TargetPolarity.BENEFICIAL)
        AiReadingAudit.read(AvenMimeomancer).readFully shouldBe true
    }
})
