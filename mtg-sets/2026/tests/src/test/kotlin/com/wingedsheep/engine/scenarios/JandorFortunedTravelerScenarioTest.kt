package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JandorFortunedTravelerScenarioTest : ScenarioTestBase() {

    init {
        test("a Beast acquires the Mount type and saddle but a Bear does not") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jandor, Fortuned Traveler")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Rumbling Baloth")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            val baloth = game.findPermanent("Rumbling Baloth")!!
            projected.hasSubtype(baloth, "Mount") shouldBe true
            projected.saddleRequirement(baloth, cardRegistry.getCard("Rumbling Baloth")) shouldBe 2
            projected.hasSubtype(game.findPermanent("Grizzly Bears")!!, "Mount") shouldBe false
        }
    }
}
