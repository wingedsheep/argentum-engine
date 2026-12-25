package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ShiftingWallScenarioTest : ScenarioTestBase() {
    init {
        test("Mana paid for X determines the number of counters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Shifting Wall")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Shifting Wall").single(), xValue = 3
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Shifting Wall")!!) shouldBe 3
        }
    }
}
