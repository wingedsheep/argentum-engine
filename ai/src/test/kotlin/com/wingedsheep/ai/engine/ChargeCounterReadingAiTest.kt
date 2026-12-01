package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * A charge counter put on another permanent ([com.wingedsheep.sdk.scripting.effects.AddCountersEffect]
 * with [com.wingedsheep.sdk.core.CounterType.CHARGE]) is fuel for that permanent's own abilities:
 * a gift to its controller, and no intent of its own beyond what the fuelled ability does.
 *
 * Unread, Surge Node's "put a charge counter on target artifact" had no side, so the AI's target
 * picker couldn't tell its own Trigon from an opponent's.
 */
class ChargeCounterReadingAiTest : ScenarioTestBase() {
    init {
        test("Surge Node's charge counter goes on our own artifact") {
            val ability = cardRegistry.getCard("Surge Node")!!.activatedAbilities.single()
            TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("Surge Node reads fully") {
            val reading = AiReadingAudit.read(cardRegistry.getCard("Surge Node")!!) { cardRegistry.getCard(it) }
            withClue(reading.abilities.flatMap { it.findings }.filterNot { it.read }.joinToString { it.reason }) {
                reading.readFully shouldBe true
            }
        }
    }
}
