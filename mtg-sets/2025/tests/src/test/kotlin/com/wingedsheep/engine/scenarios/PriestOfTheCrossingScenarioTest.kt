package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PriestOfTheCrossingScenarioTest : ScenarioTestBase() {

    init {
        test("only friendly deaths count for the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Priest of the Crossing")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(1, "Pyroclasm")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Pyroclasm").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            for (name in listOf("Priest of the Crossing", "Hill Giant")) {
                val survivor = game.findPermanent(name)!!
                game.state.getEntity(survivor)!!.get<CountersComponent>()!!.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 1
            }
        }
    }
}
