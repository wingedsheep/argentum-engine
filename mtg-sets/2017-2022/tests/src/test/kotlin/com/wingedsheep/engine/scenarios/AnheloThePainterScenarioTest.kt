package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AnheloThePainterScenarioTest : ScenarioTestBase() {

    init {
        test("casting the first spell without casualty still consumes the grant for the turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Anhelo, the Painter")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Shock")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            fun offersCasualty() = game.getLegalActions(1).any { it.actionType == "CastWithCasualty" }
            offersCasualty() shouldBe true
            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            offersCasualty() shouldBe false
        }
    }
}
