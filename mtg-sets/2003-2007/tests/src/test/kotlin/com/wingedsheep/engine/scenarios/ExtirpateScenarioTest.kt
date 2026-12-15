package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.LibrarySearchedEvent
import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.Extirpate
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Extirpate — every graveyard match is exiled (the graveyard is public), while matches in the
 * owner's hand and library are an optional "any number" pick (ruling). The target can't be a basic
 * land card, and split second keeps anyone from responding.
 */
class ExtirpateScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + Extirpate)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castAt(card: EntityId, owner: EntityId) = run {
        giveMana(player1, Color.BLACK, 1)
        val spell = putCardInHand(player1, "Extirpate")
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

    test("graveyard matches are all exiled; hand and library matches only as chosen") {
        val d = driver()
        val target = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val secondInGraveyard = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val inHand = d.putCardInHand(d.player2, "Centaur Courser")
        val inLibrary = d.putCardOnTopOfLibrary(d.player2, "Centaur Courser")
        val otherGraveyard = d.putCardInGraveyard(d.player2, "Savannah Lions")
        val mine = d.putCardInGraveyard(d.player1, "Centaur Courser")
        val before = d.events.size

        val decision = d.resolveAt(target, d.player2)
        decision.options shouldContainExactlyInAnyOrder listOf(inHand, inLibrary)
        d.submitCardSelection(d.player1, listOf(inHand)).error shouldBe null

        d.getExile(d.player2) shouldContainExactlyInAnyOrder listOf(target, secondInGraveyard, inHand)
        d.getGraveyard(d.player2) shouldContain otherGraveyard
        d.getExile(d.player2) shouldNotContain inLibrary
        d.getGraveyard(d.player1) shouldContain mine
        d.shufflesSince(before) shouldBe listOf(d.player2)
        d.searchersSince(before) shouldBe emptyList()
    }

    test("choosing nothing still exiles the graveyard matches, and that player shuffles") {
        val d = driver()
        val target = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val inHand = d.putCardInHand(d.player2, "Centaur Courser")
        val before = d.events.size

        d.resolveAt(target, d.player2)
        d.submitCardSelection(d.player1, emptyList()).error shouldBe null

        d.getExile(d.player2) shouldBe listOf(target)
        d.getHand(d.player2) shouldContain inHand
        d.shufflesSince(before) shouldBe listOf(d.player2)
    }

    test("targeting a card you own searches your own zones") {
        val d = driver()
        val target = d.putCardInGraveyard(d.player1, "Centaur Courser")
        val theirs = d.putCardInHand(d.player2, "Centaur Courser")
        val before = d.events.size

        d.resolveAt(target, d.player1).options.shouldBeEmpty()
        d.submitCardSelection(d.player1, emptyList()).error shouldBe null

        d.getExile(d.player1) shouldBe listOf(target)
        d.getHand(d.player2) shouldContain theirs
        d.shufflesSince(before) shouldBe listOf(d.player1)
        d.searchersSince(before) shouldBe listOf(d.player1)
    }

    test("a basic land card can't be targeted") {
        val d = driver()
        val swamp = d.putCardInGraveyard(d.player2, "Swamp")

        d.castAt(swamp, d.player2).error shouldNotBe null
    }

    test("split second: the opponent can't respond with a spell") {
        val d = driver()
        val target = d.putCardInGraveyard(d.player2, "Centaur Courser")
        val bolt = d.putCardInHand(d.player2, "Lightning Bolt")
        d.giveMana(d.player2, Color.RED, 1)

        d.castAt(target, d.player2).outcome shouldBe Outcome.Done
        d.passPriority(d.player1)
        d.legalActions(d.player2).filter { it.action is CastSpell }.shouldBeEmpty()
        d.castSpell(d.player2, bolt, listOf(d.player1)).error shouldNotBe null
    }
})
