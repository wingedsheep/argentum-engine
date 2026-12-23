package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UrborgStalkerScenarioTest : ScenarioTestBase() {
    init {
        test("the upkeep check belongs to the active player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Urborg Stalker")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Ornithopter")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 19
        }

        test("a land and a black creature do not meet the condition") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Urborg Stalker")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Drudge Skeletons")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 20
        }
    }
}
