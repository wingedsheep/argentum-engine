package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Fracturing Gust — "Destroy all artifacts and enchantments. You gain 2 life for each permanent
 * destroyed this way." An indestructible artifact survives and isn't counted.
 */
class FracturingGustScenarioTest : ScenarioTestBase() {

    init {
        context("Fracturing Gust") {

            test("destroys artifacts and enchantments on both sides and gains 2 life for each one destroyed") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Fracturing Gust")
                    .withLandsOnBattlefield(1, "Forest", 5)
                    .withCardOnBattlefield(1, "Glorious Anthem")
                    .withCardOnBattlefield(2, "Memnite")
                    .withCardOnBattlefield(2, "Darksteel Myr")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Fracturing Gust").error shouldBe null
                game.resolveStack()

                withClue("destructible artifacts and enchantments die, whoever controls them") {
                    game.isOnBattlefield("Glorious Anthem") shouldBe false
                    game.isOnBattlefield("Memnite") shouldBe false
                }
                withClue("indestructible artifact and non-artifact creature survive") {
                    game.isOnBattlefield("Darksteel Myr") shouldBe true
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                }
                withClue("two permanents destroyed -> 4 life; Darksteel Myr isn't counted") {
                    game.getLifeTotal(1) shouldBe 24
                    game.getLifeTotal(2) shouldBe 20
                }
            }
        }
    }
}
