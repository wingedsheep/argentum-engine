package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sutured Ghoul (JUD #73, reprinted in M12) — {4}{B}{B}{B} Creature — Zombie, star/star, trample.
 *
 * "As this creature enters, exile any number of creature cards from your graveyard.
 *  Sutured Ghoul's power is equal to the total power of the exiled cards and its toughness is
 *  equal to their total toughness."
 *
 * Pins the summed linked-exile stats, the ruling that an exiled card's own characteristic-defining
 * ability keeps applying in exile, choosing nothing (a 0/0 that dies), and the ruling that the
 * Ghoul is 0/0 in every other zone — observed through a second Ghoul exiling the first.
 */
class SuturedGhoulScenarioTest : ScenarioTestBase() {

    /** Casts the first Sutured Ghoul in Alice's hand and exiles [exile] from her graveyard. */
    private fun TestGame.castGhoul(exile: List<String>) {
        castSpell(1, "Sutured Ghoul").error shouldBe null
        resolveStack()
        val selection = state.pendingDecision
        selection.shouldBeInstanceOf<SelectCardsDecision>()
        selectCards(exile.map { name -> findCardsInGraveyard(1, name).first() })
    }

    init {
        test("sums the power and toughness of the exiled creature cards and has trample") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Sutured Ghoul")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Craw Wurm")
                .withCardInGraveyard(1, "Murder")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Sutured Ghoul").error shouldBe null
            game.resolveStack()
            val selection = game.state.pendingDecision
            selection.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("only creature cards are offered") {
                selection.options.toSet() shouldBe setOf(
                    game.findCardsInGraveyard(1, "Grizzly Bears").single(),
                    game.findCardsInGraveyard(1, "Hill Giant").single(),
                    game.findCardsInGraveyard(1, "Craw Wurm").single(),
                )
            }
            game.selectCards(
                listOf(
                    game.findCardsInGraveyard(1, "Grizzly Bears").single(),
                    game.findCardsInGraveyard(1, "Hill Giant").single(),
                )
            )

            val ghoul = game.findPermanent("Sutured Ghoul").shouldNotBeNull()
            withClue("2/2 + 3/3") {
                game.state.projectedState.getPower(ghoul) shouldBe 5
                game.state.projectedState.getToughness(ghoul) shouldBe 5
            }
            game.state.projectedState.hasKeyword(ghoul, Keyword.TRAMPLE) shouldBe true
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(1, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Craw Wurm") shouldBe true
        }

        test("an exiled card's characteristic-defining ability keeps applying in exile") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Sutured Ghoul")
                .withCardInHand(1, "Forest")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(1, "Dungrove Elder")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castGhoul(listOf("Dungrove Elder", "Grizzly Bears"))

            val ghoul = game.findPermanent("Sutured Ghoul").shouldNotBeNull()
            withClue("Dungrove Elder counts Alice's two Forests (2/2) + Grizzly Bears (2/2)") {
                game.state.projectedState.getPower(ghoul) shouldBe 4
                game.state.projectedState.getToughness(ghoul) shouldBe 4
            }

            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Forest").single())).error shouldBe null
            withClue("a third Forest grows the exiled Elder, and with it the Ghoul") {
                game.state.projectedState.getPower(ghoul) shouldBe 5
                game.state.projectedState.getToughness(ghoul) shouldBe 5
            }
        }

        test("exiling nothing leaves a 0/0 that dies") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Sutured Ghoul")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castGhoul(emptyList())

            game.findPermanent("Sutured Ghoul") shouldBe null
            game.isInGraveyard(1, "Sutured Ghoul") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("a Sutured Ghoul in the graveyard is 0/0, so a second Ghoul exiling it gains nothing from it") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Sutured Ghoul")
                .withCardInHand(1, "Sutured Ghoul")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 17)
                .withCardInGraveyard(1, "Craw Wurm")
                .withCardInGraveyard(1, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castGhoul(listOf("Craw Wurm"))
            val first = game.findPermanent("Sutured Ghoul").shouldNotBeNull()
            game.state.projectedState.getPower(first) shouldBe 6

            game.castSpell(1, "Murder", first).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Sutured Ghoul") shouldBe true

            game.castGhoul(listOf("Sutured Ghoul", "Hill Giant"))
            val second = game.findPermanent("Sutured Ghoul").shouldNotBeNull()
            withClue("Hill Giant's 3/3 only — the first Ghoul's Craw Wurm no longer counts for it") {
                game.state.projectedState.getPower(second) shouldBe 3
                game.state.projectedState.getToughness(second) shouldBe 3
            }
            game.isInExile(1, "Craw Wurm") shouldBe true
        }
    }
}
