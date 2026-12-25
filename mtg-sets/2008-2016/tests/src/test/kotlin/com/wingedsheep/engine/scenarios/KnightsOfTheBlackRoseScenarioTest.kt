package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KnightsOfTheBlackRoseScenarioTest : ScenarioTestBase() {

    init {
        test("the monarch at the start of the turn determines the drain") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Knights of the Black Rose")
                .withCardInHand(2, "Court of Grace")
                .withLandsOnBattlefield(2, "Plains", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(3) { withCardInLibrary(2, "Swamp") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.copy(monarch = game.player1Id)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.monarchAtTurnStart shouldBe game.player1Id
            game.castSpell(2, "Court of Grace").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.monarch shouldBe game.player2Id
            game.getLifeTotal(1) shouldBe 22
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
