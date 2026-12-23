package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RevekaWizardSavantScenarioTest : ScenarioTestBase() {
    init {
        test("Reveka deals two damage and stays tapped for just her next untap step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Reveka, Wizard Savant")
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .build()
            val reveka = game.findPermanent("Reveka, Wizard Savant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(ActivateAbility(
                game.player1Id, reveka,
                cardRegistry.getCard("Reveka, Wizard Savant")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            repeat(2) { turn ->
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.activePlayerId shouldBe game.player1Id
                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
                game.state.getEntity(reveka)!!.has<TappedComponent>() shouldBe (turn == 0)
                if (turn == 0) game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            }
        }

        test("she stays tapped through her next untap step even if an opponent controlled her as it resolved") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Reveka, Wizard Savant")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Swamp")
                .withCardInHand(2, "Ray of Command")
                .withLandsOnBattlefield(2, "Island", 4)
                .build()
            val reveka = game.findPermanent("Reveka, Wizard Savant")!!
            game.execute(ActivateAbility(
                game.player1Id, reveka,
                cardRegistry.getCard("Reveka, Wizard Savant")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.passPriority()
            game.castSpell(2, "Ray of Command", reveka).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            game.state.projectedState.getController(reveka) shouldBe game.player2Id
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getController(reveka) shouldBe game.player1Id
            game.state.getEntity(reveka)!!.has<TappedComponent>() shouldBe true
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.state.getEntity(reveka)!!.has<TappedComponent>() shouldBe true
        }
    }
}
