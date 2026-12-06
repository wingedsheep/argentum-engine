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
 * An Aura that grants its host a trigger forcing the *defending player* to sacrifice — Eldrazi
 * Conscription's "+10/+10 and has trample and annihilator 2". The granted trigger is controlled by
 * the host's controller and hurts only the player it attacks, so it is part of the gift.
 *
 * Unread, the annihilator grant vetoed the +10/+10 and trample: the enchant slot read UNKNOWN and
 * fell back to the removal ranking, which could hang a 12/12 trampler on the opponent's creature.
 */
class AnnihilatorGrantAuraPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "annihilator-grant-aura", category = PuzzleCategory.LAST_CHANCE,
                expectation = "Enchant our own creature with an Aura whose granted trigger hurts the defending player",
                aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    init {
        test("Eldrazi Conscription's granted annihilator reads as part of the gift") {
            val conscription = cardRegistry.getCard("Eldrazi Conscription")!!
            TargetPolarityAnalyzer.forSpell(conscription) shouldBe listOf(TargetPolarity.BENEFICIAL)
            AiReadingAudit.read(conscription).readFully shouldBe true
        }

        test("Eldrazi Conscription goes on our creature, not on the opponent's") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Wastes", 8)
                    .withCardInHand(1, "Eldrazi Conscription")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
            }) {
                shouldCast("Eldrazi Conscription")
                shouldTarget("Grizzly Bears")
            }
        }
    }
}
