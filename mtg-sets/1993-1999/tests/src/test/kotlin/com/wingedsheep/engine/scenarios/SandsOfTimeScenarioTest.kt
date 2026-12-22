package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SandsOfTimeScenarioTest : ScenarioTestBase() {
    init {
        test("the untap step is skipped, then tapped and untapped permanents swap at once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Sands of Time")
                .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(1, "Air Elemental", tapped = true)
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(1, "Plains")
                .build()
            fun tapped(name: String) = game.state.getEntity(game.findPermanent(name)!!)!!.has<TappedComponent>()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            tapped("Hill Giant") shouldBe true
            game.resolveStack()
            tapped("Hill Giant") shouldBe false
            tapped("Grizzly Bears") shouldBe true
            tapped("Sands of Time") shouldBe true
            tapped("Air Elemental") shouldBe true
        }
    }
}
