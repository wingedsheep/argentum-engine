package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShelindaYevonAcolyteScenarioTest : ScenarioTestBase() {
    init {
        test("The smaller creature gets a counter but a larger one grows Shelinda") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Shelinda, Yevon Acolyte")
                .withCardInHand(1, "Ornithopter")
                .withCardInHand(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Hill Giant").error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Ornithopter")!!) shouldBe 1
            projected.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
            projected.getPower(game.findPermanent("Shelinda, Yevon Acolyte")!!) shouldBe 3
        }
    }
}
