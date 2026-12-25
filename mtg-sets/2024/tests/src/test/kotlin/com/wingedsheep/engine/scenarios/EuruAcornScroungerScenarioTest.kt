package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EuruAcornScroungerScenarioTest : ScenarioTestBase() {

    init {
        test("declining forage keeps the graveyard intact") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Euru, Acorn Scrounger")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInGraveyard(1, "Shock")
                .withCardInGraveyard(1, "Swamp")
                .withCardInGraveyard(1, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Euru, Acorn Scrounger").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Shock") shouldBe true
            game.isOnBattlefield("Chitterspitter") shouldBe false
        }
    }
}
