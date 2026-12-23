package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class RealityTwistScenarioTest : ScenarioTestBase() {
    init {
        test("a Mountain pays for a white creature while Islands still give blue mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Reality Twist")
                .withCardOnBattlefield(1, "Mountain")
                .withCardOnBattlefield(1, "Island")
                .withCardInHand(1, "Savannah Lions")
                .withCardInHand(1, "Merfolk of the Pearl Trident")
                .build()
            game.castSpell(1, "Savannah Lions").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Merfolk of the Pearl Trident").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Savannah Lions") shouldBe true
            game.isOnBattlefield("Merfolk of the Pearl Trident") shouldBe true
        }
    }
}
