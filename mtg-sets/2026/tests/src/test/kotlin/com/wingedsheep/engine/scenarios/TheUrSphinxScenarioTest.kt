package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheUrSphinxScenarioTest : ScenarioTestBase() {

    init {
        test("both players mill for each declared Sphinx") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Ur-Sphinx")
                .withCardOnBattlefield(1, "Sphinx of the Guildpact")
                .apply { repeat(4) { withCardInLibrary(1, "Island") } }
                .apply { repeat(4) { withCardInLibrary(2, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("The Ur-Sphinx" to 2, "Sphinx of the Guildpact" to 2)).error shouldBe null
            game.resolveStack()
            game.librarySize(1) shouldBe 2
            game.librarySize(2) shouldBe 2
        }

        test("the Sphinx controller may cast a spell from an opposing graveyard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Ur-Sphinx")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("The Ur-Sphinx" to 2)).error shouldBe null

            game.resolveStack()
            // The first player's only milled card is a land and cannot be cast.
            val own = game.state.pendingDecision as SelectCardsDecision
            own.playerId shouldBe game.player1Id
            own.options.isEmpty() shouldBe true
            game.selectCards(emptyList()).error shouldBe null
            game.resolveStack()
            val choice = game.state.pendingDecision as SelectCardsDecision
            choice.playerId shouldBe game.player1Id
            game.selectCards(listOf(choice.options.single())).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player1Id
        }
    }
}
