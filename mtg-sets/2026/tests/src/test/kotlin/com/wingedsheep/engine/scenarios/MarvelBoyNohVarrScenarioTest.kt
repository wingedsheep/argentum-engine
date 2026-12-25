package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MarvelBoyNohVarrScenarioTest : ScenarioTestBase() {
    init {
        test("another creature entering excludes Marvel Boy himself in a combined trigger") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardInHand(1, "Marvel Boy, Noh-Varr")
                .withCardInHand(1, "Silvercoat Lion")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Marvel Boy, Noh-Varr").error shouldBe null
            game.resolveStack()
            val hero = game.findPermanent("Marvel Boy, Noh-Varr")!!
            game.state.projectedState.getPower(hero) shouldBe 1

            game.castSpell(1, "Silvercoat Lion").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(hero) shouldBe 2
        }
    }
}
