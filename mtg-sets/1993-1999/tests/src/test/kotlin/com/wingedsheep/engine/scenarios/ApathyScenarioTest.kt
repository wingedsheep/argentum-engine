package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ApathyScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted creature's controller chooses and discards, even for an opposing Aura") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardAttachedTo(2, "Apathy", "Grizzly Bears")
                .withCardInHand(1, "Forest")
                .withCardInHand(2, "Island")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getPendingDecision()?.playerId shouldBe game.player1Id
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe true
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInHand(2, "Island") shouldBe true
            game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe false
        }
    }
}
