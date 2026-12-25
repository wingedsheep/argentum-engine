package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TsaganRaiderWarlordScenarioTest : ScenarioTestBase() {

    init {
        test("the double striker counts itself once for its attack trigger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tsagan, Raider Warlord")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Tsagan, Raider Warlord" to 2)).error shouldBe null

            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Tsagan, Raider Warlord")!!) shouldBe 2
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 3
        }
    }
}
