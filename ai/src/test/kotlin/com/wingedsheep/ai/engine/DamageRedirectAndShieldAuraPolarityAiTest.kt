package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleMove
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Two Aura replacement shapes the enchant-slot reader vetoed as UNKNOWN:
 *
 * - "All damage that would be dealt to you is dealt to enchanted creature instead" (Pariah): the
 *   host soaks every point aimed at the Aura's controller. On an opponent's creature that is a
 *   shield for us paid for with their creature's toughness, so the slot reads HARMFUL — and the
 *   card reads as protection, not "abilities not recognised".
 * - "Prevent all damage that would be dealt to and dealt by enchanted creature" (Heart of Light):
 *   the all-damage form of Gaseous Form's combat-only pair, the host out of every fight on both
 *   sides — FLEXIBLE, so the simulation picks the host.
 */
class DamageRedirectAndShieldAuraPolarityAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun card(name: String) = cardRegistry.getCard(name)!!

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "damage-redirect-aura", category = PuzzleCategory.LAST_CHANCE,
                expectation = "Hang Pariah on the opponent's creature, so it soaks the damage meant for us",
                aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    init {
        test("Pariah's redirect onto its host reads as a curse on the host and a shield for us") {
            val pariah = card("Pariah")
            TargetPolarityAnalyzer.forSpell(pariah) shouldBe listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyze(pariah).tags shouldContain IntentTag.PROTECTION
            AiCardRating.of(pariah, listOf("USG")).intent.unrecognised shouldBe false
            AiReadingAudit.read(pariah).readFully shouldBe true
        }

        test("Heart of Light's all-damage prevention to and by its host is either-way") {
            val heart = card("Heart of Light")
            TargetPolarityAnalyzer.forSpell(heart) shouldBe listOf(TargetPolarity.FLEXIBLE)
            AiReadingAudit.read(heart).readFully shouldBe true
        }

        test("Pariah goes on the opponent's creature, not on ours") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withCardInHand(1, "Pariah")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
            }) {
                shouldCast("Pariah")
                shouldTarget("Hill Giant")
            }
        }
    }
}
