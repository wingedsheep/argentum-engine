package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BessSoulNourisherScenarioTest : ScenarioTestBase() {

    init {
        test("another creature with base stats one one places a counter on Bess") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bess, Soul Nourisher")
                .withCardInHand(1, "Llanowar Elves")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Bess, Soul Nourisher")!!)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 1
        }
    }
}
