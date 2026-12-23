package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GrevenPredatorCaptainScenarioTest : ScenarioTestBase() {
    init {
        test("sacrificing another creature uses its power and toughness before it leaves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Greven, Predator Captain")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Greven, Predator Captain" to 2)).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.state.getHand(game.player1Id).size shouldBe 2
            game.getLifeTotal(1) shouldBe 18
            game.state.projectedState.getPower(game.findPermanent("Greven, Predator Captain")!!) shouldBe 7
        }
    }
}
