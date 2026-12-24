package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AngelicSellSwordScenarioTest : ScenarioTestBase() {
    init {
        test("Only nontoken creatures create Mercenaries and the tokens do not repeat the trigger") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Angelic Sell-Sword")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Angelic Sell-Sword").error shouldBe null
            game.resolveStack()

            game.findPermanents("Mercenary Token").size shouldBe 1
            game.state.stack.size shouldBe 0
        }
    }
}
