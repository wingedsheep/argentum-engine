package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Target permanent becomes an artifact in addition to its other types until end of turn" (Argent
 * Mutation): a non-creature card type fights nothing of its own. Its worth is what the type exposes
 * (their land now an artifact our removal reaches) or enables (our permanent counted by an artifact
 * payoff), so the slot is [TargetPolarity.FLEXIBLE] — both sides open to the simulation — and, like a
 * colour change, it is on the board the moment it resolves, with no window of its own to hold for.
 *
 * Unread, the slot was UNKNOWN and the audit flagged its timing.
 */
class AddCardTypeReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("adding a card type keeps both sides of its target open") {
            TargetPolarityAnalyzer.forSpell(card("Argent Mutation")) shouldBe listOf(TargetPolarity.FLEXIBLE)
        }

        test("Argent Mutation reads fully") {
            val reading = AiReadingAudit.read(card("Argent Mutation"))
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }
    }
}
