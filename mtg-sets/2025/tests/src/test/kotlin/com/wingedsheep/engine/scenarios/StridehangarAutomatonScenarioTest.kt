package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class StridehangarAutomatonScenarioTest : ScenarioTestBase() {

    init {
        test("a pair of Servos adds a single flying Thopter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Stridehangar Automaton")
                .withCardInHand(1, "Servo Exhibition")
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Servo Exhibition").error shouldBe null
            game.resolveStack()
            game.findPermanents("Servo Token").size shouldBe 2
            val thopter = game.findPermanents("Thopter").single()
            game.state.projectedState.getPower(thopter) shouldBe 2
            game.state.projectedState.hasKeyword(thopter, Keyword.FLYING) shouldBe true
        }
    }
}
