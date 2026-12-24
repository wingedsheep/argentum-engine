package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DisaTheRestlessScenarioTest : ScenarioTestBase() {

    init {
        test("a milled Lhurgoyf enters and a preexisting one stays in the graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Disa the Restless")
                .withCardInGraveyard(1, "Barrowgoyf")
                .withCardInLibrary(1, "Tarmogoyf")
                .withCardInHand(1, "Tome Scour")
                .withLandsOnBattlefield(1, "Island", 1)
                .apply { repeat(2) { withCardInLibrary(1, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Tome Scour", 1).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Tarmogoyf") shouldBe true
            game.isInGraveyard(1, "Barrowgoyf") shouldBe true
        }
    }
}
