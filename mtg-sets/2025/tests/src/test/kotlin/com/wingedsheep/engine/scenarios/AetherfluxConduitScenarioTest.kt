package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AetherfluxConduitScenarioTest : ScenarioTestBase() {

    init {
        test("mana spent to cast a spell gives energy before that spell resolves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aetherflux Conduit")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            (game.state.getEntity(game.player1Id)!!.get<CountersComponent>()?.getCount(CounterType.ENERGY) ?: 0) shouldBe 2
        }
    }
}
