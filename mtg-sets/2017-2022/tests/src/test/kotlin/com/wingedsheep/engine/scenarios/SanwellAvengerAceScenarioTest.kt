package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SanwellAvengerAceScenarioTest : ScenarioTestBase() {
    init {
        test("tapping exiles the top six and returns the uncast cards to the library") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sanwell, Avenger Ace")
                .withCardInLibrary(1, "Ornithopter")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Sanwell, Avenger Ace" to 2)).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Ornithopter") shouldBe true
            game.skipSelection().error shouldBe null
            game.resolveStack()
            game.librarySize(1) shouldBe 7
            game.state.getLibrary(game.player1Id).first() shouldBe game.findCardsInLibrary(1, "Hill Giant").single()
        }
    }
}
