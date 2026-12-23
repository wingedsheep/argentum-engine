package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.core.OptionChosenResponse
import io.kotest.matchers.shouldBe

class EssenceFilterScenarioTest : ScenarioTestBase() {
    init {
        test("nonwhite mode spares a white enchantment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Crusade")
                .withCardOnBattlefield(2, "Bad Moon")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(1, "Essence Filter")
                .build()

            game.castSpell(1, "Essence Filter").error shouldBe null
            game.resolveStack()
            game.submitDecision(OptionChosenResponse(game.getPendingDecision()!!.id, 1)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Crusade") shouldBe true
            game.isInGraveyard(2, "Bad Moon") shouldBe true
        }
    }
}
