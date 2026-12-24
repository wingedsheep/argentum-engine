package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.PreparedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EccentricPestfinderScenarioTest : ScenarioTestBase() {
    init {
        test("Gaining life before the end step prepares Turn Stones") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Eccentric Pestfinder")
                .withCardInHand(1, "Venerable Monk")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Venerable Monk").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            val finder = game.findPermanent("Eccentric Pestfinder")!!
            game.state.getEntity(finder)!!.has<PreparedComponent>() shouldBe true
            game.state.getExile(game.player1Id).size shouldBe 1
        }
    }
}
