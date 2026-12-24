package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JanglingAutomatonScenarioTest : ScenarioTestBase() {
    init {
        test("all tapped creatures of the defender untap when the Automaton attacks") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jangling Automaton")
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Jangling Automaton" to 2)).error shouldBe null
            game.resolveStack()
            for (name in listOf("Grizzly Bears", "Hill Giant")) {
                game.state.getEntity(game.findPermanent(name)!!)!!.has<TappedComponent>() shouldBe false
            }
            game.state.getEntity(game.findPermanent("Jangling Automaton")!!)!!.has<TappedComponent>() shouldBe true
        }
    }
}
