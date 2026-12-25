package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InnocuousResearcherScenarioTest : ScenarioTestBase() {

    init {
        test("parley investigates for just the nonland and draws for each player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Innocuous Researcher")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Innocuous Researcher" to 2)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.findPermanents("Clue").size shouldBe 1

            game.isInHand(1, "Forest") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe true
        }
    }
}
