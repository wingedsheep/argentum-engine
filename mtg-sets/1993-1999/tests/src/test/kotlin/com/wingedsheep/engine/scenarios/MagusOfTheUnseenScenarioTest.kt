package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MagusOfTheUnseenScenarioTest : ScenarioTestBase() {
    init {
        test("the artifact untaps immediately and taps again on returning to its prior controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sol Ring", tapped = true)
                .withCardOnBattlefield(2, "Magus of the Unseen")
                .withLandsOnBattlefield(2, "Island", 2)
                .build()
            val artifact = game.findPermanent("Sol Ring")!!
            game.passPriority()
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent("Magus of the Unseen")!!,
                cardRegistry.getCard("Magus of the Unseen")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(artifact))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(artifact) shouldBe game.player2Id
            game.state.getEntity(artifact)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getController(artifact) shouldBe game.player1Id
            game.state.getEntity(artifact)!!.has<TappedComponent>() shouldBe true
        }
    }
}
