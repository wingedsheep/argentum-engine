package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SphinxOfTheRevelationScenarioTest : ScenarioTestBase() {

    init {
        test("lifegain turns into energy one for one") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sphinx of the Revelation")
                .withCardInHand(1, "Life Goes On")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Life Goes On").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player1Id)!!.get<CountersComponent>()!!.getCount(CounterType.ENERGY) shouldBe 4
        }
    }
}
