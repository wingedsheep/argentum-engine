package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ScrivTheObligatorScenarioTest : ScenarioTestBase() {
    init {
        test("Entering creates a Contract on the opposing creature") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Scriv, the Obligator")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val host = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Scriv, the Obligator").error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() != null) game.selectTargets(listOf(host)).error shouldBe null
            game.resolveStack()
            val contract = game.findPermanent("Contract")!!
            game.state.getEntity(contract)!!.get<AttachedToComponent>()!!.targetId shouldBe host
        }
    }
}
