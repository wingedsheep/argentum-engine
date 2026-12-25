package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheIndomitableScenarioTest : ScenarioTestBase() {

    init {
        test("counts a tapped Pirate and two tapped Vehicles together") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "The Indomitable")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardOnBattlefield(1, "Skeleton Crew", tapped = true)
                .withCardOnBattlefield(1, "Smuggler's Copter", tapped = true)
                .withCardOnBattlefield(1, "Skysovereign, Consul Flagship", tapped = true)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellFromGraveyard(1, "The Indomitable").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("The Indomitable") shouldBe true
        }
    }
}
