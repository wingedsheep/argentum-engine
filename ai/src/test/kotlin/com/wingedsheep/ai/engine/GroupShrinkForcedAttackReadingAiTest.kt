package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleResult
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * A stat loss walked over a group with a rider on the same members — Suicidal Charge's "Creatures
 * your opponents control get -1/-1 until end of turn. Those creatures attack this turn if able",
 * a `ForEach` over the opponents' creatures so "those creatures" stays the set it resolved on.
 *
 * `ExpiringGrantWindow.holds` leaves a group shrink to the removal's timing (it is a sweeper), so
 * the audit reads its until-end-of-turn leaf as riding on the removal, and the AI spends it when it
 * sweeps the opponent's board.
 */
class GroupShrinkForcedAttackReadingAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(check: PuzzleMove.() -> Unit): PuzzleResult = runner.run(
        AiPuzzle(
            id = "group-shrink-forced-attack",
            category = PuzzleCategory.PRIORITY_TIMING,
            expectation = "",
            aiSeat = 1,
            position = { s ->
                s.withPlayers()
                    .withTurnNumber(5)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .withLandsOnBattlefield(1, "Swamp", 2)
                    .withCardOnBattlefield(1, "Suicidal Charge")
                    .withLandsOnBattlefield(2, "Forest", 2)
                    .withCardOnBattlefield(2, "Llanowar Elves")
                    .withCardOnBattlefield(2, "Llanowar Elves")
                    .withCardOnBattlefield(2, "Fyndhorn Elves")
                    .let { b -> (1..10).fold(b) { acc, _ -> acc.withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Forest") } }
                    .build()
            },
            check = check,
        ),
        AiProfile.LIVE,
    )

    init {
        test("the shrink over the opponents' creatures reads as a sweeper, its timing read") {
            val charge = cardRegistry.requireCard("Suicidal Charge")
            CardIntentAnalyzer.analyze(charge).tags shouldContain IntentTag.REMOVAL
            val reading = AiReadingAudit.read(charge)
            withClue("$reading") { reading.flags.isEmpty() shouldBe true }
        }

        test("the AI sacrifices Suicidal Charge to wipe the opponent's 1-toughness board") {
            decide { shouldActivate("Suicidal Charge") }
                .let { withClue("chose ${it.move} — ${it.failure}") { it.passed shouldBe true } }
        }
    }
}
