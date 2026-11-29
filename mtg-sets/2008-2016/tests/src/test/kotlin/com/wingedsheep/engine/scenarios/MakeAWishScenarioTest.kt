package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Make a Wish (ISD #192) — "Return two cards at random from your graveyard to your hand."
 * Exactly two cards come back, picked from any card type, and the spell can't return itself.
 */
class MakeAWishScenarioTest : ScenarioTestBase() {
    private val graveyardCards = listOf("Hill Giant", "Lightning Bolt", "Forest")

    init {
        test("returns exactly two random cards from a graveyard of three") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Make a Wish")
                .withLandsOnBattlefield(1, "Forest", 4)
                .apply { graveyardCards.forEach { withCardInGraveyard(1, it) } }
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Make a Wish").error shouldBe null
            game.resolveStack()

            val returned = graveyardCards.count { game.isInHand(1, it) }
            val stayed = graveyardCards.count { game.isInGraveyard(1, it) }
            withClue("two of the three graveyard cards return to hand, one stays") {
                returned shouldBe 2
                stayed shouldBe 1
            }
            withClue("Make a Wish goes to the graveyard after resolving, not to hand") {
                game.isInGraveyard(1, "Make a Wish") shouldBe true
                game.state.getZone(game.player1Id, Zone.HAND).size shouldBe 2
            }
        }

        test("with only one card in the graveyard, that card returns") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Make a Wish")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInGraveyard(1, "Lightning Bolt")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Make a Wish").error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Lightning Bolt") shouldBe true
            game.isInGraveyard(1, "Make a Wish") shouldBe true
        }
    }
}
