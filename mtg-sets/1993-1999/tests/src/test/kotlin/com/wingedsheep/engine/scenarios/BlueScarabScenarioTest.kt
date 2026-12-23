package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BlueScarabScenarioTest : ScenarioTestBase() {
    init {
        test("an opposing blue creature enables the bonus and cannot block") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Blue Scarab", "Grizzly Bears")
                .withCardOnBattlefield(2, "Prodigal Sorcerer")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bear) shouldBe 4
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            (game.declareBlockers(mapOf("Prodigal Sorcerer" to listOf("Grizzly Bears"))).error != null) shouldBe true
        }
    }
}
