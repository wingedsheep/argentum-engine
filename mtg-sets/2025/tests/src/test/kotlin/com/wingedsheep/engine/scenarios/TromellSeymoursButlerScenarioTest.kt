package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TromellSeymoursButlerScenarioTest : ScenarioTestBase() {
    init {
        test("A different nontoken creature enters with the extra counter") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Tromell, Seymour's Butler")
                .withCardInHand(1, "Ornithopter")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(game.findPermanent("Ornithopter")!!) shouldBe 1
            game.state.projectedState.getPower(game.findPermanent("Tromell, Seymour's Butler")!!) shouldBe 2
        }
    }
}
