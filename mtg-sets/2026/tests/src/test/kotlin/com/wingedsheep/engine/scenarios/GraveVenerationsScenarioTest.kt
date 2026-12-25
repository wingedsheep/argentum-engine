package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GraveVenerationsScenarioTest : ScenarioTestBase() {

    init {
        test("a friendly creature death drains the opponent independently of the monarchy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grave Venerations")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 21
            game.getLifeTotal(2) shouldBe 19
        }
    }
}
