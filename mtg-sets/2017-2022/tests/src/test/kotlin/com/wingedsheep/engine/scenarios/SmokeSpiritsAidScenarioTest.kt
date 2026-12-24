package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SmokeSpiritsAidScenarioTest : ScenarioTestBase() {

    init {
        test("an enchanted opposing creature damages its controller and the Aura's controller gets Treasure") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Smoke Spirits' Aid")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castXSpell(1, "Smoke Spirits' Aid", 1, bears).error shouldBe null
            game.resolveStack()
            val aura = game.findPermanent("Smoke Blessing")!!
            game.state.getEntity(aura)?.get<AttachedToComponent>()?.targetId shouldBe bears

            game.castSpell(1, "Shock", bears).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Smoke Blessing") shouldBe false
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 20
            game.state.projectedState.getController(game.findPermanent("Treasure")!!) shouldBe game.player1Id
        }
    }
}
