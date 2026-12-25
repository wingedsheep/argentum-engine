package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CoercivePortalScenarioTest : ScenarioTestBase() {

    init {
        test("a tied vote draws a card and spares nonland permanents") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Coercive Portal")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(5) { withCardInLibrary(2, "Swamp") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            repeat(2) {
                val vote = game.getPendingDecision() as ChooseOptionDecision
                game.submitDecision(OptionChosenResponse(vote.id, it)).error shouldBe null
            }
            game.resolveStack()
            game.isOnBattlefield("Coercive Portal") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 1
        }
    }
}
