package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class GaladhrimBrigadeScenarioTest : ScenarioTestBase() {

    init {
        test("two squad payments give three Elves each boosted by the other two") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Galadhrim Brigade")
                .withLandsOnBattlefield(1, "Forest", 7)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findCardsInHand(1, "Galadhrim Brigade").single()
            game.execute(CastSpell(game.player1Id, source, declaredCostSlot = ChoiceSlot.SQUAD, declaredCostTimes = 2)).error shouldBe null
            game.resolveStack()
            val brigade = game.findPermanents("Galadhrim Brigade")
            brigade.size shouldBe 3
            brigade.map { game.state.projectedState.getPower(it) } shouldBe listOf(4, 4, 4)
        }
    }
}
