package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NumaJoragaChieftainScenarioTest : ScenarioTestBase() {
    init {
        test("five available mana covers a maximum X of two for the double X payment") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Numa, Joraga Chieftain")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            (game.getPendingDecision() as ChooseNumberDecision).maxValue shouldBe 2
        }
    }
}
