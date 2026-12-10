package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * A counter removal that is an "if you do" gate's action and aimed at a target
 * (`IfYouDo(RemoveCounters(..., target), then = …)`) is what the ability does to that target,
 * read by the counter like a bare removal.
 *
 * Unread, Woeleecher's "remove a -1/-1 counter from target creature. If you do, you gain 2 life"
 * left the slot without a side: the payoff walk drops a gate's action as its price, and the life
 * gain names no creature.
 */
class GatedCounterRemovalReadingAiTest : ScenarioTestBase() {
    init {
        test("Woeleecher takes the -1/-1 counter off our own creature") {
            val ability = cardRegistry.getCard("Woeleecher")!!.activatedAbilities.single()
            TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("Woeleecher reads fully") {
            val reading = AiReadingAudit.read(cardRegistry.getCard("Woeleecher")!!) { cardRegistry.getCard(it) }
            withClue(reading.abilities.flatMap { it.findings }.filterNot { it.read }.joinToString { it.reason }) {
                reading.readFully shouldBe true
            }
        }
    }
}
