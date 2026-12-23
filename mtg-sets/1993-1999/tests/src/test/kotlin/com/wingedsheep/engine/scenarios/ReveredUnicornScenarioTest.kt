package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ReveredUnicornScenarioTest : ScenarioTestBase() {
    init {
        test("unpaid upkeep still counts the newly placed age counter after leaving") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Revered Unicorn")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(1, "Revered Unicorn") shouldBe true
            game.getLifeTotal(1) shouldBe 21
        }
    }
}
