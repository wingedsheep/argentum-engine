package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SpellpyrePhoenixScenarioTest : ScenarioTestBase() {
    init {
        test("two cycling activations return the Phoenix from the graveyard at end of turn") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Lava Serpent")
                .withCardInHand(1, "Drannith Stinger")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInGraveyard(1, "Spellpyre Phoenix")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Plains")
                .build()
            game.cycleCard(1, "Lava Serpent").error shouldBe null
            game.resolveStack()
            game.cycleCard(1, "Drannith Stinger").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInHand(1, "Spellpyre Phoenix") shouldBe true
        }
    }
}
