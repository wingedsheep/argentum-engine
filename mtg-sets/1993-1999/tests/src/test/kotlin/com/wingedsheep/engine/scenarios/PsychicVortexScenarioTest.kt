package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PsychicVortexScenarioTest : ScenarioTestBase() {
    init {
        test("the upkeep draw is optional and the end step costs a land and the entire hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Psychic Vortex")
                .withLandsOnBattlefield(2, "Island", 1)
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(2, "Forest")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.getHand(game.player2Id).size shouldBe 1
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(2, "Island") shouldBe true
            game.isInGraveyard(2, "Plains") shouldBe true
            game.isInGraveyard(2, "Forest") shouldBe true
        }
    }
}
