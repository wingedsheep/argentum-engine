package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FinalJudgmentScenarioTest : ScenarioTestBase() {
    init {
        test("Final Judgment exiles every creature and leaves noncreature artifacts") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Final Judgment")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Ornithopter")
                .withCardOnBattlefield(1, "Sol Ring")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Final Judgment").error shouldBe null
            game.resolveStack()

            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Ornithopter") shouldBe true
            game.isOnBattlefield("Sol Ring") shouldBe true
        }
    }
}
