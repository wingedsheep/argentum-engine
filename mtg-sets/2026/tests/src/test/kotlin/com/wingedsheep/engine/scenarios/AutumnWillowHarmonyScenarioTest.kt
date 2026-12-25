package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AutumnWillowHarmonyScenarioTest : ScenarioTestBase() {

    init {
        test("the Dryad has both land and creature characteristics") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Autumn Willow, Harmony")
                .withLandsOnBattlefield(1, "Forest", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Autumn Willow, Harmony").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val dryad = game.findPermanents("Forest Dryad").single()
            val projected = game.state.projectedState
            projected.hasSubtype(dryad, "Forest") shouldBe true
            projected.hasSubtype(dryad, "Dryad") shouldBe true
            projected.hasType(dryad, "LAND") shouldBe true
            projected.getPower(dryad) shouldBe 1
        }
    }
}
