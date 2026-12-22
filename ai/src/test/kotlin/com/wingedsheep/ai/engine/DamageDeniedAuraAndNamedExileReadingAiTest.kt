package com.wingedsheep.ai.engine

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
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Three readings Time Spiral's white cards needed:
 * - Temporal Isolation grants shadow and prevents all damage the host would deal. Evasion is worth
 *   nothing to a creature that can't hurt anyone, so the Aura is a curse, not a contradiction.
 * - Mangara of Corondor exiles itself and one target through a gathered pair: spot removal at a
 *   price, not a sweeper.
 * - Pull from Eternity takes a card out of exile, so no permanent is removed: hate, like Riftsweeper.
 */
class DamageDeniedAuraAndNamedExileReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(id: String, position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = id, category = PuzzleCategory.LAST_CHANCE,
                expectation = "Aim the card at the opponent's permanent",
                aiSeat = 1, position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    private fun tags(name: String) = CardIntentAnalyzer.analyze(cardRegistry.getCard(name)!!).tags

    init {
        test("shadow beside prevented damage leaves Temporal Isolation a curse") {
            val aura = cardRegistry.getCard("Temporal Isolation")!!
            TargetPolarityAnalyzer.forSpell(aura) shouldBe listOf(TargetPolarity.HARMFUL)
            AiReadingAudit.read(aura).readFully shouldBe true
        }

        test("Temporal Isolation goes on the opponent's creature, not on ours") {
            decide("damage-denied-aura", { s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withCardInHand(1, "Temporal Isolation")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
            }) {
                shouldCast("Temporal Isolation")
                shouldTarget("Hill Giant")
            }
        }

        test("exiling the source and one target is spot removal, not a sweeper") {
            tags("Mangara of Corondor") shouldContainAll setOf(IntentTag.REMOVAL, IntentTag.EXILE_REMOVAL)
            tags("Mangara of Corondor") shouldNotContain IntentTag.SWEEPER
            // The same-name sweep names its target too, but takes a whole group along.
            tags("Sever the Bloodline") shouldContain IntentTag.SWEEPER
        }

        test("taking a card out of exile is hate, not removal") {
            for (name in listOf("Pull from Eternity", "Riftsweeper")) withClue(name) {
                tags(name) shouldContain IntentTag.GRAVEYARD_HATE
                tags(name) shouldNotContain IntentTag.REMOVAL
                AiReadingAudit.read(cardRegistry.getCard(name)!!).readFully shouldBe true
            }
        }
    }
}
