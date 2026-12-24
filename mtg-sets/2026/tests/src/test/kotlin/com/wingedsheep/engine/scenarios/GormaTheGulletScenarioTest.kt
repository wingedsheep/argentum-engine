package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GormaTheGulletScenarioTest : ScenarioTestBase() {
    init {
        test("A death grows Gorma and gives the next nontoken creature one extra counter") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Gorma, the Gullet")
                .withCardOnBattlefield(1, "Llanowar Elves", isToken = true)
                .withCardInHand(1, "Shock")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Shock", game.findPermanent("Llanowar Elves")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Gorma, the Gullet")!!) shouldBe 2
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 3
        }
    }
}
