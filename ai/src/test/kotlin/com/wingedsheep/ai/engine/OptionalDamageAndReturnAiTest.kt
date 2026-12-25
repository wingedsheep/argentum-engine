package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class OptionalDamageAndReturnAiTest : ScenarioTestBase() {
    init {
        test("reading a group of returns keeps a second target's purpose separate") {
            for ((name, second) in listOf(
                "Nullmage Advocate" to TargetPolarity.HARMFUL,
                "Pulsemage Advocate" to TargetPolarity.BENEFICIAL,
            )) {
                val card = cardRegistry.requireCard(name)
                val ability = card.activatedAbilities.single()
                TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements) shouldBe
                    listOf(TargetPolarity.BENEFICIAL, second)
                AiReadingAudit.read(card).readFully shouldBe true
            }
        }

        test("a controller's option to take the damage still threatens the targeted permanent") {
            for (name in listOf("Dwarven Driller", "Dwarven Scorcher")) {
                val card = cardRegistry.requireCard(name)
                val ability = card.activatedAbilities.single()
                TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements) shouldBe
                    listOf(TargetPolarity.HARMFUL)
                AiReadingAudit.read(card).readFully shouldBe true
            }
        }

        test("Cagemail can strengthen a blocker or stop a lethal flier") {
            val card = cardRegistry.requireCard("Cagemail")
            TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.FLEXIBLE)
            AiReadingAudit.read(card).readFully shouldBe true
            val result = PuzzleRunner(cardRegistry) { scenario() }.run(
                AiPuzzle(
                    id = "stop-the-flier", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "Stop the dragon's next attack", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLifeTotal(1, 4)
                            .withLandsOnBattlefield(1, "Plains", 2)
                            .withCardInHand(1, "Cagemail")
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Shivan Dragon")
                            .build()
                    },
                    check = {
                        shouldCast("Cagemail")
                        shouldTarget("Shivan Dragon")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
