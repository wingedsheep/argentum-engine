package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Desecrator Hag (EVE #119) — "When this creature enters, return to your hand the creature card in
 * your graveyard with the greatest power. If two or more cards are tied for greatest power, you
 * choose one of them."
 *
 * The greatest power is read off cards in the graveyard, where no projection exists, so these
 * tests pin the off-battlefield power path: printed power, a tie offered as a choice, a `*` power
 * defined in the graveyard (ruling), and a graveyard with no creature cards.
 */
class DesecratorHagScenarioTest : ScenarioTestBase() {

    private fun base() = scenario()
        .withPlayers("P1", "P2")
        .withCardInHand(1, "Desecrator Hag")
        .withLandsOnBattlefield(1, "Swamp", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("returns the creature card with the greatest power, ignoring noncreature cards") {
            val game = base()
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInGraveyard(2, "Craw Wurm")
                .build()

            game.castSpell(1, "Desecrator Hag").error shouldBe null
            game.resolveStack()

            withClue("Hill Giant (3) beats Grizzly Bears (2); the opponent's Craw Wurm isn't in your graveyard") {
                game.isInHand(1, "Hill Giant") shouldBe true
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.isInGraveyard(1, "Lightning Bolt") shouldBe true
                game.isInGraveyard(2, "Craw Wurm") shouldBe true
            }
        }

        test("a tie for greatest power lets you choose which card returns") {
            val game = base()
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Hill Giant")
                .build()

            game.castSpell(1, "Desecrator Hag").error shouldBe null
            game.resolveStack()

            val giants = game.findCardsInGraveyard(1, "Hill Giant")
            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player1Id
            withClue("only the tied Hill Giants are offered, not the weaker Grizzly Bears") {
                decision.options shouldContainExactlyInAnyOrder giants
            }
            game.selectCards(listOf(giants[1])).error shouldBe null
            game.resolveStack()

            game.findCardsInHand(1, "Hill Giant") shouldBe listOf(giants[1])
            game.findCardsInGraveyard(1, "Hill Giant") shouldBe listOf(giants[0])
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("a star power is defined in the graveyard") {
            // Lhurgoyf's power counts creature cards in all graveyards: itself, Hill Giant and the
            // opponent's two Grizzly Bears make it 4, above Hill Giant's 3.
            val game = base()
                .withCardInGraveyard(1, "Lhurgoyf")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Grizzly Bears")
                .build()

            game.castSpell(1, "Desecrator Hag").error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Lhurgoyf") shouldBe true
            game.isInGraveyard(1, "Hill Giant") shouldBe true
        }

        test("no creature card in your graveyard returns nothing") {
            val game = base()
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInGraveyard(2, "Hill Giant")
                .build()

            game.castSpell(1, "Desecrator Hag").error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe 0
            game.isInGraveyard(1, "Lightning Bolt") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Desecrator Hag") shouldBe true
        }
    }
}
