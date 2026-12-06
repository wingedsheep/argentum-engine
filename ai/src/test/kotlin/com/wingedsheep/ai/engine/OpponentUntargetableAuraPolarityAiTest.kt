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
 * Canopy Cover: "Enchanted creature can't be blocked except by creatures with flying or reach.
 * Enchanted creature can't be the target of spells or abilities your opponents control." Both
 * halves shield or free the host — evasion (CantBeBlockedExceptBy) and an opponents-only targeting
 * lock on the attached creature (CardsInZonesCantBeTargeted + IsAttachedToBySource) — so the Aura
 * belongs on our own creature. Unread, the enchant slot read UNKNOWN.
 */
class OpponentUntargetableAuraPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "opponent-untargetable-aura", category = PuzzleCategory.LAST_CHANCE,
                expectation = "Enchant our own creature with an evasion + opponents-can't-target Aura",
                aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    init {
        test("Canopy Cover reads as a gift to the creature it enchants") {
            val cover = cardRegistry.getCard("Canopy Cover")!!
            TargetPolarityAnalyzer.forSpell(cover) shouldBe listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(cover).readFully shouldBe true
        }

        test("Canopy Cover goes on our creature, not on the opponent's") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardInHand(1, "Canopy Cover")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
            }) {
                shouldCast("Canopy Cover")
                shouldTarget("Grizzly Bears")
            }
        }
    }
}
