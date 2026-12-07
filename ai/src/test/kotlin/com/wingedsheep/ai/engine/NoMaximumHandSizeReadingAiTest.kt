package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "You have no maximum hand size" — Spellbook's and Reliquary Tower's static, Praetor's Counsel's
 * and Enter the Infinite's one-shot grant — reads as [IntentTag.NO_HAND_SIZE_LIMIT]. Unread,
 * Spellbook was "abilities not recognised" and an unreadable permanent.
 *
 * The decision it backs: holding nine cards with mana to spare, the AI casts Spellbook rather
 * than discarding down at cleanup.
 */
class NoMaximumHandSizeReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a no-maximum-hand-size grant reads as lifting the hand size") {
            listOf("Spellbook", "Reliquary Tower", "Praetor's Counsel", "Enter the Infinite").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.NO_HAND_SIZE_LIMIT }
            }
        }

        test("Spellbook is no longer flagged 'abilities not recognised'") {
            AiCardRating.of(card("Spellbook"), listOf("M10")).intent.unrecognised shouldBe false
        }

        test("with a full hand the AI casts Spellbook instead of discarding at cleanup") {
            val result = runner.run(
                AiPuzzle(
                    id = "no-maximum-hand-size", category = PuzzleCategory.NON_CREATURE_VALUATION,
                    expectation = "Cast Spellbook with eight other cards in hand",
                    aiSeat = 1,
                    position = { s ->
                        var b = s.withPlayers()
                            .withLandsOnBattlefield(1, "Island", 1)
                            .withCardInHand(1, "Spellbook")
                        repeat(8) { b = b.withCardInHand(1, "Shivan Dragon") }
                        b.build()
                    },
                    check = { shouldCast("Spellbook") },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
