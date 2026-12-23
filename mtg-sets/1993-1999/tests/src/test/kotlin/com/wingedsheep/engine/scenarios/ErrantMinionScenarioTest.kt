package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ErrantMinionScenarioTest : ScenarioTestBase() {
    init {
        test("its enchanted creature's controller can prevent one point by paying one mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Errant Minion", "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 2)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            (game.getPendingDecision() as YesNoDecision).playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.chooseNumber(1).error shouldBe null
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
