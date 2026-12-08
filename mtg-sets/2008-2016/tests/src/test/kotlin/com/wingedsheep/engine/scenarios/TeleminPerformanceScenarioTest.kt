package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Telemin Performance (CON #35) — {3}{U}{U} Sorcery.
 *
 *   Target opponent reveals cards from the top of their library until they reveal a creature card.
 *   That player puts all noncreature cards revealed this way into their graveyard, then you put the
 *   creature card onto the battlefield under your control.
 */
class TeleminPerformanceScenarioTest : ScenarioTestBase() {

    init {
        test("mills the noncreature cards and steals the first creature card") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Telemin Performance")
                .withLandsOnBattlefield(1, "Island", 5)
                // Opponent's library, top first.
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Giant Growth")
                .withCardInLibrary(2, "Grizzly Bears")
                .withCardInLibrary(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Telemin Performance", 2).error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears").shouldNotBeNull()
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.findCardsInGraveyard(2, "Forest").size shouldBe 1
            game.findCardsInGraveyard(2, "Giant Growth").size shouldBe 1
            game.graveyardSize(2) shouldBe 2
            game.librarySize(2) shouldBe 1
            game.findCardsInLibrary(2, "Hill Giant").size shouldBe 1
        }

        test("with no creature card the whole library goes to the graveyard") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Telemin Performance")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Giant Growth")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Telemin Performance", 2).error shouldBe null
            game.resolveStack()

            game.librarySize(2) shouldBe 0
            game.graveyardSize(2) shouldBe 3
        }
    }
}
