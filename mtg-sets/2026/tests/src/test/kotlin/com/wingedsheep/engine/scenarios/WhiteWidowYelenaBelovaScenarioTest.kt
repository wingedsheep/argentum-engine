package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WhiteWidowYelenaBelovaScenarioTest : ScenarioTestBase() {

    init {
        test("the deathtouch attacker gets the counter even when White Widow stays home") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "White Widow, Yelena Belova")
                .withCardOnBattlefield(1, "Typhoid Rats")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Typhoid Rats" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(game.findPermanent("Typhoid Rats")!!) shouldBe 2
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
            projected.getPower(game.findPermanent("White Widow, Yelena Belova")!!) shouldBe 1
        }
    }
}
