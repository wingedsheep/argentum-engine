package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Dead Reckoning — "You may put target creature card from your graveyard on top of your library.
 * If you do, Dead Reckoning deals damage equal to that card's power to target creature."
 *
 * The damage sits behind a "you may … if you do" gate whose action tucks the graveyard card, and
 * its amount is that card's power. The graveyard card only lends its power to the damage, as a
 * bite's source does, so our biggest creature card is the one to name; the creature slot is a burn
 * target: an opponent's.
 */
class DeadReckoningReadingAiTest : ScenarioTestBase() {

    init {
        test("Dead Reckoning's graveyard card is our biggest and its creature slot is harmful") {
            val card = cardRegistry.getCard("Dead Reckoning") ?: error("Dead Reckoning is not registered")
            val polarities = TargetPolarityAnalyzer.forSpell(card)
            withClue("polarities: $polarities") {
                polarities shouldBe listOf(TargetPolarity.BENEFICIAL, TargetPolarity.HARMFUL)
            }
            val reading = AiReadingAudit.read(card)
            withClue("$reading") { reading.readFully shouldBe true }
        }
    }
}
