package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GameOfChaosScenarioTest : ScenarioTestBase() {
    init {
        test("the winner chooses whether to double the stakes on the next flip") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Game of Chaos")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withRngSeed(42)
                .build()
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Game of Chaos").single(),
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            val first = game.getLifeTotal(1)
            kotlin.math.abs(first - 20) shouldBe 1
            game.getLifeTotal(2) shouldBe 40 - first
            game.getPendingDecision()!!.playerId shouldBe if (first > 20) game.player1Id else game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val second = game.getLifeTotal(1)
            kotlin.math.abs(second - first) shouldBe 2
            game.getLifeTotal(2) shouldBe 40 - second
            game.getPendingDecision()!!.playerId shouldBe if (second > first) game.player1Id else game.player2Id
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.getLifeTotal(1) shouldBe second
        }
    }
}
