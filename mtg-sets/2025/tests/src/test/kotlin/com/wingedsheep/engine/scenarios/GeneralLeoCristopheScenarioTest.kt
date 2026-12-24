package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GeneralLeoCristopheScenarioTest : ScenarioTestBase() {
    init {
        test("Count the returned creature and General Leo when placing counters") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "General Leo Cristophe")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            game.castSpell(1, "General Leo Cristophe").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(bear)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.state.projectedState.getPower(game.findPermanent("General Leo Cristophe")!!) shouldBe 4
        }
    }
}
