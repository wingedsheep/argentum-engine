package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShowstoppingSurpriseScenarioTest : ScenarioTestBase() {

    init {
        test("the source damages each other creature and survives") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Showstopping Surprise")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Showstopping Surprise", game.findPermanent("Hill Giant")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
