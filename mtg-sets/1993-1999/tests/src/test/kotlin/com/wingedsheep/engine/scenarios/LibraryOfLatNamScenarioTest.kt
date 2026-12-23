package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LibraryOfLatNamScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent can choose to have the caster draw three on the next upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Library of Lat-Nam")
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Mountain")
                .build()
            game.castSpell(1, "Library of Lat-Nam").error shouldBe null
            val decision = game.state.pendingDecision as ChooseOptionDecision
            decision.playerId shouldBe game.player2Id
            game.submitDecision(OptionChosenResponse(decision.id, 0)).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 0
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.handSize(1) shouldBe 3
            game.handSize(2) shouldBe 0
        }
    }
}
