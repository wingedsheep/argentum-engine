package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pentarch Ward (TSP #33) — {2}{W} Enchantment — Aura.
 *
 *   Enchant creature
 *   As this Aura enters, choose a color.
 *   When this Aura enters, draw a card.
 *   Enchanted creature has protection from the chosen color. This effect doesn't remove this Aura.
 */
class PentarchWardScenarioTest : ScenarioTestBase() {

    /** Casts a Pentarch Ward from player 1's hand on [host], naming [color], and resolves its draw. */
    private fun TestGame.castWard(host: EntityId, color: Color) {
        val cast = castSpell(1, "Pentarch Ward", host)
        withClue("cast: ${cast.error}") { cast.error shouldBe null }
        resolveStack()
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseColorDecision>()
        submitDecision(ColorChosenResponse(decision.id, color)).error shouldBe null
        resolveStack()
    }

    init {
        test("naming white draws a card and removes other white Auras, but not Pentarch Ward") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Holy Strength", "Grizzly Bears")   // white
                .withCardAttachedTo(1, "Unholy Strength", "Grizzly Bears") // black
                .withCardInHand(1, "Pentarch Ward")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castWard(bears, Color.WHITE)

            game.state.projectedState.hasKeyword(bears, "PROTECTION_FROM_WHITE") shouldBe true
            withClue("Pentarch Ward's own protection doesn't remove it") {
                game.isOnBattlefield("Pentarch Ward") shouldBe true
            }
            withClue("the other white Aura falls off") {
                game.isInGraveyard(1, "Holy Strength") shouldBe true
            }
            withClue("the black Aura is untouched") {
                game.isOnBattlefield("Unholy Strength") shouldBe true
            }
            withClue("the enters trigger drew exactly one card") {
                game.handSize(1) shouldBe 1
                game.librarySize(1) shouldBe 1
            }
        }

        test("the creature is protected from the chosen color only") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(1, "Pentarch Ward")
                .withCardInLibrary(1, "Forest")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInHand(2, "Dark Banishing")
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Swamp", 3)
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castWard(bears, Color.BLACK)
            game.passPriority()

            withClue("a black spell can't target the creature") {
                game.castSpell(2, "Dark Banishing", bears).error shouldNotBe null
            }
            withClue("a red spell can") {
                game.castSpell(2, "Lightning Bolt", bears).error shouldBe null
            }
            withClue("the same black spell can target an unprotected creature") {
                game.castSpell(2, "Dark Banishing", game.findPermanent("Hill Giant")!!).error shouldBe null
            }
        }

        test("a second Pentarch Ward naming white removes the first one") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Pentarch Ward")
                .withCardInHand(1, "Pentarch Ward")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castWard(bears, Color.BLACK)
            val first = game.findPermanent("Pentarch Ward")!!

            game.castWard(bears, Color.WHITE)

            withClue("the second Ward's protection spares only the second Ward") {
                (first in game.state.getBattlefield()) shouldBe false
                game.isInGraveyard(1, "Pentarch Ward") shouldBe true
                game.isOnBattlefield("Pentarch Ward") shouldBe true
            }
            withClue("protection from black left with the first Ward") {
                game.state.projectedState.hasKeyword(bears, "PROTECTION_FROM_BLACK") shouldBe false
                game.state.projectedState.hasKeyword(bears, "PROTECTION_FROM_WHITE") shouldBe true
            }
        }
    }
}
