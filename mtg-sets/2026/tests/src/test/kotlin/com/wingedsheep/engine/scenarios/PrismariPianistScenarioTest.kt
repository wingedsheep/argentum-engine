package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PrismariPianistScenarioTest : ScenarioTestBase() {
    init {
        test("Choosing X for a spell can cross the five mana threshold") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Prismari Pianist")
                .withCardInHand(1, "Exsanguinate")
                .withCardInHand(1, "Exsanguinate")
                .withLandsOnBattlefield(1, "Swamp", 9)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Exsanguinate", 2).error shouldBe null
            game.resolveStack()
            game.findPermanents("Elemental Token").size shouldBe 1
            game.castXSpell(1, "Exsanguinate", 3).error shouldBe null
            game.resolveStack()
            game.findPermanents("Elemental Token").size shouldBe 4
        }
    }
}
