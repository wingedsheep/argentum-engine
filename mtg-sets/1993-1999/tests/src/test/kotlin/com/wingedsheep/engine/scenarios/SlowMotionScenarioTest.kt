package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SlowMotionScenarioTest : ScenarioTestBase() {
    init {
        fun upkeep() = scenario().withPlayers()
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardAttachedTo(2, "Slow Motion", "Grizzly Bears")
            .withLandsOnBattlefield(1, "Forest", 2)
            .inPhase(Phase.BEGINNING, Step.UNTAP)
            .build().apply {
                passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                resolveStack()
                getPendingDecision()?.playerId shouldBe player1Id
            }

        test("the creature's controller declines, sacrifices it, and the Aura returns to its owner's hand") {
            val game = upkeep()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Slow Motion") shouldBe true
        }

        test("the creature's controller pays and keeps it") {
            val game = upkeep()
            game.answerYesNo(true).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Slow Motion") shouldBe true
        }
    }
}
