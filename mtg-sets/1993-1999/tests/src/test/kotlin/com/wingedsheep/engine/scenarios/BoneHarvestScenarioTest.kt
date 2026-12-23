package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BoneHarvestScenarioTest : ScenarioTestBase() {
    init {
        test("returns the chosen creature and draws it on the next turn's upkeep") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInHand(1, "Bone Harvest")
                .withCardInLibrary(1, "Island")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Grizzly Bears")
                .build()
            val picked = game.findCardsInGraveyard(1, "Hill Giant")
            game.castSpellTargetingGraveyardCard(1, "Bone Harvest", picked).error shouldBe null
            game.resolveStack()
            game.keepLibraryOrder().error shouldBe null
            game.resolveStack()
            game.state.getLibrary(game.player1Id).first() shouldBe picked.single()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}
