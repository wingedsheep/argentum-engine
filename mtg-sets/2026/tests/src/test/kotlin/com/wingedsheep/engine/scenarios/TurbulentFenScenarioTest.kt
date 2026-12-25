package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TurbulentFenScenarioTest : ScenarioTestBase() {
    init {
        test("Eight opposing lands satisfy the untapped entry condition") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Turbulent Fen")
                .withLandsOnBattlefield(2, "Plains", 8)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Turbulent Fen").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe false
        }
    }
}
