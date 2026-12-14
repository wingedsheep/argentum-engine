package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleResult
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "All Slivers have '…'": a grant to a whole creature type reads as if printed on our own creatures
 * of that type. Unread, every such Sliver was "abilities not recognised".
 *
 * Frenetic Sliver's free coin flip (blink on a win, sacrifice on a loss) is the sharp case: it reads
 * as a save, yet flipping for a Sliver nothing threatens only risks losing it.
 */
class CreatureTypeGrantedAbilityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun tags(name: String) =
        CardIntentAnalyzer.analyze(cardRegistry.getCard(name) ?: error("$name is not registered")).tags

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit): PuzzleResult =
        runner.run(
            AiPuzzle(
                id = "frenetic-sliver", category = PuzzleCategory.LAST_CHANCE, expectation = "",
                aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )

    init {
        test("an ability granted to all Slivers reads as what it does on each of ours") {
            tags("Frenetic Sliver") shouldContain IntentTag.PROTECTION
            tags("Necrotic Sliver") shouldContain IntentTag.REMOVAL
            tags("Gemhide Sliver") shouldContain IntentTag.RAMP
            tags("Dormant Sliver") shouldContain IntentTag.DRAW
        }

        test("the AI doesn't gamble a Sliver nothing threatens") {
            for (step in listOf(Step.PRECOMBAT_MAIN, Step.END)) {
                val result = decide({ s ->
                    s.withPlayers().withActivePlayer(if (step == Step.END) 2 else 1)
                        .withCardOnBattlefield(1, "Frenetic Sliver", summoningSickness = true)
                        .withCardOnBattlefield(2, "Serra Angel")
                        .apply { repeat(4) { withCardInLibrary(1, "Swamp"); withCardInLibrary(2, "Swamp") } }
                        .build().also { it.advanceToPriority(1, step) }
                }) { shouldNotActivate("Frenetic Sliver") }
                withClue("at $step chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
            }
        }
    }
}
