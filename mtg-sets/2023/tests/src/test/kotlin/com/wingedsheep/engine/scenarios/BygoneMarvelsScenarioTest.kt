package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BygoneMarvelsScenarioTest : ScenarioTestBase() {

    init {
        test("below descend eight the spell returns the card once and exiles itself") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Bygone Marvels")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingGraveyardCard(1, "Bygone Marvels", 1, "Grizzly Bears").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInExile(1, "Bygone Marvels") shouldBe true
        }
    }
}
