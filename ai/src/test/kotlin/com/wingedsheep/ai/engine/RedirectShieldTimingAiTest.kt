package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.puzzles.AiPuzzle
import com.wingedsheep.ai.puzzles.PuzzleCategory
import com.wingedsheep.ai.puzzles.PuzzleRunner
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * A turn-long redirection shield over our own life — "{T}: All combat damage that would be dealt to
 * you by unblocked creatures this turn is dealt to this creature instead" (Kjeldoran Royal Guard),
 * "all damage that would be dealt to you this turn by target attacking creature" (Shimian Night
 * Stalker). It is a shield like a prevention one: spent only if damage comes at us this turn, so on
 * our own turn — when nobody attacks us — tapping for it throws the creature's turn away.
 */
class RedirectShieldTimingAiTest : ScenarioTestBase() {

    private val runner by lazy { PuzzleRunner(cardRegistry) { scenario() } }

    init {
        test("the redirect-to-self shields have a timing reading") {
            for (card in listOf("Kjeldoran Royal Guard", "Shimian Night Stalker")) {
                val reading = AiReadingAudit.read(cardRegistry.requireCard(card))
                withClue("$card: $reading") { reading.readFully shouldBe true }
            }
        }

        test("Kjeldoran Royal Guard is not tapped for its shield on our own turn") {
            val result = runner.run(
                AiPuzzle(
                    id = "redirect-shield-own-turn", category = PuzzleCategory.PRIORITY_TIMING,
                    expectation = "A shield over our life is spent only on a turn someone attacks us", aiSeat = 1,
                    position = { s ->
                        s.withPlayers()
                            .withActivePlayer(1)
                            .withCardOnBattlefield(1, "Kjeldoran Royal Guard")
                            .withCardOnBattlefield(2, "Hill Giant")
                            .apply { repeat(4) { withCardInLibrary(1, "Plains"); withCardInLibrary(2, "Mountain") } }
                            .build()
                            .also { it.advanceToPriority(1, Step.PRECOMBAT_MAIN) }
                    },
                    check = { shouldNotActivate("Kjeldoran Royal Guard") },
                ),
                AiProfile.LIVE,
            )
            withClue("chose ${result.move}: ${result.failure}") { result.passed shouldBe true }
        }
    }
}
