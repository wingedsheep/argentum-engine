package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * An Aura that sets the enchanted land's type — Spreading Seas's "enchanted land is an Island",
 * Phantasmal Terrain's and Convincing Mirage's "enchanted land is the chosen type" — is mana
 * denial: the opponent's land taps for the wrong colour. Unread, the static was "abilities not
 * recognised" and Convincing Mirage read as a blank Aura.
 *
 * The board-wide form — Blood Moon's and Magus of the Moon's "nonbasic lands are Mountains" — is
 * the same denial on every nonbasic land at once, and read the same way.
 *
 * The decision it backs: Convincing Mirage goes on the opponent's land, never on our own.
 */
class LandTypeManaDenialReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a land-type-setting Aura reads as mana denial") {
            listOf("Spreading Seas", "Phantasmal Terrain", "Convincing Mirage").forEach { name ->
                withClue(name) { CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.MANA_DENIAL }
            }
        }

        test("a board-wide one-type overwrite reads as mana denial, not 'abilities not recognised'") {
            listOf("Blood Moon", "Magus of the Moon", "Harbinger of the Seas").forEach { name ->
                withClue(name) {
                    CardIntentAnalyzer.analyze(card(name)).tags shouldContain IntentTag.MANA_DENIAL
                    AiCardRating.of(card(name), listOf("FUT")).intent.unrecognised shouldBe false
                }
            }
        }

        test("Convincing Mirage is no longer flagged 'abilities not recognised'") {
            AiCardRating.of(card("Convincing Mirage"), listOf("M10")).intent.unrecognised shouldBe false
        }

        test("Convincing Mirage goes on the opponent's land, not on our own") {
            val result = runner.run(
                AiPuzzle(
                    id = "land-type-mana-denial", category = PuzzleCategory.NON_CREATURE_VALUATION,
                    expectation = "Put a land-type-setting Aura on the opponent's land",
                    aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withLandsOnBattlefield(1, "Island", 2)
                            .withCardInHand(1, "Convincing Mirage")
                            .withLandsOnBattlefield(2, "Swamp", 1)
                            .build()
                    },
                    check = {
                        shouldCast("Convincing Mirage")
                        shouldTarget("Swamp")
                    },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
