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

/**
 * "Target player returns a creature they control to its owner's hand, then repeats this process for
 * an artifact, an enchantment, and a land" (Linessa, Zephyr Mage's grandeur): permanents gathered off
 * a target player's own board and bounced to hand are that player's tempo lost, so the player slot
 * reads harmful — aimed at an opponent, never at ourselves.
 */
class TargetPlayerOwnBouncePolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("the reading: bouncing a target player's own permanents hurts that player") {
            val linessa = cardRegistry.getCard("Linessa, Zephyr Mage")!!
            val grandeur = linessa.script.activatedAbilities.last()
            TargetPolarityAnalyzer.forAbility(linessa, grandeur) shouldBe listOf(TargetPolarity.HARMFUL)
            withClue(AiReadingAudit.read(linessa).toString()) { AiReadingAudit.read(linessa).readFully shouldBe true }
        }

        test("Linessa's grandeur bounces the opponent's permanents, not our own") {
            val result = runner.run(
                AiPuzzle(
                    id = "target-player-own-bounce", category = PuzzleCategory.LAST_CHANCE,
                    expectation = "A target-player bounce of their own permanents is aimed at the opponent", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withCardInHand(1, "Linessa, Zephyr Mage")
                            .withCardOnBattlefield(1, "Linessa, Zephyr Mage")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .withLandsOnBattlefield(2, "Mountain", 3)
                            .build()
                    },
                    check = {
                        shouldActivate("Linessa, Zephyr Mage")
                        shouldTargetOpponentFace()
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
