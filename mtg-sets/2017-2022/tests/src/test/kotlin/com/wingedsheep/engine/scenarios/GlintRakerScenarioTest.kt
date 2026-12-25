package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GlintRakerScenarioTest : ScenarioTestBase() {
    init {
        test("power tracks your largest artifact and ignores opposing ones") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Glint Raker")
                .withCardOnBattlefield(1, "Mind Stone")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(2, "Gilded Lotus")
                .withCardInHand(1, "Shatter")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val drake = game.findPermanent("Glint Raker")!!
            game.state.projectedState.getPower(drake) shouldBe 3
            game.castSpell(1, "Shatter", game.findPermanent("Mind Stone")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(drake) shouldBe 2
        }
    }
}
