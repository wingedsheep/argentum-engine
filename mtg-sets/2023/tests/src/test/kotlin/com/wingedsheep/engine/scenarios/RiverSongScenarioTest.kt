package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class RiverSongScenarioTest : ScenarioTestBase() {
    init {
        test("the draw step takes the bottom card and leaves the top untouched") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "River Song")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Swamp")
                .withTurnNumber(3)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()

            val library = game.state.getZone(game.player1Id, Zone.LIBRARY)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.getHand(game.player1Id).single() shouldBe library.last()
            game.state.getZone(game.player1Id, Zone.LIBRARY).single() shouldBe library.first()
        }
    }
}
