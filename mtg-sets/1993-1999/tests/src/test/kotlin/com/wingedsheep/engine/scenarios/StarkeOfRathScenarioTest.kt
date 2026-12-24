package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class StarkeOfRathScenarioTest : ScenarioTestBase() {
    init {
        test("uses the former controller of the destroyed permanent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Starke of Rath")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Starke of Rath")!!,
                cardRegistry.getCard("Starke of Rath")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.state.projectedState.getController(game.findPermanent("Starke of Rath")!!) shouldBe game.player2Id
        }
    }
}
