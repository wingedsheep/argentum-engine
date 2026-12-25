package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class OlorinsSearingLightScenarioTest : ScenarioTestBase() {

    init {
        test("spell mastery uses the caster graveyard and the exiled creatures power") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Olórin's Searing Light")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInGraveyard(1, "Shock")
                .withCardInGraveyard(1, "Lightning Bolt")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Olórin's Searing Light").error shouldBe null
            game.resolveStack()

            if (game.hasPendingDecision()) game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Walking Corpse") shouldBe true
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
