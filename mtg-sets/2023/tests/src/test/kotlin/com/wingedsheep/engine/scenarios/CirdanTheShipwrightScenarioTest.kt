package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CirdanTheShipwrightScenarioTest : ScenarioTestBase() {

    init {
        test("each tied player draws exactly once and neither puts a permanent into play") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Círdan the Shipwright")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Forest", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(10) { withCardInLibrary(2, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Círdan the Shipwright").error shouldBe null
            game.resolveStack()

            repeat(2) {
                val vote = game.getPendingDecision() as ChooseOptionDecision
                vote.options.toSet() shouldBe setOf("Player1", "Player2")
                game.submitDecision(OptionChosenResponse(vote.id, it)).error shouldBe null
            }
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.handSize(1) shouldBe 1
            game.handSize(2) shouldBe 1
        }
    }
}
