package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FaerieBladecrafterScenarioTest : ScenarioTestBase() {

    init {
        test("the death trigger drains for the power the creature last had") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Faerie Bladecrafter")
                .withCardAttachedTo(1, "Unholy Strength", "Faerie Bladecrafter")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Murder", game.findPermanent("Faerie Bladecrafter")!!).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 24
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
