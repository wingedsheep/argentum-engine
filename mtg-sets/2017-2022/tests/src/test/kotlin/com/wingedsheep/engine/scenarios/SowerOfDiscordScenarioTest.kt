package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SowerOfDiscordScenarioTest : ScenarioTestBase() {
    init {
        test("damage makes the other chosen player lose life without dealing further damage") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Sower of Discord")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Sower of Discord").error shouldBe null
            game.resolveStack()
            val pair = game.state.pendingDecision
            if (pair is ChooseOptionDecision) {
                game.submitDecision(OptionChosenResponse(pair.id, 0)).error shouldBe null
                game.resolveStack()
            }
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 17
        }
    }
}
