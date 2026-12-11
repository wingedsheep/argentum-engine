package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for Fog Elemental (Weatherlight #40).
 *
 * Oracle: "Flying / When this creature attacks or blocks, sacrifice it at end of combat."
 */
class FogElementalScenarioTest : ScenarioTestBase() {

    init {
        context("Fog Elemental") {

            test("attacking sacrifices it at end of combat, after it dealt its damage") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Fog Elemental")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Fog Elemental" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
                game.resolveStack()

                withClue("its 4 combat damage landed before the sacrifice") {
                    game.getLifeTotal(2) shouldBe 16
                }
                game.isOnBattlefield("Fog Elemental") shouldBe false
                game.isInGraveyard(1, "Fog Elemental") shouldBe true
            }

            test("blocking sacrifices it at end of combat") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Fog Elemental")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Fog Elemental" to listOf("Grizzly Bears"))).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
                game.resolveStack()

                withClue("the Bears died to the 4/4 blocker") {
                    game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                }
                withClue("the Elemental survived the damage but is sacrificed at end of combat") {
                    game.isOnBattlefield("Fog Elemental") shouldBe false
                    game.isInGraveyard(1, "Fog Elemental") shouldBe true
                }
            }

            test("staying home leaves it on the battlefield") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Fog Elemental")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
                game.resolveStack()

                game.isOnBattlefield("Fog Elemental") shouldBe true
            }
        }
    }
}
