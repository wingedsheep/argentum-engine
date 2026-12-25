package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheMadcapJesterScenarioTest : ScenarioTestBase() {

    init {
        test("the attack exiles the opposing top card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Madcap Jester")
                .withCardInLibrary(2, "Swamp")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("The Madcap Jester" to 2)).error shouldBe null

            game.resolveStack()
            game.isInExile(2, "Swamp") shouldBe true
        }
    }
}
