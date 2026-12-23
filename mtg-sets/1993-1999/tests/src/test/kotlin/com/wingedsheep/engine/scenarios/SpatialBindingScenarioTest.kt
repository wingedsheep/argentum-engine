package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SpatialBindingScenarioTest : ScenarioTestBase() {
    init {
        test("keeps a permanent in phase through its next untap but expires at my next upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Spatial Binding")
                .withCardOnBattlefield(2, "Sandbar Crocodile")
                .withCardOnBattlefield(2, "Merfolk Raiders")
                .withCardInLibrary(2, "Island")
                .build()
            val protected = game.findPermanent("Sandbar Crocodile")!!
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Spatial Binding")!!,
                cardRegistry.getCard("Spatial Binding")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(protected))
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getBattlefield().contains(protected) shouldBe true
            game.state.projectedState.hasKeyword(protected, AbilityFlag.CANT_PHASE_OUT) shouldBe true
            game.isOnBattlefield("Merfolk Raiders") shouldBe false
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.hasKeyword(protected, AbilityFlag.CANT_PHASE_OUT) shouldBe false
        }
    }
}
