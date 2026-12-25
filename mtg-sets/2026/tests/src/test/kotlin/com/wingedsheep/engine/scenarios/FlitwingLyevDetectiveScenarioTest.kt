package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FlitwingLyevDetectiveScenarioTest : ScenarioTestBase() {

    init {
        test("the token replacement preserves quantity") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Flitwing, Lyev Detective")
                .withCardInHand(1, "Raise the Alarm")
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Raise the Alarm").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, 0)).error shouldBe null
            game.resolveStack()
            game.findPermanents("Clue").size shouldBe 2
            game.findPermanents("Soldier Token").size shouldBe 0
        }
    }
}
