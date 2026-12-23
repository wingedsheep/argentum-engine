package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TombstoneStairwellScenarioTest : ScenarioTestBase() {
    init {
        test("each player gets their own graveyard count, then all the Tombspawn die") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tombstone Stairwell")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val tokens = game.findPermanents("Tombspawn")
            tokens.size shouldBe 3
            val projected = game.state.projectedState
            tokens.count { projected.getController(it) == game.player2Id } shouldBe 2
            tokens.all { projected.hasKeyword(it, Keyword.HASTE) } shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanents("Tombspawn").size shouldBe 0
        }
    }
}
