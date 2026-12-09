package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Giantbaiting (SHM #207) — {2}{R/G} Sorcery.
 * "Create a 4/4 red and green Giant Warrior creature token with haste. Exile it at the beginning
 * of the next end step. Conspire."
 */
class GiantbaitingScenarioTest : ScenarioTestBase() {

    init {
        test("creates a 4/4 haste Giant Warrior that is exiled at the next end step") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Giantbaiting")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Giantbaiting").error shouldBe null
            game.resolveStack()

            val giant = game.findPermanents("Giant Warrior Token").single()
            game.state.projectedState.getPower(giant) shouldBe 4
            game.state.projectedState.getToughness(giant) shouldBe 4
            game.state.projectedState.hasKeyword(giant, Keyword.HASTE) shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            withClue("the delayed trigger exiles the token at the end step") {
                game.findPermanents("Giant Warrior Token").isEmpty() shouldBe true
            }
        }

        test("conspiring with two red creatures makes a second Giant") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Giantbaiting")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val spell = game.findCardsInHand(1, "Giantbaiting").single()
            game.execute(
                CastSpell(
                    playerId = game.player1Id,
                    cardId = spell,
                    conspiredCreatures = game.findPermanents("Raging Goblin"),
                )
            ).error shouldBe null
            game.resolveStack()

            game.findPermanents("Giant Warrior Token").size shouldBe 2
        }
    }
}
