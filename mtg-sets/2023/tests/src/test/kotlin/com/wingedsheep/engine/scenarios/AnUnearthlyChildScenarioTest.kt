package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AnUnearthlyChildScenarioTest : ScenarioTestBase() {

    init {
        test("a companion is found even with no Doctor in the library") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "An Unearthly Child")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Amy Pond")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "An Unearthly Child").error shouldBe null
            game.resolveStack()
            game.findCardsInHand(1, "Amy Pond").size shouldBe 1
        }
    }
}
