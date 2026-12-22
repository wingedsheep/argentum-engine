package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KaerveksHexScenarioTest : ScenarioTestBase() {
    init {
        test("a nonblack green creature takes 2, a black-green creature takes only 1") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInHand(1, "Kaervek's Hex")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Cadaverous Knight")
                .withCardOnBattlefield(2, "Xira Arien")
                .build()
            game.castSpell(1, "Kaervek's Hex").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Cadaverous Knight") shouldBe true
            val xira = game.findPermanent("Xira Arien")!!
            game.state.getEntity(xira)!!.get<DamageComponent>()?.amount shouldBe 1
        }
    }
}
