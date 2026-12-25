package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChiefMagistrateOfMercadiaScenarioTest : ScenarioTestBase() {

    init {
        test("the entering Magistrate claims the crown") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Chief Magistrate of Mercadia")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Chief Magistrate of Mercadia").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.monarch shouldBe game.player1Id
        }
    }
}
