package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BlightTitanScenarioTest : ScenarioTestBase() {

    init {
        test("incubation counts the creature milled during the same trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Blight Titan")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Swamp")
                .withCardInGraveyard(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Blight Titan" to 2)).error shouldBe null

            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            val token = game.findPermanent("Incubator")!!
            game.state.getEntity(token)!!.get<CountersComponent>()!!.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
        }
    }
}
