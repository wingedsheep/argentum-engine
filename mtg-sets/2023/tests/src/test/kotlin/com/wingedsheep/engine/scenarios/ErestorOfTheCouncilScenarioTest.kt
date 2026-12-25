package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ErestorOfTheCouncilScenarioTest : ScenarioTestBase() {

    init {
        test("matching voters get a Treasure and voting finishes just once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Erestor of the Council")
                .withCardInHand(1, "Plea for Power")
                .withLandsOnBattlefield(1, "Island", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Plea for Power").error shouldBe null
            game.resolveStack()
            repeat(2) {
                val vote = game.getPendingDecision() as ChooseOptionDecision
                game.submitDecision(OptionChosenResponse(vote.id, 1)).error shouldBe null
            }
            game.resolveStack()

            game.handSize(1) shouldBe 4
            val treasure = game.findPermanents("Treasure").single()
            game.state.projectedState.getController(treasure) shouldBe game.player2Id
        }
    }
}
