package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe

class SealOfTheGuildpactScenarioTest : ScenarioTestBase() {
    init {
        test("both chosen colors reduce generic mana on the same spell") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Seal of the Guildpact")
                .withCardInHand(1, "Anya, Merciless Angel")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            game.castSpell(1, "Seal of the Guildpact").error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision() as ChooseColorDecision
            game.submitDecision(ColorChosenResponse(decision.id, Color.RED, listOf(Color.RED, Color.WHITE))).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Anya, Merciless Angel").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Anya, Merciless Angel") shouldBe true
        }
    }
}
