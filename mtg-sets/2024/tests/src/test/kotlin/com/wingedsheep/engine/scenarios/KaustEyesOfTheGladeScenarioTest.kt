package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KaustEyesOfTheGladeScenarioTest : ScenarioTestBase() {

    init {
        test("a creature already face up before this turn earns no card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kaust, Eyes of the Glade")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 18
            game.handSize(1) shouldBe 0
        }
    }
}
