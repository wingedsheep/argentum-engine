package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TitaniaNaturesForceScenarioTest : ScenarioTestBase() {
    init {
        test("only Forests become legal graveyard land plays and trigger an Elemental") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Titania, Nature's Force")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val forest = game.findCardsInGraveyard(1, "Forest").single()
            val island = game.findCardsInGraveyard(1, "Island").single()
            val lands = game.getLegalActions(1).mapNotNull { (it.action as? PlayLand)?.cardId }
            (forest in lands) shouldBe true
            (island in lands) shouldBe false
            game.execute(PlayLand(game.player1Id, forest)).error shouldBe null
            game.resolveStack()
            val elemental = game.findPermanent("Elemental Token")!!
            game.state.projectedState.getPower(elemental) shouldBe 5
            game.state.projectedState.getToughness(elemental) shouldBe 3
        }
    }
}
