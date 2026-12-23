package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class FyndhornPollenScenarioTest : ScenarioTestBase() {
    init {
        test("temporary and static power reductions stack for both players") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Fyndhorn Pollen")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bear) shouldBe 1
            val ability = cardRegistry.getCard("Fyndhorn Pollen")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, game.findPermanent("Fyndhorn Pollen")!!, ability.id)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 0
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 1
        }
    }
}
