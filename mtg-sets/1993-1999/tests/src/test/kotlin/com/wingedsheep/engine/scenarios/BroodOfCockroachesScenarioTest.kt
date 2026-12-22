package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BroodOfCockroachesScenarioTest : ScenarioTestBase() {

    init {
        test("life loss and return both wait for the next end step") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Brood of Cockroaches")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Brood of Cockroaches")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Brood of Cockroaches") shouldBe true
            game.getLifeTotal(1) shouldBe 20

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.isInHand(1, "Brood of Cockroaches") shouldBe true
        }
    }
}
