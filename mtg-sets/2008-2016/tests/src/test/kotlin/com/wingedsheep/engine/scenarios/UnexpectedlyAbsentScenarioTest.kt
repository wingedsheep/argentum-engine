package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class UnexpectedlyAbsentScenarioTest : ScenarioTestBase() {

    init {
        fun board(opponentLibrary: Int) = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Unexpectedly Absent")
            .withLandsOnBattlefield(1, "Plains", 6)
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardInLibrary(1, "Island")
            .apply { repeat(opponentLibrary) { withCardInLibrary(2, "Forest") } }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("X = 2 puts the permanent just beneath the top two cards") {
            val game = board(opponentLibrary = 5)
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castXSpell(1, "Unexpectedly Absent", 2, bears).error shouldBe null
            game.resolveStack()

            game.findPermanent("Grizzly Bears") shouldBe null
            val library = game.state.getLibrary(game.player2Id)
            withClue("two cards above it, three below") {
                library.size shouldBe 6
                library.indexOf(bears) shouldBe 2
            }
        }

        test("X = 0 puts the permanent on top") {
            val game = board(opponentLibrary = 3)
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castXSpell(1, "Unexpectedly Absent", 0, bears).error shouldBe null
            game.resolveStack()

            game.state.getLibrary(game.player2Id).first() shouldBe bears
        }

        test("X past the library's size puts the permanent on the bottom") {
            val game = board(opponentLibrary = 2)
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castXSpell(1, "Unexpectedly Absent", 4, bears).error shouldBe null
            game.resolveStack()

            val library = game.state.getLibrary(game.player2Id)
            library.size shouldBe 3
            library.last() shouldBe bears
        }
    }
}
