package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DisorderInTheCourtScenarioTest : ScenarioTestBase() {
    init {
        test("a targeted creature returns tapped to its owner at the next end step") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Disorder in the Court")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castXSpell(1, "Disorder in the Court", 1, bears).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.findPermanents("Clue").size shouldBe 1

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            val returned = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getController(returned) shouldBe game.player2Id
            game.state.getEntity(returned)?.has<TappedComponent>() shouldBe true
        }
    }
}
