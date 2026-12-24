package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ManaChainsScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted creature’s controller pays cumulative upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Mana Chains", "Grizzly Bears")
                .withLandsOnBattlefield(2, "Island", 1)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val host = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(host)!!.get<CountersComponent>()!!.getCount(CounterType.AGE) shouldBe 1
        }
    }
}
