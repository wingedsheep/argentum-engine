package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AberrantScenarioTest : ScenarioTestBase() {
    init {
        test("ravenous puts five counters on arrival and draws at the threshold") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Aberrant")
                .withLandsOnBattlefield(1, "Forest", 7)
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val aberrant = game.state.getHand(game.player1Id).single()
            game.execute(CastSpell(game.player1Id, aberrant, xValue = 5)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(aberrant) shouldBe 5
            game.isInHand(1, "Swamp") shouldBe true
        }
    }
}
