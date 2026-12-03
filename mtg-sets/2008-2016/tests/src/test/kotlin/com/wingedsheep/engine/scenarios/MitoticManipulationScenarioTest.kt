package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mitotic Manipulation (MBS #27) — {1}{U}{U} Sorcery.
 *
 *   Look at the top seven cards of your library. You may put one of those cards onto the
 *   battlefield if it has the same name as a permanent. Put the rest on the bottom of your library
 *   in any order.
 *
 * "A permanent" is any permanent, whoever controls it: an opponent's Grizzly Bears makes your
 * Grizzly Bears eligible just as your own Island makes an Island eligible.
 */
class MitoticManipulationScenarioTest : ScenarioTestBase() {

    private fun ScenarioTestBase.TestGame.keepOrderIfAsked() {
        if (getPendingDecision() is ReorderLibraryDecision) keepLibraryOrder()
    }

    init {
        test("cards sharing a name with any player's permanent are selectable; the chosen one enters under you") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Mitotic Manipulation")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Savannah Lions")
                .withCardInLibrary(1, "Elite Vanguard")
                .withCardInLibrary(1, "Craw Wurm")
                .withCardInLibrary(1, "Shock")
                .withCardInLibrary(1, "Mountain") // eighth card — out of reach
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Mitotic Manipulation").error shouldBe null
            game.resolveStack()

            val bears = game.findCardsInLibrary(1, "Grizzly Bears").single()
            val island = game.findCardsInLibrary(1, "Island").single()
            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("the opponent's Grizzly Bears and your own Island make those two names eligible") {
                decision.options shouldContainExactlyInAnyOrder listOf(bears, island)
            }
            game.selectCards(listOf(bears)).error shouldBe null
            game.keepOrderIfAsked()
            game.resolveStack()

            val myBears = game.findPermanents("Grizzly Bears").filter { game.state.projectedState.getController(it) == game.player1Id }
            withClue("the chosen Grizzly Bears entered under the caster's control") { myBears.size shouldBe 1 }
            game.librarySize(1) shouldBe 7
            withClue("the six unchosen cards went under the untouched eighth card") {
                game.state.getLibrary(game.player1Id).first() shouldBe
                    game.findCardsInLibrary(1, "Mountain").single()
            }
        }

        test("nothing is selectable when no looked-at card shares a name with a permanent") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Mitotic Manipulation")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Savannah Lions")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Mitotic Manipulation").error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as? SelectCardsDecision)?.let { decision ->
                decision.options shouldBe emptyList()
                game.selectCards(emptyList()).error shouldBe null
            }
            game.keepOrderIfAsked()
            game.resolveStack()

            game.isOnBattlefield("Hill Giant") shouldBe false
            game.isOnBattlefield("Savannah Lions") shouldBe false
            game.librarySize(1) shouldBe 2
        }
    }
}
