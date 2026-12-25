package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OlagAndMiauNewFriendsScenarioTest : ScenarioTestBase() {

    init {
        test("the end step counts only tapped Cats and Zombies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Olag and Miau, New Friends")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Savannah Lions", tapped = true)
                .withCardOnBattlefield(1, "Walking Corpse", tapped = true)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
