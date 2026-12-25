package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DarksteelAngelScenarioTest : ScenarioTestBase() {

    init {
        test("only friendly creatures resist minus counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Darksteel Angel")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Black Sun's Zenith")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Black Sun's Zenith", 1).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 2
        }
    }
}
