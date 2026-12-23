package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BreathOfDreamsScenarioTest : ScenarioTestBase() {
    init {
        test("a green creature controlled by the opponent gains an upkeep independent of the enchantment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Breath of Dreams")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(false).error shouldBe null
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Savannah Lions") shouldBe true
            game.isOnBattlefield("Breath of Dreams") shouldBe true
        }
    }
}
