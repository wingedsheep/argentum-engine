package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DanceOfTheDeadScenarioTest : ScenarioTestBase() {
    init {
        test("the reanimated creature gets the bonus tapped and is sacrificed if its Aura is destroyed") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInHand(1, "Dance of the Dead")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            game.castSpellTargetingGraveyardCard(1, "Dance of the Dead", 2, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.state.projectedState.getPower(bears) shouldBe 3
            game.castSpell(1, "Disenchant", game.findPermanent("Dance of the Dead")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }

        test("an opponent who takes the creature pays from their own mana to untap it") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInHand(1, "Dance of the Dead")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withCardInLibrary(2, "Swamp")
                .build()
            game.castSpellTargetingGraveyardCard(1, "Dance of the Dead", 2, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(bears) { it.with(ControllerComponent(game.player2Id)) }
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            val offer = game.getPendingDecision() as YesNoDecision
            offer.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
        }
    }
}
