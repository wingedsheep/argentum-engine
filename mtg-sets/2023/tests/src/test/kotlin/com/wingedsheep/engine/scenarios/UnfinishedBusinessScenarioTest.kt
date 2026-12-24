package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UnfinishedBusinessScenarioTest : ScenarioTestBase() {

    init {
        test("returns the creature first and attaches both a legal Aura and Equipment") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Unfinished Business")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Holy Strength")
                .withCardInGraveyard(1, "Bone Saw")
                .withLandsOnBattlefield(1, "Plains", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cards = listOf("Grizzly Bears", "Holy Strength", "Bone Saw").map {
                game.findCardsInGraveyard(1, it).single()
            }
            game.castSpellTargetingGraveyardCard(1, "Unfinished Business", cards).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 4
        }
    }
}
