package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class LiegeOfTheHollowsScenarioTest : ScenarioTestBase() {
    init {
        test("payments are made in turn order before the first Squirrel enters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Liege of the Hollows")
                .withCardInHand(1, "Terror")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(2, "Forest", 2)
                .build()
            game.castSpell(1, "Terror", game.findPermanent("Liege of the Hollows")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.chooseNumber(1).error shouldBe null
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.findAllPermanents("Squirrel Token").size shouldBe 0
            game.answerYesNo(true).error shouldBe null
            game.chooseNumber(2).error shouldBe null
            game.resolveStack()
            val squirrels = game.findAllPermanents("Squirrel Token")
            squirrels.size shouldBe 3
            squirrels.count { game.state.projectedState.getController(it) == game.player1Id } shouldBe 1
        }
    }
}
