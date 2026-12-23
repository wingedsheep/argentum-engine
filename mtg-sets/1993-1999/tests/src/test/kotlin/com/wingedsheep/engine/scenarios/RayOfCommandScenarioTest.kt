package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RayOfCommandScenarioTest : ScenarioTestBase() {
    init {
        test("returning control during cleanup taps the formerly stolen creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardInHand(2, "Ray of Command")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Island")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.passPriority()
            game.castSpell(2, "Ray of Command", bears).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(bears) shouldBe game.player2Id
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
        }
    }
}
