package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ZursWeirdingScenarioTest : ScenarioTestBase() {
    init {
        for (pay in listOf(true, false)) {
            test("the nondrawing player gets one choice after the reveal, paying life = $pay") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(2, "Zur's Weirding")
                    .withCardInLibrary(1, "Forest")
                    .withTurnNumber(3)
                    .inPhase(Phase.BEGINNING, Step.UPKEEP)
                    .build()
                game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
                (game.getPendingDecision() as YesNoDecision).playerId shouldBe game.player2Id
                game.answerYesNo(pay).error shouldBe null
                game.hasPendingDecision() shouldBe false
                game.getLifeTotal(2) shouldBe if (pay) 18 else 20
                game.isInHand(1, "Forest") shouldBe !pay
                game.isInGraveyard(1, "Forest") shouldBe pay
            }
        }
    }
}
