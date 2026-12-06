package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Halimar Depths (WWK #137) — Land.
 *
 *   This land enters tapped.
 *   When this land enters, look at the top three cards of your library, then put them back in any order.
 *   {T}: Add {U}.
 *
 * Proves: the land enters tapped, its trigger offers exactly the top three cards, and they go
 * back on top in the order you choose.
 */
class HalimarDepthsScenarioTest : ScenarioTestBase() {

    init {
        test("enters tapped and puts the top three back in the chosen order") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Halimar Depths")
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Centaur Courser")
                .withCardInLibrary(1, "Lightning Bolt")
                .withCardInLibrary(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val librarySize = game.librarySize(1)
            val topThree = game.state.getLibrary(game.player1Id).take(3)
            val rest = game.state.getLibrary(game.player1Id).drop(3)

            val depths = game.findCardsInHand(1, "Halimar Depths").first()
            game.execute(PlayLand(game.player1Id, depths)).error shouldBe null
            game.resolveStack()

            withClue("the land enters tapped") {
                game.state.getEntity(depths)?.get<TappedComponent>() shouldBe TappedComponent
            }

            val decision = game.getPendingDecision().shouldBeInstanceOf<ReorderLibraryDecision>()
            decision.cards shouldContainExactlyInAnyOrder topThree
            val chosen = topThree.reversed()
            game.submitDecision(OrderedResponse(decision.id, chosen)).error shouldBe null
            game.resolveStack()

            game.librarySize(1) shouldBe librarySize
            game.state.getLibrary(game.player1Id).take(3) shouldBe chosen
            withClue("cards below the top three are untouched") {
                game.state.getLibrary(game.player1Id).drop(3) shouldBe rest
            }
        }
    }
}
