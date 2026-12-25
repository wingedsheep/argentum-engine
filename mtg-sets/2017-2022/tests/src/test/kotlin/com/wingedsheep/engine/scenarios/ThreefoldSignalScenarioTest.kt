package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class ThreefoldSignalScenarioTest : ScenarioTestBase() {

    init {
        test("a three-color creature spell can be replicated for three generic mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Threefold Signal")
                .withCardInHand(1, "Woolly Thoctar")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Island", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.findCardsInHand(1, "Woolly Thoctar").single()
            game.execute(CastSpell(
                game.player1Id, card,
                declaredCostSlot = ChoiceSlot.REPLICATED, declaredCostTimes = 1
            )).error shouldBe null
            game.resolveStack()
            game.findPermanents("Woolly Thoctar").size shouldBe 2
        }
    }
}
