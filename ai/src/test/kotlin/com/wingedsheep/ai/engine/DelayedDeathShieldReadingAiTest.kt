package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToStackResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "When target creature dies this turn, return that card to the battlefield under its owner's
 * control" (Graceful Reprieve): a delayed trigger watching its target that brings the dead card
 * back is a shield against dying, so its target is one of ours — named in response to removal.
 */
class DelayedDeathShieldReadingAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("the death-watching return reads as a gift to the creature it watches") {
            val card = cardRegistry.requireCard("Graceful Reprieve")
            val reading = AiReadingAudit.read(card)
            withClue("$reading") { reading.readFully shouldBe true }
            TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.BENEFICIAL)
        }

        test("Graceful Reprieve is aimed at our own creature that removal is about to kill") {
            val result = runner.run(
                AiPuzzle(
                    id = "graceful-reprieve-shield",
                    category = PuzzleCategory.STACK_RESPONSE,
                    expectation = "",
                    aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withActivePlayer(2)
                            .withLandsOnBattlefield(1, "Plains", 2)
                            .withCardOnBattlefield(1, "Serra Angel")
                            .withCardInHand(1, "Graceful Reprieve")
                            .withLandsOnBattlefield(2, "Swamp", 3)
                            .withCardInHand(2, "Murder")
                            .withCardOnBattlefield(2, "Grizzly Bears")
                            .apply { repeat(4) { withCardInLibrary(1, "Plains"); withCardInLibrary(2, "Swamp") } }
                            .build()
                            .also { g ->
                                g.castSpell(2, "Murder", g.findPermanent("Serra Angel"))
                                g.advanceToStackResponse(1)
                            }
                    },
                    check = {
                        shouldCast("Graceful Reprieve")
                        shouldTarget("Serra Angel")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move} — ${result.failure}") { result.passed shouldBe true }
        }
    }
}
