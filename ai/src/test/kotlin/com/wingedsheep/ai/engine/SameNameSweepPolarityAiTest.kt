package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * "Destroy target nonland permanent and all other permanents with the same name" (Maelstrom Pulse)
 * sweeps the target and its namesakes off the board in one gather: removal, aimed at the opponent.
 */
class SameNameSweepPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("a sweep that names its target is harmful to it") {
            for (name in listOf("Maelstrom Pulse", "Sever the Bloodline")) withClue(name) {
                val card = cardRegistry.getCard(name)!!
                TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.HARMFUL)
                AiReadingAudit.read(card).readFully shouldBe true
            }
        }

        test("a sweep across zones exiles its graveyard target along with the namesakes") {
            val card = cardRegistry.requireCard("Moratorium Stone")
            val (single, sweep) = card.activatedAbilities
            TargetPolarityAnalyzer.forAbility(card, single) shouldBe listOf(TargetPolarity.HARMFUL)
            TargetPolarityAnalyzer.forAbility(card, sweep) shouldBe listOf(TargetPolarity.FLEXIBLE)
            AiReadingAudit.read(card).readFully shouldBe true
        }

        test("Moratorium Stone uses a friendly graveyard card to exile an opposing threat") {
            val result = runner.run(
                AiPuzzle(
                    id = "sweep-friendly-namesake", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "Exile the opposing Angel using our discarded copy", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Plains", 2)
                            .withLandsOnBattlefield(1, "Swamp", 2)
                            .withCardOnBattlefield(1, "Moratorium Stone")
                            .withCardInGraveyard(1, "Angel of Despair")
                            .withCardOnBattlefield(2, "Angel of Despair")
                            .build()
                    },
                    check = {
                        shouldActivate("Moratorium Stone")
                        (action as? ActivateAbility)?.abilityId shouldBe
                            cardRegistry.requireCard("Moratorium Stone").activatedAbilities.last().id
                        shouldTarget("Angel of Despair")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }

        test("Maelstrom Pulse takes the opponent's pair, not our own creature") {
            val result = runner.run(
                AiPuzzle(
                    id = "same-name-sweep", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "Destroy both of their Hill Giants", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Swamp", 2)
                            .withLandsOnBattlefield(1, "Forest", 1)
                            .withCardInHand(1, "Maelstrom Pulse")
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .build()
                    },
                    check = {
                        shouldCast("Maelstrom Pulse")
                        shouldTarget("Hill Giant")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
