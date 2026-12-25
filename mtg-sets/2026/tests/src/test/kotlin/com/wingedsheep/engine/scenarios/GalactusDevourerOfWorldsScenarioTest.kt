package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GalactusDevourerOfWorldsScenarioTest : ScenarioTestBase() {

    init {
        test("must attack without its Herald") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Galactus, Devourer of Worlds")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(emptyMap()).error != null) shouldBe true
            game.declareAttackers(mapOf("Galactus, Devourer of Worlds" to 2)).error shouldBe null
        }

        test("its Herald removes the requirement") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Galactus, Devourer of Worlds")
                .withCardOnBattlefield(1, "Silver Surfer, Galactus's Herald")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(emptyMap()).error shouldBe null
        }
    }
}
