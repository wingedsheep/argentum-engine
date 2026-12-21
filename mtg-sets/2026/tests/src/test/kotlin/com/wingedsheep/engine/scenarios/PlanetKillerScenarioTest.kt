package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PlanetKillerScenarioTest : ScenarioTestBase() {
    init {
        test("must attack and gets one counter per land controlled by the damaged player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Planet Killer")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(2, "Plains", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val killer = game.findPermanent("Planet Killer")!!
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(emptyMap()).error != null) shouldBe true
            game.declareAttackers(mapOf("Planet Killer" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 11
            game.state.projectedState.getPower(killer) shouldBe 12
            game.state.projectedState.getToughness(killer) shouldBe 12
        }
    }
}
