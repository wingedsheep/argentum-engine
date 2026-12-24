package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JotunGruntScenarioTest : ScenarioTestBase() {
    init {
        test("a single card in each graveyard cannot pay the first upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jötun Grunt")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(2, "Island")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(1, "Jötun Grunt") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInGraveyard(2, "Island") shouldBe true
        }
    }
}
