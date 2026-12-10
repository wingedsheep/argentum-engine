package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * A recolor reaching past the battlefield — Painter's Servant's `GrantChosenColor(offBattlefield =
 * Player.Each)` and Mycosynth Lattice's `SetColors(offBattlefield = Player.Each)` — reads as
 * [IntentTag.RECOLOR]. Unread, both were "abilities not recognised" and unreadable permanents.
 *
 * What it changes is valuation, not a choice: the board evaluator prices the static as understood
 * rather than at the unreadable-permanent floor. The battlefield-only aura form (Shimmerwilds
 * Growth) keeps its own reading.
 */
class OffBattlefieldRecolorReadingAiTest : ScenarioTestBase() {
    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("an off-battlefield recolor reads as RECOLOR") {
            listOf("Painter's Servant", "Mycosynth Lattice").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.RECOLOR }
            }
            CardIntentAnalyzer.analyze(card("Shimmerwilds Growth")).tags shouldNotContain IntentTag.RECOLOR
        }

        test("Painter's Servant is no longer flagged 'abilities not recognised'") {
            AiCardRating.of(card("Painter's Servant"), listOf("SHM")).intent.unrecognised shouldBe false
        }

        test("Mycosynth Lattice on the battlefield is valued as a static effect, not an unreadable permanent") {
            CardIntentAnalyzer.analyzeInPlay(card("Mycosynth Lattice")).staticPriorValue shouldBeGreaterThan
                CardIntent.UNKNOWN.staticPriorValue
        }
    }
}
