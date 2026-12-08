package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleResult
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * A card's own alternative cost carrying flash (`SelfAlternativeCost.asThoughFlash`) — Qasali
 * Ambusher: "If a creature is attacking you and you control a Forest and a Plains, you may cast this
 * creature without paying its mana cost and as though it had flash." Attacked with the lands out, the
 * AI takes the free cast in the declare attackers step, in time to block.
 */
class SelfAlternativeCostFlashAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(check: PuzzleMove.() -> Unit): PuzzleResult = runner.run(
        AiPuzzle(
            id = "self-alt-cost-flash",
            category = PuzzleCategory.PRIORITY_TIMING,
            expectation = "Attacked with a Forest and a Plains out, cast Qasali Ambusher for free",
            aiSeat = 2,
            position = { scenario ->
                scenario.withPlayers()
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withLandsOnBattlefield(2, "Forest", 1)
                    .withLandsOnBattlefield(2, "Plains", 1)
                    .withCardInHand(2, "Qasali Ambusher")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Forest")
                    .build()
                    .advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                    .also { it.declareAttackers(mapOf("Grizzly Bears" to 2)) }
                    .advanceToPriority(2, Step.DECLARE_ATTACKERS)
            },
            check = check,
        ),
        AiProfile.LIVE,
    )

    init {
        test("attacked, the AI casts Qasali Ambusher through its free flash alternative cost") {
            val result = decide {
                shouldCast("Qasali Ambusher")
                ((action as CastSpell).alternativeCostType) shouldBe AlternativeCostType.SELF_ALTERNATIVE
            }
            withClue("chose ${result.move} — ${result.failure}") { result.passed shouldBe true }
        }
    }
}
