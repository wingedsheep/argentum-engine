package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GandalfOfTheSecretFireScenarioTest : ScenarioTestBase() {

    init {
        test("a hand cast during the opposing turn gains suspend after resolving") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gandalf of the Secret Fire")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bolt = game.findCardsInHand(1, "Lightning Bolt").single()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
            game.isInExile(1, "Lightning Bolt") shouldBe true
            val card = game.state.getEntity(bolt)!!
            card.has<SuspendedComponent>() shouldBe true
            card.get<CountersComponent>()!!.getCount(CounterType.TIME) shouldBe 3
        }
    }
}
