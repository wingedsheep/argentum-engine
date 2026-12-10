package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * A draw for the controller sized by a target player's per-turn tally — "draw cards equal to the
 * number of cards target opponent discarded this turn" (Dream Salvage) — only *counts* the player
 * it names, as a draw sized by their hand does (Recurring Insight). The slot is understood and
 * left open, so the simulation weighs which opponent has discarded the most.
 *
 * Unread, the slot had no side: the draw names the controller, not the target.
 */
class TurnTrackedDrawSlotReadingAiTest : ScenarioTestBase() {
    init {
        test("Dream Salvage's opponent slot is a measured player, open to either candidate") {
            val card = cardRegistry.getCard("Dream Salvage")!!
            TargetPolarityAnalyzer.forRequirements(card.script.spellEffect!!, card.script.targetRequirements) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
        }

        test("Dream Salvage reads fully") {
            val reading = AiReadingAudit.read(cardRegistry.getCard("Dream Salvage")!!) { cardRegistry.getCard(it) }
            withClue(reading.abilities.flatMap { it.findings }.filterNot { it.read }.joinToString { it.reason }) {
                reading.readFully shouldBe true
            }
        }
    }
}
