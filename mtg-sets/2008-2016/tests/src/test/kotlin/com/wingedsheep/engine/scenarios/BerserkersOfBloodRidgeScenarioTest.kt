package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Berserkers of Blood Ridge (M10) — 4/4 that attacks each combat if able. */
class BerserkersOfBloodRidgeScenarioTest : ScenarioTestBase() {
    init {
        test("must be declared as an attacker when able") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Berserkers of Blood Ridge")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(emptyMap()).error shouldNotBe null
            game.declareAttackers(mapOf("Berserkers of Blood Ridge" to 2)).error shouldBe null
        }
    }
}
