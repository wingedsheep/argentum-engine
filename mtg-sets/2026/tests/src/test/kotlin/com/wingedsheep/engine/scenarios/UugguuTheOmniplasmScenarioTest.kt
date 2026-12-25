package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UugguuTheOmniplasmScenarioTest : ScenarioTestBase() {

    init {
        test("a dead Ooze becomes two copies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Uugguu, the Omniplasm")
                .withCardOnBattlefield(1, "Corrosive Ooze")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Shock", game.findPermanent("Corrosive Ooze")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Corrosive Ooze") shouldBe true
            game.findPermanents("Corrosive Ooze").size shouldBe 2
        }
    }
}
