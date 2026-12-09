package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan

/**
 * A replacement that locks out the opponents' life gain — Tainted Remedy's "if an opponent would
 * gain life, that player loses that much life instead", Archfiend of Despair's "your opponents
 * can't gain life". Unread, Tainted Remedy was "nothing to read" and sat on the board at the flat
 * value of a permanent nothing reads.
 */
class LifeGainLockReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        // Grievous Wound's "enchanted player can't gain life": a curse, cast on an opponent.
        test("an opponents-only life-gain lock reads as a lifegain lock") {
            listOf("Tainted Remedy", "Archfiend of Despair", "Grievous Wound").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.LIFEGAIN_LOCK }
            }
        }

        test("Tainted Remedy's replacement drains the opponent who would have gained") {
            CardIntentAnalyzer.analyze(card("Tainted Remedy")).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
        }

        // "Players can't gain life" binds us too, but it is printed on aggro cards that gain their
        // controller nothing: the lifegain hoser, as a symmetric draw or search lock is that hoser.
        test("a symmetric life-gain lock reads as a lifegain lock") {
            listOf("Sulfuric Vortex", "Leyline of Punishment", "Sunspine Lynx").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.LIFEGAIN_LOCK }
            }
        }

        // The effect-level lock: Stigma Lasher's "that player can't gain life for the rest of the
        // game" binds the player it damaged — an opponent — so the trigger is a lifegain hoser.
        test("an effect that locks the damaged player's life gain reads as a lifegain lock") {
            CardIntentAnalyzer.analyze(card("Stigma Lasher")).tags shouldContain IntentTag.LIFEGAIN_LOCK
        }

        test("a lock over its controller's own life gain is no lock of ours") {
            CardIntentAnalyzer.analyze(card("Lich")).tags shouldNotContain IntentTag.LIFEGAIN_LOCK
        }

        test("in play, Tainted Remedy is priced above a permanent nothing reads") {
            CardIntentAnalyzer.analyzeInPlay(card("Tainted Remedy")).staticPriorValue shouldBeGreaterThan
                CardIntent.UNKNOWN.staticPriorValue
        }

        test("the draft heuristic gives the lock a replacement term") {
            val terms = LimitedCardRater.explain(card("Tainted Remedy")).heuristic
            withClue("terms: $terms") {
                terms.filter { it.part.startsWith("Replacement effect") }.sumOf { it.value } shouldBeGreaterThan 0.0
            }
        }
    }
}
