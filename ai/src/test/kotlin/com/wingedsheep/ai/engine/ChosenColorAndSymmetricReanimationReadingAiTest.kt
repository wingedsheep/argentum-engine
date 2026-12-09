package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Two Eventide readings:
 *
 * - "Target creature you control becomes the color or colors of your choice until end of turn"
 *   (Swirling Spriggan, Scuttlemutt): the colours are picked on resolution, so the slot is
 *   [TargetPolarity.FLEXIBLE] and the effect needs no intent of its own, like a fixed colour change.
 * - "Each player returns each creature card from their graveyard to the battlefield" (Pyrrhic Revival,
 *   Twilight's Call): a symmetric swing under its owners' control — never read as recursion of ours,
 *   and needing no intent: the cast's simulation prices whose side comes out ahead.
 *
 * Unread, Swirling Spriggan's slot was UNKNOWN and both cards had an unread intent.
 */
class ChosenColorAndSymmetricReanimationReadingAiTest : ScenarioTestBase() {
    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a chosen colour keeps the slot open to the simulation") {
            val spriggan = card("Swirling Spriggan")
            TargetPolarityAnalyzer.forAbility(spriggan, spriggan.script.activatedAbilities.first()) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
        }

        test("colour-choice and symmetric mass-reanimation cards read fully") {
            for (name in listOf("Swirling Spriggan", "Scuttlemutt", "Pyrrhic Revival", "Twilight's Call")) {
                val reading = AiReadingAudit.read(card(name))
                withClue("$name: $reading") { reading.readFully shouldBe true }
            }
        }

        test("every graveyard returned to its owners is not recursion") {
            CardIntentAnalyzer.analyze(card("Pyrrhic Revival")).tags shouldNotContain IntentTag.RECURSION
        }
    }
}
