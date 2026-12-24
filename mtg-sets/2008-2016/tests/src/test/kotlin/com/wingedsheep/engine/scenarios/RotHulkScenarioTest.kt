package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RotHulkScenarioTest : ScenarioTestBase() {

    init {
        test("returns a chosen Zombie in a duel") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Rot Hulk")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardInGraveyard(1, "Walking Corpse")
                .withCardInGraveyard(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Rot Hulk").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val zombie = game.findCardsInGraveyard(1, "Walking Corpse").single()
            game.selectTargets(listOf(zombie)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Walking Corpse") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
