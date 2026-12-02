package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Permanents enter tapped this turn" (Due Respect): a turn-long entry replacement read like the
 * entry exile (Hallowed Moonlight). Raised before anything enters it leaves the board as it was, and
 * raised in response to a creature spell, simulating that spell prices the creature it taps — no
 * hold window of its own, so the cantrip beside it keeps its end-step timing. Unread, the audit
 * flagged it as an until-end-of-turn effect with no timing.
 */
class EntersTappedShieldReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a granted enters-tapped replacement is read as a turn-long entry shield") {
            val leaf = EffectWalker.leaves(card("Due Respect").script.spellEffect!!).first()
            ExpiringGrantWindow.tapsEntriesThisTurn(leaf) shouldBe true
        }

        test("Due Respect reads fully") {
            val reading = AiReadingAudit.read(card("Due Respect"))
            withClue(reading.toString()) { reading.readFully shouldBe true }
        }
    }
}
