package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MobVerdictScenarioTest : ScenarioTestBase() {

    init {
        test("neither player can vote for themselves and both votes count") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Mob Verdict")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Mob Verdict").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            repeat(2) {
                val ballot = game.getPendingDecision() as ChooseOptionDecision
                ballot.options.size shouldBe 1
                game.submitDecision(OptionChosenResponse(ballot.id, 0)).error shouldBe null
            }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 18
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.handSize(1) shouldBe 1
        }
    }
}
