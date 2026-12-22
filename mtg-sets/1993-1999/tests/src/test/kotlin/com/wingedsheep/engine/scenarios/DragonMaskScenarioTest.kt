package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class DragonMaskScenarioTest : ScenarioTestBase() {
    private fun activateMask(): TestGame {
        val game = scenario().withPlayers()
            .withCardOnBattlefield(1, "Dragon Mask")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withLandsOnBattlefield(1, "Forest", 3)
            .build()
        val bears = game.findPermanent("Grizzly Bears")!!
        game.execute(
            ActivateAbility(
                playerId = game.player1Id,
                sourceId = game.findPermanent("Dragon Mask")!!,
                abilityId = cardRegistry.getCard("Dragon Mask")!!.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(bears))
            )
        ).error shouldBe null
        game.resolveStack()
        game.state.projectedState.getPower(bears) shouldBe 4
        game.state.projectedState.getToughness(bears) shouldBe 4
        return game
    }

    init {
        test("the delayed trigger returns the creature even if the Mask has left play") {
            val game = activateMask()
            game.state = game.zones.moveToZone(game.state, game.findPermanent("Dragon Mask")!!, Zone.GRAVEYARD).state
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }

        test("the delayed trigger cannot retrieve the creature from the graveyard") {
            val game = activateMask()
            game.state = game.zones.moveToZone(game.state, game.findPermanent("Grizzly Bears")!!, Zone.GRAVEYARD).state
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
