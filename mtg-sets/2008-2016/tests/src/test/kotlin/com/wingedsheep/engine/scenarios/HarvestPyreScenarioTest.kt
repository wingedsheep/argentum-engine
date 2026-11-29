package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Harvest Pyre — {1}{R} Instant.
 * "As an additional cost to cast this spell, exile X cards from your graveyard.
 *  Harvest Pyre deals X damage to target creature."
 *
 * X is the number of cards exiled (any card type), and may be 0.
 */
class HarvestPyreScenarioTest : ScenarioTestBase() {

    init {
        context("Harvest Pyre") {
            test("deals damage equal to the number of cards exiled, of any card type") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Harvest Pyre")
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(1, "Shock")
                    .withCardInGraveyard(1, "Mountain")
                    .withCardOnBattlefield(2, "Hill Giant") // 3/3
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val result = game.castSpellWithExileCost(
                    1, "Harvest Pyre", listOf("Grizzly Bears", "Shock", "Mountain"), "Hill Giant"
                )
                withClue("cast should succeed: ${result.error}") { result.error shouldBe null }
                game.isInGraveyard(1, "Grizzly Bears") shouldBe false
                game.isInGraveyard(1, "Shock") shouldBe false

                game.resolveStack()

                withClue("3 damage kills the 3/3 Hill Giant") {
                    game.isOnBattlefield("Hill Giant") shouldBe false
                }
            }

            test("exiling fewer cards than the creature's toughness leaves it alive") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Harvest Pyre")
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(1, "Shock")
                    .withCardInGraveyard(1, "Glory Seeker")
                    .withCardOnBattlefield(2, "Hill Giant") // 3/3
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val result = game.castSpellWithExileCost(
                    1, "Harvest Pyre", listOf("Grizzly Bears", "Shock"), "Hill Giant"
                )
                withClue("cast should succeed: ${result.error}") { result.error shouldBe null }
                withClue("the unchosen card stays in the graveyard") {
                    game.isInGraveyard(1, "Glory Seeker") shouldBe true
                }

                game.resolveStack()

                withClue("2 damage does not kill the 3/3 Hill Giant") {
                    game.isOnBattlefield("Hill Giant") shouldBe true
                }
            }

            test("is castable with an empty graveyard for X = 0") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Harvest Pyre")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val result = game.castSpellWithExileCost(1, "Harvest Pyre", emptyList(), "Hill Giant")
                withClue("X = 0 cast should succeed: ${result.error}") { result.error shouldBe null }

                game.resolveStack()

                game.isOnBattlefield("Hill Giant") shouldBe true
            }
        }
    }
}
