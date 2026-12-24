package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ReedRichardsSmartestManScenarioTest : ScenarioTestBase() {

    init {
        test("only the first qualifying draw of the turn becomes four cards") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Reed Richards, Smartest Man")
                .withCardInHand(1, "Divination")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 6)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Divination").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 6
            game.castSpell(1, "Divination").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 7
        }
    }
}
