package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class TreacherousLinkScenarioTest : ScenarioTestBase() {
    init {
        test("damage to the enchanted creature is dealt to its controller, not the Aura's") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Treacherous Link", "Hill Giant")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Lightning Bolt", giant).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 17
            game.isOnBattlefield("Hill Giant") shouldBe true
            (game.state.getEntity(giant)!!.get<DamageComponent>()?.amount ?: 0) shouldBe 0
        }
    }
}
