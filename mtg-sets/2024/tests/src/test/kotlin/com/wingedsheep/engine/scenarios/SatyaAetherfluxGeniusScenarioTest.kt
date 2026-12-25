package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SatyaAetherfluxGeniusScenarioTest : ScenarioTestBase() {

    init {
        test("attack without another creature still gives energy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Satya, Aetherflux Genius")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Satya, Aetherflux Genius" to 2)).error shouldBe null

            if (game.getPendingDecision() is ChooseTargetsDecision) game.skipTargets().error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.ENERGY) shouldBe 2
        }
    }
}
