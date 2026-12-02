package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.LibrarySearchedEvent
import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.SurgicalExtraction
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Surgical Extraction — the searched zones and the shuffle belong to the target's owner, and any
 * number of the matches (the targeted card included) may be left where they are.
 */
class SurgicalExtractionScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + SurgicalExtraction)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castAt(card: EntityId, owner: EntityId) = run {
        giveMana(player1, Color.BLACK, 1)
        val spell = putCardInHand(player1, "Surgical Extraction")
        castSpellWithTargets(player1, spell, listOf(ChosenTarget.Card(card, owner, Zone.GRAVEYARD)))
    }

    fun GameTestDriver.resolveAt(card: EntityId, owner: EntityId): SelectCardsDecision {
        castAt(card, owner).outcome shouldBe Outcome.Done
        bothPass()
        val decision = pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe player1
        decision.minSelections shouldBe 0
        return decision
    }

    fun GameTestDriver.shufflesSince(eventCount: Int): List<EntityId> =
        events.drop(eventCount).filterIsInstance<LibraryShuffledEvent>().map { it.playerId }

    fun GameTestDriver.searchersSince(eventCount: Int): List<EntityId> =
        events.drop(eventCount).filterIsInstance<LibrarySearchedEvent>().map { it.playerId }

    test("exiles the matches from the owner's graveyard, hand, and library, and that player shuffles") {
        val d = driver()
        val target = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val inHand = d.putCardInHand(d.player2, "Centaur Courser")
        val inLibrary = d.putCardOnTopOfLibrary(d.player2, "Centaur Courser")
        val otherHand = d.putCardInHand(d.player2, "Savannah Lions")
        val mine = d.putCardInGraveyard(d.player1, "Centaur Courser")
        val before = d.events.size

        val decision = d.resolveAt(target, d.player2)
        decision.options shouldContainExactlyInAnyOrder listOf(target, inHand, inLibrary)
        d.submitCardSelection(d.player1, listOf(target, inHand, inLibrary)).error shouldBe null

        d.getExile(d.player2) shouldContainExactlyInAnyOrder listOf(target, inHand, inLibrary)
        d.getHand(d.player2) shouldContain otherHand
        d.getGraveyard(d.player1) shouldContain mine
        d.shufflesSince(before) shouldBe listOf(d.player2)
        d.searchersSince(before) shouldBe emptyList()
    }

    test("may exile only some of the matches, leaving the targeted card in the graveyard") {
        val d = driver()
        val target = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val inHand = d.putCardInHand(d.player2, "Centaur Courser")

        d.resolveAt(target, d.player2)
        d.submitCardSelection(d.player1, listOf(inHand)).error shouldBe null

        d.getExile(d.player2) shouldBe listOf(inHand)
        d.getGraveyard(d.player2) shouldContain target
    }

    test("choosing no cards exiles nothing but still shuffles") {
        val d = driver()
        val target = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val before = d.events.size

        d.resolveAt(target, d.player2)
        d.submitCardSelection(d.player1, emptyList()).error shouldBe null

        d.getExile(d.player2) shouldNotContain target
        d.getGraveyard(d.player2) shouldContain target
        d.shufflesSince(before) shouldBe listOf(d.player2)
    }

    test("targeting a card in its controller's graveyard searches that player's own zones") {
        val d = driver()
        val target = d.putCardInGraveyard(d.player1, "Centaur Courser")
        d.putCardInHand(d.player2, "Centaur Courser")
        val before = d.events.size

        d.resolveAt(target, d.player1).options shouldBe listOf(target)
        d.submitCardSelection(d.player1, listOf(target)).error shouldBe null

        d.getExile(d.player1) shouldContain target
        d.shufflesSince(before) shouldBe listOf(d.player1)
        d.searchersSince(before) shouldBe listOf(d.player1)
    }

    test("a basic land card can't be targeted") {
        val d = driver()
        val swamp = d.putCardInGraveyard(d.player2, "Swamp")

        d.castAt(swamp, d.player2).error shouldNotBe null
    }
})
