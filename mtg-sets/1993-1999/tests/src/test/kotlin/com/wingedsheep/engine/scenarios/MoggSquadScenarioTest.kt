package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MoggSquadScenarioTest : ScenarioTestBase() {
    init {
        test("counts other creatures on both sides and survives until the third enters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mogg Squad")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Ornithopter")
                .build()
            val squad = game.findPermanent("Mogg Squad")!!
            game.state.projectedState.getPower(squad) shouldBe 1
            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Mogg Squad") shouldBe true
        }
    }
}
