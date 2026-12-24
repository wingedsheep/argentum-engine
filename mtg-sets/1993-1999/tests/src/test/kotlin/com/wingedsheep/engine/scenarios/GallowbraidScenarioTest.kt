package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GallowbraidScenarioTest : ScenarioTestBase() {
    init {
        test("life is charged after adding the age counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Gallowbraid")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            game.isOnBattlefield("Gallowbraid") shouldBe true
        }
    }
}
