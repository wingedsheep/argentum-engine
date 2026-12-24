package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ElementalSpectacleScenarioTest : ScenarioTestBase() {

    init {
        test("counts colors before token creation and creatures after it") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Elemental Spectacle")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Air Elemental")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Elemental Spectacle").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.findPermanents("Elemental Token").size shouldBe 2
            game.getLifeTotal(1) shouldBe 24
        }
    }
}
