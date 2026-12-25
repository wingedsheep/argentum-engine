package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EldritchImmunityScenarioTest : ScenarioTestBase() {

    init {
        test("protection prevents damage from a red instant") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Eldritch Immunity")
                .withLandsOnBattlefield(1, "Wastes", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Eldritch Immunity", bears).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            (game.castSpell(1, "Lightning Bolt", bears).error != null) shouldBe true
            game.isInHand(1, "Lightning Bolt") shouldBe true
        }
    }
}
