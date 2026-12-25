package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TraverseEternityScenarioTest : ScenarioTestBase() {

    init {
        test("a more expensive nonhistoric permanent is ignored") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Traverse Eternity")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(1, "Craw Wurm")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Traverse Eternity").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
        }
    }
}
