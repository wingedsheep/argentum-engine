package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Enchanted creature's activated abilities can't be activated" (Detainment Spell) with nothing
 * else on the host: Arrest's ability lock without its combat half. The lock alone curses whatever
 * wears it, so the enchant slot goes on the opponent's creature, and the Aura's own "{1}{W}:
 * attach this Aura to target creature" follows the Aura's reading and moves it onto another of
 * theirs.
 */
class HostActivationLockAuraAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("'$name' is not in the corpus")

    init {
        test("an activation lock on the host is a curse, and moving the Aura aims at an opponent's creature") {
            val spell = card("Detainment Spell")
            TargetPolarityAnalyzer.forSpell(spell) shouldBe listOf(TargetPolarity.HARMFUL)
            TargetPolarityAnalyzer.forAbility(spell, spell.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyze(spell).tags shouldContain IntentTag.NEUTRALIZE
            withClue(AiReadingAudit.read(spell).toString()) { AiReadingAudit.read(spell).readFully shouldBe true }
            withClue("Arrest, whose combat half already read as a curse, still does") {
                TargetPolarityAnalyzer.forSpell(card("Arrest")) shouldBe listOf(TargetPolarity.HARMFUL)
            }
        }

        test("Detainment Spell locks the opponent's pinger, not our own creature") {
            val result = runner.run(
                AiPuzzle(
                    id = "detainment-spell-lock",
                    category = PuzzleCategory.LAST_CHANCE,
                    expectation = "Enchant the opponent's Prodigal Sorcerer with the activation lock",
                    aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Plains", 1)
                            .withCardInHand(1, "Detainment Spell")
                            .withCardOnBattlefield(1, "Grizzly Bears")
                            .withCardOnBattlefield(2, "Prodigal Sorcerer")
                            .build()
                    },
                    check = { shouldCast("Detainment Spell"); shouldTarget("Prodigal Sorcerer") },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
