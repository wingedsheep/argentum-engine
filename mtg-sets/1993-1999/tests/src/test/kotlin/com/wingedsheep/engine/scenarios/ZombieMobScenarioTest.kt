package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ZombieMobScenarioTest : ScenarioTestBase() {
    init {
        test("counts creatures before exiling them and leaves other cards alone") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInHand(1, "Zombie Mob")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Island")
                .build()
            game.castSpell(1, "Zombie Mob").error shouldBe null
            game.resolveStack()
            val mob = game.findPermanent("Zombie Mob")!!
            game.state.projectedState.getPower(mob) shouldBe 4
            game.state.projectedState.getToughness(mob) shouldBe 2
            game.isInExile(1, "Hill Giant") shouldBe true
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Island") shouldBe true
        }
    }
}
