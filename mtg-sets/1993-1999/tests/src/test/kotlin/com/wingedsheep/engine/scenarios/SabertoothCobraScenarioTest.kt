package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SabertoothCobraScenarioTest : ScenarioTestBase() {
    init {
        test("the damaged player gets the second poison counter on their next upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sabertooth Cobra", summoningSickness = false)
                .withCardInLibrary(2, "Mountain")
                .build()
            fun poison() = game.state.getEntity(game.player2Id)!!.get<CountersComponent>()?.getCount(CounterType.POISON)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Sabertooth Cobra" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()
            poison() shouldBe 1
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            poison() shouldBe 2
        }
    }
}
