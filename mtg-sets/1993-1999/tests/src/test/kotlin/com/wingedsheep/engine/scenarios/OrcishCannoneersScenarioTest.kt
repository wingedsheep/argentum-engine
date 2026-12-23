package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class OrcishCannoneersScenarioTest : ScenarioTestBase() {
    init {
        test("shooting a creature costs its controller three life in damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Orcish Cannoneers")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Orcish Cannoneers")!!,
                cardRegistry.getCard("Orcish Cannoneers")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 17
        }
    }
}
