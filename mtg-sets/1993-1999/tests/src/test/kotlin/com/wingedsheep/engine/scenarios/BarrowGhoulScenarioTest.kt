package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BarrowGhoulScenarioTest : ScenarioTestBase() {
    init {
        test("the payment skips noncreature cards but never skips a creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Barrow Ghoul")
                .withCardInGraveyard(2, "Hill Giant")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Island")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Island") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Barrow Ghoul") shouldBe true
        }

        test("without a creature card the sacrifice is mandatory") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Barrow Ghoul")
                .withCardInGraveyard(2, "Island")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(2, "Barrow Ghoul") shouldBe true
        }
    }
}
