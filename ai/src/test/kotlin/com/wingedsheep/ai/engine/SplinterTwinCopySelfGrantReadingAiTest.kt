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
import io.kotest.matchers.shouldBe

/**
 * An Aura that grants its host "{T}: Create a token that's a copy of this creature" (Splinter
 * Twin): the copy is made under the host's controller, so the grant is a gift — the Aura reads as a
 * token maker and goes on a creature of our own.
 */
class SplinterTwinCopySelfGrantReadingAiTest : ScenarioTestBase() {
    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    private fun decide(position: (ScenarioBuilder) -> TestGame, check: PuzzleMove.() -> Unit) {
        val result = runner.run(
            AiPuzzle(
                id = "splinter-twin-host", category = PuzzleCategory.LAST_CHANCE,
                expectation = "Enchant our own creature so its copies are ours", aiSeat = 1,
                position = position, check = check,
            ),
            AiProfile.LIVE,
        )
        withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
    }

    init {
        test("Splinter Twin's enchant slot reads beneficial and the Aura as a token maker") {
            val card = cardRegistry.requireCard("Splinter Twin")
            TargetPolarityAnalyzer.forSpell(card) shouldBe listOf(TargetPolarity.BENEFICIAL)
            CardIntentAnalyzer.analyze(card).tags shouldContain IntentTag.TOKEN_MAKER
            AiReadingAudit.read(card).readFully shouldBe true
        }

        test("Splinter Twin goes on our own creature, not the opponent's bigger one") {
            decide({ s ->
                s.withPlayers()
                    .withLandsOnBattlefield(1, "Mountain", 4)
                    .withCardInHand(1, "Splinter Twin")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Craw Wurm")
                    .build()
            }) {
                shouldCast("Splinter Twin")
                shouldTarget("Grizzly Bears")
            }
        }
    }
}
