package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class JelevaNephaliasScourgeScenarioTest : ScenarioTestBase() {
    init {
        test("the entry ability exiles as many cards per library as mana spent") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Jeleva, Nephalia's Scourge")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Plains")
                .build()
            game.castSpell(1, "Jeleva, Nephalia's Scourge").error shouldBe null
            game.resolveStack()
            game.state.getLibrary(game.player1Id).size shouldBe 1
            game.state.getLibrary(game.player2Id).size shouldBe 1
        }
    }
}
