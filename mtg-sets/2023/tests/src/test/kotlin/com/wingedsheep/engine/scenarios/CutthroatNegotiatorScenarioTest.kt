package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CutthroatNegotiatorScenarioTest : ScenarioTestBase() {

    init {
        test("parley counts nonlands across players and both draw their revealed card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cutthroat Negotiator")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Cutthroat Negotiator" to 2)).error shouldBe null

            game.resolveStack()
            game.isInHand(1, "Forest") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe true
            val treasure = game.findPermanents("Treasure").single()
            game.state.getEntity(treasure)!!.has<TappedComponent>() shouldBe true
        }
    }
}
