package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SharedTraumaScenarioTest : ScenarioTestBase() {
    init {
        test("the same X mills each library into its own graveyard") {

            val game = scenario().withPlayers()
                .withCardInHand(1, "Shared Trauma")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Plains")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Shared Trauma").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.chooseNumber(1).error shouldBe null
            game.answerYesNo(false).error shouldBe null
            game.isInGraveyard(1, "Forest") shouldBe true
            game.isInGraveyard(2, "Plains") shouldBe true
        }
    }
}
