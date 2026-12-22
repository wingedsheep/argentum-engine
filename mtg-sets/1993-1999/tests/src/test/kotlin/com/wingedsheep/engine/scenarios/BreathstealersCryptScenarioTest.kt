package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BreathstealersCryptScenarioTest : ScenarioTestBase() {
    init {
        for (pay in listOf(true, false)) {
            test("the drawing player ${if (pay) "pays life to keep" else "discards"} only the new creature") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Breathstealer's Crypt")
                    .withCardInHand(2, "Hill Giant")
                    .withCardInLibrary(2, "Grizzly Bears")
                    .build()
                game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
                game.getPendingDecision()?.playerId shouldBe game.player2Id
                game.answerYesNo(pay).error shouldBe null
                game.resolveStack()
                game.isInHand(2, "Hill Giant") shouldBe true
                game.isInHand(2, "Grizzly Bears") shouldBe pay
                game.isInGraveyard(2, "Grizzly Bears") shouldBe !pay
                game.getLifeTotal(2) shouldBe if (pay) 17 else 20
                game.getLifeTotal(1) shouldBe 20
            }
        }
    }
}
