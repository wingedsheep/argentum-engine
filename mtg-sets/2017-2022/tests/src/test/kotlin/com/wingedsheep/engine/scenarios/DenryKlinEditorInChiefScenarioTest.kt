package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DenryKlinEditorInChiefScenarioTest : ScenarioTestBase() {

    init {
        test("a nontoken entering creature receives the full count of every kind on Denry") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Denry Klin, Editor in Chief")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val denry = game.findPermanent("Denry Klin, Editor in Chief")!!
            game.state = game.state.updateEntity(denry) {
                it.with(CountersComponent().withAdded(CounterType.FIRST_STRIKE, 1).withAdded(CounterType.PLUS_ONE_PLUS_ONE, 2))
            }
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(bear)?.get<CountersComponent>()?.getCount(CounterType.FIRST_STRIKE) shouldBe 1
            game.state.getEntity(bear)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            game.state.getEntity(denry)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
        }
    }
}
