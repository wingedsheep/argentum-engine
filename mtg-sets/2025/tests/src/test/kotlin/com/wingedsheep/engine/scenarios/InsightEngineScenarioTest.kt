package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eoc.cards.InsightEngine
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InsightEngineScenarioTest : ScenarioTestBase() {
    init {
        test("the draw counts the charge counter just added") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Insight Engine")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Island")
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val engine = game.findPermanent("Insight Engine")!!
            game.state = game.state.updateEntity(engine) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 1)))
            }
            game.execute(ActivateAbility(game.player1Id, engine, InsightEngine.activatedAbilities.single().id)).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
        }
    }
}
