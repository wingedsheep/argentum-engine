package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BriarShieldScenarioTest : ScenarioTestBase() {
    init {
        test("the sacrificed Aura remembers which creature it enchanted") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Briar Shield", "Grizzly Bears")
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bear) shouldBe 3
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Briar Shield")!!,
                cardRegistry.getCard("Briar Shield")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 5
        }
    }
}
