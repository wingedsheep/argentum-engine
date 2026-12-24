package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class EzurisPredationScenarioTest : ScenarioTestBase() {
    init {
        test("each creature fights a different Beast") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Ezuri's Predation")
                .withLandsOnBattlefield(1, "Forest", 8)
                .build()
            game.castSpell(1, "Ezuri's Predation").error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision() as SelectCardsDecision
            decision.options.size shouldBe 2
            game.selectCards(listOf(decision.options.first())).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.state.getBattlefield(game.player1Id).count { game.state.projectedState.hasSubtype(it, "Beast") } shouldBe 2
        }
    }
}
