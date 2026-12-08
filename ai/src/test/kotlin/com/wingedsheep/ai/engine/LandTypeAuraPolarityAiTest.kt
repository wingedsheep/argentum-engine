package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Enchanted land is an Island" (Spreading Seas, Sea's Claim): the land loses its other land types
 * and the abilities its rules text gives it (CR 305.7) — colour screw and a stripped utility land,
 * a curse on what it enchants. Unread, the enchant slot read UNKNOWN and fell back to the removal
 * ranking with a "can't tell if this Aura helps or hurts" gap.
 *
 * Several basic types at once (Lush Growth's "Mountain, Forest, and Plains") tap for several colours
 * instead — fixing, a gift to the land's controller.
 *
 * The decisions it changes: Spreading Seas goes on the opponent's Treetop Village, never on our own
 * land; Lush Growth goes on our own land.
 */
class LandTypeAuraPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "land-type-aura", category = PuzzleCategory.NON_CREATURE_VALUATION,
                expectation = "Aim a land-type-setting Aura at the side it helps",
                aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    init {
        test("an Aura that sets the enchanted land's type is harmful to its host") {
            for (name in listOf("Spreading Seas", "Sea's Claim")) {
                val aura = cardRegistry.getCard(name)!!
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(aura) shouldBe listOf(TargetPolarity.HARMFUL)
                    AiReadingAudit.read(aura).readFully shouldBe true
                }
            }
        }

        test("Spreading Seas goes on the opponent's Treetop Village, not on our own land") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Island", 3)
                    .withCardInHand(1, "Spreading Seas")
                    .withCardOnBattlefield(2, "Treetop Village")
                    .withLandsOnBattlefield(2, "Swamp", 2)
                    .build()
            }) {
                shouldCast("Spreading Seas")
                shouldTarget("Treetop Village")
            }
        }

        test("an Aura that makes the enchanted land several basic types is a gift to its host") {
            val aura = cardRegistry.getCard("Lush Growth")!!
            TargetPolarityAnalyzer.forSpell(aura) shouldBe listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(aura).readFully shouldBe true
        }

        test("Lush Growth goes on our own land, not on the opponent's") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardInHand(1, "Lush Growth")
                    .withLandsOnBattlefield(2, "Swamp", 2)
                    .build()
            }) {
                shouldCast("Lush Growth")
                shouldTarget("Forest")
            }
        }
    }
}
