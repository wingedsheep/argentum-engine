package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GahijiHonoredOneScenarioTest : ScenarioTestBase() {
    init {
        test("another attacker gets the bonus when it attacks an opponent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gahiji, Honored One")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 4
        }
    }
}
