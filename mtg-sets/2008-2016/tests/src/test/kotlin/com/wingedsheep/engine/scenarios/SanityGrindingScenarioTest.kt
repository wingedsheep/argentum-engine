package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sanity Grinding (EVE #29) — {U}{U}{U} Sorcery.
 *
 *   Chroma — Reveal the top ten cards of your library. For each blue mana symbol in the mana costs
 *   of the revealed cards, target opponent mills a card. Then put the cards you revealed this way
 *   on the bottom of your library in any order.
 */
class SanityGrindingScenarioTest : ScenarioTestBase() {

    private fun ScenarioTestBase.TestGame.castAndResolve() {
        val cast = castSpellTargetingPlayer(1, "Sanity Grinding", 2)
        withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
        resolveStack()
        while (getPendingDecision() is ReorderLibraryDecision) keepLibraryOrder()
    }

    init {
        test("mills one card per blue pip among the top ten, and puts them on the bottom") {
            val builder = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Sanity Grinding")
                .withLandsOnBattlefield(1, "Island", 3)
            // Player 1's library, top first: 10 revealed cards, then an unrevealed Counterspell.
            builder.withCardInLibrary(1, "Counterspell")   // {U}{U}: 2
            builder.withCardInLibrary(1, "Unsummon")       // {U}: 1
            repeat(8) { builder.withCardInLibrary(1, "Lightning Bolt") } // {R}: 0
            builder.withCardInLibrary(1, "Counterspell")   // 11th — not revealed
            repeat(6) { builder.withCardInLibrary(2, "Forest") }
            val game = builder
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val eleventh = game.state.getLibrary(game.player1Id)[10]

            game.castAndResolve()

            withClue("three blue pips among the top ten → opponent mills 3") {
                game.graveyardSize(2) shouldBe 3
                game.librarySize(2) shouldBe 3
            }
            val library = game.state.getLibrary(game.player1Id)
            library.size shouldBe 11
            withClue("the unrevealed card is now on top; the ten revealed cards are beneath it") {
                library.first() shouldBe eleventh
            }
        }

        test("with fewer than ten cards it reveals them all") {
            val builder = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Sanity Grinding")
                .withLandsOnBattlefield(1, "Island", 3)
            builder.withCardInLibrary(1, "Counterspell")
            builder.withCardInLibrary(1, "Creakwood Liege") // no blue pips
            repeat(5) { builder.withCardInLibrary(2, "Forest") }
            val game = builder
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val before = game.state.getLibrary(game.player1Id)

            game.castSpellTargetingPlayer(1, "Sanity Grinding", 2).error shouldBe null
            game.resolveStack()

            val reorder = game.getPendingDecision().shouldBeInstanceOf<ReorderLibraryDecision>()
            reorder.cards shouldContainExactlyInAnyOrder before
            val chosen = before.reversed()
            game.submitDecision(OrderedResponse(reorder.id, chosen)).error shouldBe null

            game.graveyardSize(2) shouldBe 2
            withClue("the whole library was revealed, so it ends in the order you chose") {
                game.state.getLibrary(game.player1Id) shouldBe chosen
            }
        }
    }
}
