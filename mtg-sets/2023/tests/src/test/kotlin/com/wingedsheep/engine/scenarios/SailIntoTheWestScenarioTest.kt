package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SailIntoTheWestScenarioTest : ScenarioTestBase() {

    init {
        test("both return votes send the spell to exile after the graveyard choices") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Sail into the West")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Forest", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Sail into the West").error shouldBe null
            game.resolveStack()
            repeat(2) {
                val vote = game.getPendingDecision() as ChooseOptionDecision
                game.submitDecision(OptionChosenResponse(vote.id, 0)).error shouldBe null
            }
            game.resolveStack()

            game.isInExile(1, "Sail into the West") shouldBe true
            game.isInGraveyard(1, "Sail into the West") shouldBe false
        }
    }
}
