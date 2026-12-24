package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ElrondOfTheWhiteCouncilScenarioTest : ScenarioTestBase() {

    init {
        test("two aid votes put two counters on each creature the controller has") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Elrond of the White Council")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Elrond of the White Council").error shouldBe null
            game.resolveStack()
            repeat(2) {
                val vote = game.getPendingDecision() as ChooseOptionDecision
                game.submitDecision(OptionChosenResponse(vote.id, 1)).error shouldBe null
            }
            game.resolveStack()

            game.state.projectedState.getPower(game.findPermanent("Elrond of the White Council")!!) shouldBe 5
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 4
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
