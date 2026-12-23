package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OrcishFarmerScenarioTest : ScenarioTestBase() {
    init {
        test("the land reverts by its controller's next untap step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Orcish Farmer")
                .withCardOnBattlefield(2, "Island")
                .build()
            val land = game.findPermanent("Island")!!
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Orcish Farmer")!!,
                cardRegistry.getCard("Orcish Farmer")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(land))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasSubtype(land, "Swamp") shouldBe true
            game.state.projectedState.hasSubtype(land, "Island") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.hasSubtype(land, "Island") shouldBe true
            game.state.projectedState.hasSubtype(land, "Swamp") shouldBe false
        }
    }
}
