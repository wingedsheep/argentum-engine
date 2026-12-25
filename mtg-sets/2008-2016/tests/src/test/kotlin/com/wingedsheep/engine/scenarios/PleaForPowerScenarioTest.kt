package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PleaForPowerScenarioTest : ScenarioTestBase() {

    init {
        test("a public tie awards knowledge and earlier votes are visible") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Plea for Power")
                .withLandsOnBattlefield(1, "Island", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Plea for Power").error shouldBe null
            game.resolveStack()

            val first = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(first.id, 0)).error shouldBe null
            val next = game.getPendingDecision() as ChooseOptionDecision
            next.prompt.contains("time 1") shouldBe true
            game.submitDecision(OptionChosenResponse(next.id, 1)).error shouldBe null
            game.handSize(1) shouldBe 3
        }
    }
}
