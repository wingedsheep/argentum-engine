package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.PsychoticEpisode
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Psychotic Episode (TSP #126): "Target player reveals their hand and the top card of their
 * library. You choose a card revealed this way. That player puts the chosen card on the bottom of
 * their library."
 *
 * One pick spans both zones, and the rest of the library must stay unseen and unmoved.
 */
class PsychoticEpisodeScenarioTest : FunSpec({

    /** Main phase, with the opponent's opening hand discarded so each test sets its own. */
    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(PsychoticEpisode))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val opponent = driver.getOpponent(me)
        driver.getHand(opponent).forEach { driver.moveToGraveyard(it) }
        return Triple(driver, me, opponent)
    }

    fun GameTestDriver.castEpisode(me: EntityId, target: EntityId) {
        val episode = putCardInHand(me, "Psychotic Episode")
        giveMana(me, Color.BLACK, 3)
        castSpell(me, episode, listOf(target)).error shouldBe null
        bothPass().error shouldBe null
    }

    test("the hand and the top card are offered together, and a chosen hand card leaves the top card in place") {
        val (driver, me, opponent) = setup()
        val bolt = driver.putCardInHand(opponent, "Lightning Bolt")
        val courser = driver.putCardInHand(opponent, "Centaur Courser")
        val top = driver.putCardOnTopOfLibrary(opponent, "Lightning Bolt")
        val libraryBefore = driver.state.getLibrary(opponent)

        driver.castEpisode(me, opponent)

        val decision = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe me
        decision.options.toSet() shouldBe setOf(bolt, courser, top)
        withClue("the choice is mandatory") {
            decision.minSelections shouldBe 1
            decision.maxSelections shouldBe 1
        }
        withClue("the client groups by zone, which tells the two Lightning Bolts apart") {
            decision.cardInfo!![bolt]!!.zone shouldBe Zone.HAND
            decision.cardInfo!![top]!!.zone shouldBe Zone.LIBRARY
        }
        fun revealedToMe(card: EntityId) =
            driver.state.getEntity(card)?.get<RevealedToComponent>()?.isRevealedTo(me) == true
        withClue("only the top card of the library is revealed") {
            libraryBefore.filter(::revealedToMe) shouldBe listOf(top)
        }

        driver.submitCardSelection(me, listOf(bolt)).error shouldBe null

        driver.pendingDecision shouldBe null
        driver.getHand(opponent) shouldBe listOf(courser)
        driver.state.getLibrary(opponent) shouldBe libraryBefore + bolt
    }

    test("choosing the top card moves it to the bottom and leaves the hand alone") {
        val (driver, me, opponent) = setup()
        val courser = driver.putCardInHand(opponent, "Centaur Courser")
        val top = driver.putCardOnTopOfLibrary(opponent, "Lightning Bolt")
        val libraryBefore = driver.state.getLibrary(opponent)

        driver.castEpisode(me, opponent)
        driver.submitCardSelection(me, listOf(top)).error shouldBe null

        driver.getHand(opponent) shouldBe listOf(courser)
        driver.state.getLibrary(opponent) shouldBe libraryBefore.drop(1) + top
    }

    test("with an empty hand the top card is the only choice") {
        val (driver, me, opponent) = setup()
        val libraryBefore = driver.state.getLibrary(opponent)

        driver.castEpisode(me, opponent)
        if (driver.pendingDecision != null) {
            driver.submitCardSelection(me, listOf(libraryBefore.first())).error shouldBe null
        }

        driver.state.getLibrary(opponent) shouldBe libraryBefore.drop(1) + libraryBefore.first()
    }

    test("with an empty library a hand card is still chosen, and with nothing revealed nothing happens") {
        val (driver, me, opponent) = setup()
        driver.state.getLibrary(opponent).forEach { driver.moveToGraveyard(it) }

        driver.castEpisode(me, opponent)
        driver.pendingDecision shouldBe null
        driver.state.getLibrary(opponent) shouldBe emptyList()

        val courser = driver.putCardInHand(opponent, "Centaur Courser")
        val bolt = driver.putCardInHand(opponent, "Lightning Bolt")
        driver.castEpisode(me, opponent)
        driver.submitCardSelection(me, listOf(courser)).error shouldBe null

        driver.getHand(opponent) shouldBe listOf(bolt)
        driver.state.getLibrary(opponent) shouldBe listOf(courser)
    }
})
