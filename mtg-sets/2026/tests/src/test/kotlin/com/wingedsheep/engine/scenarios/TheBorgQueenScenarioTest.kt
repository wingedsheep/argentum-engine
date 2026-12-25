package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheBorgQueenScenarioTest : ScenarioTestBase() {
    init {
        test("the Queen assimilates the first creature and puts earlier cards beneath the untouched library") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Borg Queen")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Grizzly Bears")
                .withCardInLibrary(2, "Mountain")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            val island = game.findCardsInLibrary(2, "Island").single()
            val mountain = game.findCardsInLibrary(2, "Mountain").single()
            game.declareAttackers(mapOf("The Borg Queen" to 2)).error shouldBe null
            if (game.hasPendingDecision()) game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()

            game.state.getLibrary(game.player2Id) shouldBe listOf(mountain, island)
            game.state.getExile(game.player2Id).size shouldBe 0
            val assimilated = game.findPermanent("Grizzly Bears")!!
            val board = game.state.projectedState
            board.getController(assimilated) shouldBe game.player1Id
            ("ARTIFACT" in board.getTypes(assimilated)) shouldBe true
            ("Borg" in board.getSubtypes(assimilated)) shouldBe true
            ("Bear" in board.getSubtypes(assimilated)) shouldBe false
            board.getPower(assimilated) shouldBe 5
        }

        test("a library without creatures is returned in full") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Borg Queen")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Mountain")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            val library = game.state.getLibrary(game.player2Id).toSet()
            game.declareAttackers(mapOf("The Borg Queen" to 2)).error shouldBe null
            if (game.hasPendingDecision()) game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.state.getLibrary(game.player2Id).toSet() shouldBe library
            game.state.getExile(game.player2Id).size shouldBe 0
        }
    }
}
