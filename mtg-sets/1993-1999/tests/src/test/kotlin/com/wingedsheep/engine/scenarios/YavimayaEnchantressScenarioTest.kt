package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Yavimaya Enchantress (UDS #125).
 *
 * "This creature gets +1/+1 for each enchantment on the battlefield." — every enchantment counts,
 * whoever controls it.
 */
class YavimayaEnchantressScenarioTest : ScenarioTestBase() {

    init {
        context("Yavimaya Enchantress") {

            test("with no enchantments out it is a 2/2") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Yavimaya Enchantress")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val enchantress = game.findPermanent("Yavimaya Enchantress")!!
                game.state.projectedState.getPower(enchantress) shouldBe 2
                game.state.projectedState.getToughness(enchantress) shouldBe 2
            }

            test("enchantments on both sides of the table each add +1/+1") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Yavimaya Enchantress")
                    .withCardOnBattlefield(1, "Fervor")
                    .withCardOnBattlefield(2, "Bad Moon")
                    .withCardOnBattlefield(2, "Crusade")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val enchantress = game.findPermanent("Yavimaya Enchantress")!!
                withClue("2/2 base + 3 enchantments (one mine, two the opponent's)") {
                    game.state.projectedState.getPower(enchantress) shouldBe 5
                    game.state.projectedState.getToughness(enchantress) shouldBe 5
                }
            }
        }
    }
}
