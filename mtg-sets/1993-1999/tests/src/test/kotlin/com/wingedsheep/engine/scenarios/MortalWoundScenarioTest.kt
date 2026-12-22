package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MortalWoundScenarioTest : ScenarioTestBase() {
    init {
        test("removing the Aura in response does not save the damaged creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Mortal Wound", "Hill Giant")
                .withCardInHand(1, "Shock")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            game.castSpell(1, "Shock", game.findPermanent("Hill Giant")!!).error shouldBe null
            repeat(2) { game.passPriority().error shouldBe null }
            game.state.stack.size shouldBe 1
            game.isOnBattlefield("Hill Giant") shouldBe true

            game.castSpell(1, "Disenchant", game.findPermanent("Mortal Wound")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Mortal Wound") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
