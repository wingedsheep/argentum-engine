package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FirstFamilyScenarioTest : ScenarioTestBase() {

    init {
        test("a color shared by a permanent and a spell counts once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Walking Corpse")
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "First Family")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "First Family").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 3
            game.getLifeTotal(1) shouldBe 23
        }
    }
}
