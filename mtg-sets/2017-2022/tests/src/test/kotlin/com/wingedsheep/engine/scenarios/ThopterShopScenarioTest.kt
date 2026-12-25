package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ThopterShopScenarioTest : ScenarioTestBase() {
    init {
        test("two artifact creatures dying together draw just one card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Thopter Shop")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Yotian Soldier")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Swamp")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Wrath of God").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
            game.librarySize(1) shouldBe 1
        }
    }
}
