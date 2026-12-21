package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Target player takes an extra turn after this one" (Time Warp, Walk the Aeons) is a gift to the
 * player it names, so its slot reads [TargetPolarity.BENEFICIAL]. Unread, the slot was an unknown in
 * the reading audit and the AI had no prior against handing the turn to its opponent.
 */
class ExtraTurnTargetReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("a target player who takes an extra turn reads beneficial to that player") {
            intents.spellTargetPolarities("Walk the Aeons") shouldBe listOf(TargetPolarity.BENEFICIAL)
            intents.spellTargetPolarities("Time Warp") shouldBe listOf(TargetPolarity.BENEFICIAL)
        }

        test("the AI casts Walk the Aeons on itself") {
            val result = runner.run(
                AiPuzzle(
                    id = "walk-the-aeons-self",
                    category = PuzzleCategory.PRIORITY_TIMING,
                    expectation = "",
                    aiSeat = 1,
                    position = { s ->
                        s.withPlayers().withTurnNumber(6)
                            .withLandsOnBattlefield(1, "Island", 6)
                            .withCardInHand(1, "Walk the Aeons")
                            .withLandsOnBattlefield(2, "Forest", 3)
                            .let { b -> (1..10).fold(b) { acc, _ -> acc.withCardInLibrary(1, "Island").withCardInLibrary(2, "Forest") } }
                            .build()
                    },
                    check = {
                        shouldCast("Walk the Aeons")
                        shouldTarget("you")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move} — ${result.failure}") { result.passed shouldBe true }
        }
    }
}
