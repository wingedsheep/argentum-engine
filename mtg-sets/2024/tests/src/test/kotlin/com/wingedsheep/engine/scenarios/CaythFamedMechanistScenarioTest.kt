package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CaythFamedMechanistScenarioTest : ScenarioTestBase() {

    init {
        test("a nontoken creature entering triggers the granted fabricate ability") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cayth, Famed Mechanist")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
