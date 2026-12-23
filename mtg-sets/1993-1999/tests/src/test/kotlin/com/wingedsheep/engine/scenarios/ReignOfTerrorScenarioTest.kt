package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class ReignOfTerrorScenarioTest : ScenarioTestBase() {
    init {
        test("the color is chosen as it resolves, and each creature that died costs 2 life") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Reign of Terror")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions")
                .build()
            game.castSpell(1, "Reign of Terror").error shouldBe null
            game.state.pendingDecision shouldBe null
            game.state.stack.size shouldBe 1
            game.resolveStack()
            val choice = game.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            choice.playerId shouldBe game.player1Id
            game.submitDecision(OptionChosenResponse(choice.id, 0)).error shouldBe null
            game.findPermanents("Grizzly Bears") shouldBe emptyList()
            game.isOnBattlefield("Savannah Lions") shouldBe true
            game.getLifeTotal(1) shouldBe 16
        }
    }
}
