package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AvengeScenarioTest : ScenarioTestBase() {

    init {
        test("only creatures destroyed count toward the life gain") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(1, "Galactus, Devourer of Worlds")
                .withCardInHand(1, "Avenge")
                .withLandsOnBattlefield(1, "Plains", 8)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Avenge").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isOnBattlefield("Galactus, Devourer of Worlds") shouldBe true
            game.getLifeTotal(1) shouldBe 22
        }
    }
}
