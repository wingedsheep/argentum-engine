package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class RavenousRotbellyScenarioTest : ScenarioTestBase() {
    init {
        test("the sacrifices create a separate reflexive trigger for the same count") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ravenous Rotbelly")
                .withCardOnBattlefield(1, "Walking Corpse")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .build()
            game.castSpell(1, "Ravenous Rotbelly").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Ravenous Rotbelly")!!, game.findPermanent("Walking Corpse")!!)).error shouldBe null
            game.state.stack.size shouldBe 1
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.resolveStack()
            val decision = game.getPendingDecision() as SelectCardsDecision
            decision.playerId shouldBe game.player2Id
            decision.minSelections shouldBe 2
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Hill Giant")!!)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }
    }
}
