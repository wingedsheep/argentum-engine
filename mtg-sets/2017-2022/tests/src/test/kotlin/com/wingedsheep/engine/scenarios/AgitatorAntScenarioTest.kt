package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.combat.GoadedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

class AgitatorAntScenarioTest : ScenarioTestBase() {
    init {
        test("each player puts their own counters, and only creatures that got some are goaded") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Agitator Ant")
                .withCardOnBattlefield(1, "Vorinclex, Monstrous Raider")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.selectCards(listOf(game.findPermanent("Agitator Ant")!!)).error shouldBe null
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            fun counters(id: EntityId) = game.state.getEntity(id)!!.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
            // Vorinclex doubles its controller's counters and halves the opponent's.
            counters(game.findPermanent("Agitator Ant")!!) shouldBe 4
            counters(bears) shouldBe 1
            fun goaded(id: EntityId) = game.state.getEntity(id)!!.has<GoadedComponent>()
            goaded(bears) shouldBe true
            goaded(game.findPermanent("Hill Giant")!!) shouldBe false
        }
    }
}
