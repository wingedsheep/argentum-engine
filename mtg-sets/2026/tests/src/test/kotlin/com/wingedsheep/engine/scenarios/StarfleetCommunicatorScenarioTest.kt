package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class StarfleetCommunicatorScenarioTest : ScenarioTestBase() {

    init {
        test("copying a permanent spell leaves the equipment and a token copy") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Starfleet Communicator")
                .withLandsOnBattlefield(1, "Plains", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Starfleet Communicator").error shouldBe null
            game.resolveStack()
            val equipment = game.findPermanents("Starfleet Communicator")
            equipment.size shouldBe 2
            equipment.count { game.state.getEntity(it)?.get<TokenComponent>() != null } shouldBe 1
        }
    }
}
