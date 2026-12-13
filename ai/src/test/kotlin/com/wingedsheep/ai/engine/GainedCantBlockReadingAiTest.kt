package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/** "Gains 'This creature can't block'" (Incite Hysteria) is aimed as a stated "can't block" is. */
class GainedCantBlockReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("a gained can't-block reads as a harmful evasion enabler") {
            val card = cardRegistry.requireCard("Incite Hysteria")
            TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyze(card).tags shouldContain IntentTag.EVASION_GRANT
        }

        test("a gained attack-and-block tax reads as the lock it usually is") {
            val card = cardRegistry.requireCard("Whipgrass Entangler")
            TargetPolarityAnalyzer.forAbility(card, card.activatedAbilities.single()) shouldBe listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyze(card).tags shouldContain IntentTag.TAPPER
        }

        test("Incite Hysteria takes the opponent's blockers away for the lethal attack") {
            val result = runner.run(
                AiPuzzle(
                    id = "gained-cant-block", category = PuzzleCategory.LETHAL_DETECTION,
                    expectation = "Stop their blocker, then attack for lethal", aiSeat = 1,
                    position = { s ->
                        s.withPlayers().withActivePlayer(1)
                            .withLandsOnBattlefield(1, "Mountain", 3)
                            .withCardInHand(1, "Incite Hysteria")
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .withLifeTotal(2, 2)
                            .build().also { it.advanceToPriority(1, Step.PRECOMBAT_MAIN) }
                    },
                    check = {
                        shouldCast("Incite Hysteria")
                        shouldTarget("Hill Giant")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }

        test("Whipgrass Entangler taxes the opponent's only blocker before the lethal attack") {
            val result = runner.run(
                AiPuzzle(
                    id = "gained-block-tax", category = PuzzleCategory.LETHAL_DETECTION,
                    expectation = "Tax their tapped-out blocker, then attack for lethal", aiSeat = 1,
                    position = { s ->
                        s.withPlayers().withActivePlayer(1)
                            .withLandsOnBattlefield(1, "Plains", 2)
                            .withCardOnBattlefield(1, "Whipgrass Entangler")
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .withLifeTotal(2, 2)
                            .build().also { it.advanceToPriority(1, Step.PRECOMBAT_MAIN) }
                    },
                    check = {
                        shouldActivate("Whipgrass Entangler")
                        shouldTarget("Hill Giant")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
