package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JhoiraWeatherlightCorsairScenarioTest : ScenarioTestBase() {

    init {
        test("attack puts a historic permanent under your control and costs its mana value") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jhoira, Weatherlight Corsair")
                .withCardInLibrary(2, "Sol Ring")
                .withCardInLibrary(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Jhoira, Weatherlight Corsair" to 2)).error shouldBe null

            if (game.state.pendingDecision is ChooseTargetsDecision) game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            val ring = game.findPermanent("Sol Ring")!!
            game.state.projectedState.getController(ring) shouldBe game.player1Id
            game.getLifeTotal(1) shouldBe 19
            game.librarySize(2) shouldBe 1
        }
    }
}
