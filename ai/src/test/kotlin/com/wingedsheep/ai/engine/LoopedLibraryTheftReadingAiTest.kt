package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "For each tapped nonland permanent target opponent controls, search that player's library for a
 * card with the same name as that permanent. Put those cards onto the battlefield under your control"
 * (Dichotomancy): the searches run inside a loop that hands its finds out to one move after it. The
 * cards are that opponent's loss and free permanents for us.
 */
class LoopedLibraryTheftReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun puzzle(id: String, expectation: String, tapped: Boolean, check: PuzzleMove.() -> Unit) =
        runner.run(
            AiPuzzle(
                id = id, category = PuzzleCategory.LAST_CHANCE, expectation = expectation, aiSeat = 1,
                position = { s ->
                    s.withPlayers()
                        .withLandsOnBattlefield(1, "Island", 9)
                        .withCardInHand(1, "Dichotomancy")
                        .withCardOnBattlefield(2, "Hill Giant", tapped = tapped)
                        .withCardOnBattlefield(2, "Serra Angel", tapped = tapped)
                        .withCardInLibrary(2, "Hill Giant")
                        .withCardInLibrary(2, "Serra Angel")
                        .withCardInLibrary(2, "Plains")
                        .build()
                },
                check = check,
            ),
            AiProfile.LIVE,
        )

    init {
        test("a loop's finds out of an opponent's library are their loss and our free permanents") {
            val card = cardRegistry.getCard("Dichotomancy")!!
            TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyze(card).tags shouldContain IntentTag.FREE_SPELL
            AiReadingAudit.read(card).readFully shouldBe true
        }

        test("Dichotomancy is cast into a tapped board with copies left in the library") {
            val result = puzzle("looped-library-theft", "Take their second Hill Giant and Serra Angel", tapped = true) {
                shouldCast("Dichotomancy")
            }
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }

        test("Dichotomancy is held while nothing of theirs is tapped") {
            val result = puzzle("looped-library-theft-untapped", "Keep it: no permanent to copy", tapped = false) {
                shouldNotCast("Dichotomancy")
            }
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
