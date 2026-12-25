package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TresserhornsLordReturnedScenarioTest : ScenarioTestBase() {

    init {
        test("declining the bargain sacrifices the Lord and triggers his draw") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tresserhorn's Lord, Returned")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Tresserhorn's Lord, Returned").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()
            }

            if (game.getPendingDecision() is YesNoDecision) {
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(1, "Tresserhorn's Lord, Returned") shouldBe true
            game.handSize(1) shouldBe 1
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
