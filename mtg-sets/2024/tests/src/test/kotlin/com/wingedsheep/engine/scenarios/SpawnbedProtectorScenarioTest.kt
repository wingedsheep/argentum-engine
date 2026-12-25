package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SpawnbedProtectorScenarioTest : ScenarioTestBase() {

    init {
        test("the end step makes two Scions with no Eldrazi in the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Spawnbed Protector")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            if (game.getPendingDecision() is ChooseTargetsDecision) game.skipTargets().error shouldBe null
            game.resolveStack()
            game.findPermanents("Eldrazi Scion Token").size shouldBe 2
        }
    }
}
