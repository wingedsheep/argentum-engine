package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PolarKrakenScenarioTest : ScenarioTestBase() {
    init {
        test("the first upkeep sacrifices one land while keeping the Kraken") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Polar Kraken", tapped = true)
                .withLandsOnBattlefield(2, "Island", 2)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(true).error shouldBe null
            game.selectCards(listOf(game.findAllPermanents("Island").first())).error shouldBe null
            game.isInGraveyard(2, "Island") shouldBe true
            game.findAllPermanents("Island").size shouldBe 1
            game.isOnBattlefield("Polar Kraken") shouldBe true
        }
    }
}
