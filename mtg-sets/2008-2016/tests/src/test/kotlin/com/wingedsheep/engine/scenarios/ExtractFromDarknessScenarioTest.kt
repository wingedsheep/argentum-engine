package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ExtractFromDarknessScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Extract from Darkness")
        .withLandsOnBattlefield(1, "Island", 3)
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("the resolution choice includes both existing cards and creatures just milled by opponents") {
            val game = board()
                .withCardInGraveyard(1, "Walking Corpse")
                .withCardInLibrary(2, "Grizzly Bears")
                .build()
            val corpse = game.findCardsInGraveyard(1, "Walking Corpse").single()
            val bears = game.findCardsInLibrary(2, "Grizzly Bears").single()
            game.castSpell(1, "Extract from Darkness").error shouldBe null
            game.resolveStack()

            val choice = game.getPendingDecision() as SelectCardsDecision
            choice.options.toSet() shouldBe setOf(corpse, bears)
            choice.minSelections shouldBe 1
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(bears) shouldBe game.player1Id
            game.state.getLibrary(game.player1Id).size shouldBe 0
            game.state.getLibrary(game.player2Id).size shouldBe 0
        }

        test("with no creature in any graveyard, milling completes without a choice") {
            val game = board().build()
            game.castSpell(1, "Extract from Darkness").error shouldBe null
            game.resolveStack()
            game.getPendingDecision() shouldBe null
            game.findCardsInGraveyard(1, "Swamp").size shouldBe 1
            game.findCardsInGraveyard(2, "Forest").size shouldBe 1
        }
    }
}
