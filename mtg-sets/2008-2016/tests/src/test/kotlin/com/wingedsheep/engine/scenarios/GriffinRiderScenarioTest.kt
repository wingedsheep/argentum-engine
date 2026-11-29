package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Griffin Rider (M12 #20) — {1}{W} Creature — Human Knight 1/1.
 *
 *   As long as you control a Griffin creature, this creature gets +3/+3 and has flying.
 */
class GriffinRiderScenarioTest : ScenarioTestBase() {
    init {
        context("Griffin Rider") {

            test("without a Griffin it is a plain 1/1") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Griffin Rider")
                    .withCardOnBattlefield(2, "Wild Griffin")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val rider = game.findPermanent("Griffin Rider")!!
                game.state.projectedState.getPower(rider) shouldBe 1
                game.state.projectedState.getToughness(rider) shouldBe 1
                game.state.projectedState.hasKeyword(rider, Keyword.FLYING) shouldBe false
            }

            test("controlling a Griffin makes it a 4/4 flier") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Griffin Rider")
                    .withCardOnBattlefield(1, "Wild Griffin")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val rider = game.findPermanent("Griffin Rider")!!
                game.state.projectedState.getPower(rider) shouldBe 4
                game.state.projectedState.getToughness(rider) shouldBe 4
                game.state.projectedState.hasKeyword(rider, Keyword.FLYING) shouldBe true
            }
        }
    }
}
