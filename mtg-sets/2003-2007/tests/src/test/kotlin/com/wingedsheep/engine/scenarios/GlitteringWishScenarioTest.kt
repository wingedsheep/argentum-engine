package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Glittering Wish {G}{W} — Sorcery:
 * "You may reveal a multicolored card you own from outside the game and put it into your hand.
 *  Exile Glittering Wish."
 *
 * Pins the multicolored filter over the sideboard (the colours of a card outside the game come from
 * its definition — there is no projection there): only the gold card is offered, and the wish exiles
 * itself on resolution.
 */
class GlitteringWishScenarioTest : ScenarioTestBase() {

    init {
        test("offers only multicolored sideboard cards, fetches the chosen one, and exiles itself") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Glittering Wish")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInSideboard(1, "Lightning Helix") // R/W — eligible
                .withCardInSideboard(1, "Grizzly Bears")   // mono-green — not eligible
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = game.castSpell(1, "Glittering Wish")
            withClue("Glittering Wish should be castable: ${cast.error}") { cast.error shouldBe null }

            game.resolveStack()

            val decision = game.getPendingDecision() as? SelectCardsDecision
            decision.shouldNotBeNull()
            val offered = decision.cardInfo!!

            withClue("Only the multicolored card should be offered") {
                offered.values.any { it.name == "Lightning Helix" } shouldBe true
                offered.values.any { it.name == "Grizzly Bears" } shouldBe false
            }

            val helixId = offered.entries.first { it.value.name == "Lightning Helix" }.key
            game.selectCards(listOf(helixId))

            withClue("Lightning Helix moves from the sideboard to hand") {
                game.isInHand(1, "Lightning Helix") shouldBe true
                game.isInSideboard(1, "Lightning Helix") shouldBe false
            }
            withClue("Grizzly Bears stays in the sideboard") {
                game.isInSideboard(1, "Grizzly Bears") shouldBe true
            }
            withClue("Glittering Wish is exiled, not put into the graveyard") {
                game.isInExile(1, "Glittering Wish") shouldBe true
                game.isInGraveyard(1, "Glittering Wish") shouldBe false
            }
        }
    }
}
