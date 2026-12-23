package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class DjinnIlluminatusScenarioTest : ScenarioTestBase() {
    init {
        test("replicate copies a draw spell once per payment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Djinn Illuminatus")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .build()
            game.execute(CastSpell(
                playerId = game.player1Id,
                cardId = game.findCardsInHand(1, "Divination").single(),
                declaredCostSlot = ChoiceSlot.REPLICATED,
                declaredCostTimes = 1
            )).error shouldBe null
            game.resolveStack()
            game.findCardsInHand(1, "Forest").size shouldBe 4
        }
    }
}
