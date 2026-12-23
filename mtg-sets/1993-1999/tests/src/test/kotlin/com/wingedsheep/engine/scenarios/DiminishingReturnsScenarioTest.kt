package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class DiminishingReturnsScenarioTest : ScenarioTestBase() {
    init {
        test("shuffles both hands and graveyards before exiling ten and asking each player how many to draw") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Diminishing Returns")
                .withCardInHand(1, "Plains")
                .withCardInGraveyard(1, "Mountain")
                .withCardInHand(2, "Forest")
                .withCardInGraveyard(2, "Swamp")
                .withLandsOnBattlefield(1, "Island", 4)
                .apply { repeat(12) { withCardInLibrary(1, "Island") } }
                .build()
            game.castSpell(1, "Diminishing Returns").error shouldBe null
            game.resolveStack()
            game.librarySize(1) shouldBe 4
            game.librarySize(2) shouldBe 2
            (game.state.pendingDecision as ChooseNumberDecision).playerId shouldBe game.player1Id
            game.chooseNumber(0).error shouldBe null
            game.resolveStack()
            (game.state.pendingDecision as ChooseNumberDecision).playerId shouldBe game.player2Id
            game.chooseNumber(2).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 0
            game.handSize(2) shouldBe 2
            game.isInGraveyard(1, "Diminishing Returns") shouldBe true
        }
    }
}
