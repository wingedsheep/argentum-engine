package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WatcherOfHoursScenarioTest : ScenarioTestBase() {

    init {
        test("suspending puts the Watcher in exile with six time counters") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Watcher of Hours")
                .withLandsOnBattlefield(1, "Island", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val watcher = game.findCardsInHand(1, "Watcher of Hours").single()
            game.execute(com.wingedsheep.engine.core.SuspendCardFromHand(game.player1Id, watcher)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Watcher of Hours") shouldBe true
            game.state.getEntity(watcher)!!.get<CountersComponent>()!!.getCount(CounterType.TIME) shouldBe 6
        }
    }
}
