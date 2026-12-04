package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.mrd.cards.Disarm
import com.wingedsheep.mtg.sets.definitions.som.cards.FulgentDistraction
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Unattach all Equipment from target creature" (Disarm), "tap those creatures, then unattach all
 * Equipment from them" (Fulgent Distraction): a loop over the Equipment gathered off the target whose
 * body only unattaches each one. The gear on a creature is its controller's, so stripping it is
 * aimed at an opposing creature — the slot reads harmful, as destroying the attachments does, and
 * the AI points the spell at the opponent's blockers rather than its own attackers.
 */
class UnattachEquipmentPolarityAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("unattaching the target's Equipment reads harmful") {
            TargetPolarityAnalyzer.forSpell(Disarm) shouldBe listOf(TargetPolarity.HARMFUL)
            TargetPolarityAnalyzer.forSpell(FulgentDistraction) shouldBe listOf(TargetPolarity.HARMFUL)
            val reading = AiReadingAudit.read(FulgentDistraction)
            withClue("$reading") { reading.readFully shouldBe true }
        }

        test("Fulgent Distraction taps and strips the opposing blockers, not our attackers") {
            // Two Hill Giants against a 6-life opponent holding two blockers, one wearing Bonesplitter:
            // tapping both blockers is the lethal attack.
            val result = runner.run(
                AiPuzzle(
                    id = "fulgent-distraction-targets",
                    category = PuzzleCategory.PRIORITY_TIMING,
                    expectation = "",
                    aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLifeTotal(2, 6)
                            .withLandsOnBattlefield(1, "Plains", 3)
                            .withCardInHand(1, "Fulgent Distraction")
                            .withCardOnBattlefield(1, "Hill Giant")
                            .withCardOnBattlefield(1, "Hill Giant")
                            .withCardOnBattlefield(2, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Savannah Lions")
                            .withCardAttachedTo(2, "Bonesplitter", "Savannah Lions")
                            .build()
                    },
                    check = {
                        shouldCast("Fulgent Distraction")
                        shouldTarget("Grizzly Bears")
                        shouldTarget("Savannah Lions")
                        shouldNotTarget("Hill Giant")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move} — ${result.failure}") { result.passed shouldBe true }
        }
    }
}
