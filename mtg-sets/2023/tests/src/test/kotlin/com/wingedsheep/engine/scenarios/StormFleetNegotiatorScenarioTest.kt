package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class StormFleetNegotiatorScenarioTest : ScenarioTestBase() {

    init {
        test("only the nonland makes a Map and both players draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Storm Fleet Negotiator")
                .apply { repeat(1) { withCardInLibrary(1, "Grizzly Bears") } }
                .withCardInLibrary(2, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Storm Fleet Negotiator" to 2)).error shouldBe null

            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Forest") shouldBe true
            game.findPermanents("Map").size shouldBe 1
        }
    }
}
