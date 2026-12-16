package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Spiketail Drakeling — Sacrifice: counter target spell unless its controller pays {2}. */
class SpiketailDrakelingScenarioTest : ScenarioTestBase() {
    init {
        test("counters a spell whose controller is tapped out") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Spiketail Drakeling")
                .withCardInHand(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Forest")
                .build()

            val bears = game.findCardsInHand(2, "Grizzly Bears").single()
            game.castSpell(2, "Grizzly Bears").error shouldBe null
            game.passPriority()

            val drakeling = game.findPermanent("Spiketail Drakeling")!!
            val ability = cardRegistry.getCard("Spiketail Drakeling")!!.activatedAbilities.single().id
            game.execute(
                ActivateAbility(game.player1Id, drakeling, ability, targets = listOf(ChosenTarget.Spell(bears)))
            ).error shouldBe null
            game.resolveStack()
            while (game.getPendingDecision() is YesNoDecision) {
                game.answerYesNo(false)
                game.resolveStack()
            }

            game.isInGraveyard(1, "Spiketail Drakeling") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }
    }
}
