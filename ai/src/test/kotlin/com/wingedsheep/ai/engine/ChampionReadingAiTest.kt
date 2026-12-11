package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Champion's enters trigger ends in an internal "became championed" announcement
 * (`EmitChampionedEventEffect`) after its own gather / pick / exile-or-sacrifice stages. The
 * announcement does nothing of its own, so it needs no intent: the champion trade is read through
 * the stages around it.
 *
 * Unread, every champion card's enters trigger had "no intent" (Lightning Crafter, Changeling Hero,
 * Wanderwine Prophets, ...).
 */
class ChampionReadingAiTest : ScenarioTestBase() {
    init {
        test("a champion's enters trigger reads fully") {
            listOf("Lightning Crafter", "Changeling Hero", "Wanderwine Prophets").forEach { name ->
                withClue(name) {
                    AiReadingAudit.read(cardRegistry.requireCard(name)).readFully shouldBe true
                }
            }
        }
    }
}
