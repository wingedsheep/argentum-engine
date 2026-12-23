package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class TasteOfParadiseScenarioTest : ScenarioTestBase() {
    init {
        test("each optional payment adds three life") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Taste of Paradise")
                .withLandsOnBattlefield(1, "Forest", 8)
                .build()
            game.execute(CastSpell(
                game.player1Id, game.state.getHand(game.player1Id).single(),
                declaredCostSlot = ChoiceSlot.ADDITIONAL_COST_PAID, declaredCostTimes = 2
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 29
        }
    }
}
