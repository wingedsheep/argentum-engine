package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.TruthOrTale
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TruthOrTaleScenarioTest : FunSpec({

    fun newDriver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(TruthOrTale)
    }

    fun duel() = newDriver().apply {
        initMirrorMatch(deck = Deck.of("Grizzly Bears" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.library(player: EntityId) = state.getZone(ZoneKey(player, Zone.LIBRARY))

    /** Casts the spell and passes until it asks its first question. */
    fun GameTestDriver.castTruthOrTale(caster: EntityId): EntityId {
        val spell = putCardInHand(caster, "Truth or Tale")
        giveMana(caster, Color.BLUE, 2)
        castSpell(caster, spell).outcome shouldBe Outcome.Done
        var guard = 0
        while (pendingDecision == null && state.stack.isNotEmpty() && guard++ < 10) {
            passPriority(state.priorityPlayerId!!)
        }
        return spell
    }

    fun GameTestDriver.choosePile(player: EntityId, pile: Set<EntityId>) {
        val decision = pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        decision.playerId shouldBe player
        val index = decision.optionCardIds!!.entries.first { it.value.toSet() == pile }.key
        submitDecision(player, OptionChosenResponse(decision.id, index))
    }

    test("you split, the opponent picks a pile, you keep one card of it and order the rest of both piles") {
        val d = duel()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val sixth = d.putCardOnTopOfLibrary(me, "Island")
        val (c1, c2, c3, c4, c5) = listOf("Forest", "Mountain", "Plains", "Swamp", "Island")
            .map { d.putCardOnTopOfLibrary(me, it) }
        val libraryBefore = d.library(me).size

        val spell = d.castTruthOrTale(me)

        val split = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        split.playerId shouldBe me
        split.options shouldContainExactlyInAnyOrder listOf(c1, c2, c3, c4, c5)
        d.submitCardSelection(me, listOf(c1, c2))

        d.choosePile(opponent, setOf(c1, c2))

        val keep = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        keep.playerId shouldBe me
        keep.options shouldContainExactlyInAnyOrder listOf(c1, c2)
        keep.minSelections shouldBe 1
        keep.maxSelections shouldBe 1
        val handBefore = d.getHandSize(me)
        d.submitCardSelection(me, listOf(c2))

        val order = d.pendingDecision.shouldBeInstanceOf<ReorderLibraryDecision>()
        order.playerId shouldBe me
        order.cards shouldContainExactlyInAnyOrder listOf(c1, c3, c4, c5)
        d.submitOrderedResponse(me, listOf(c4, c1, c5, c3))

        d.isPaused shouldBe false
        d.getHand(me) shouldContain c2
        d.getHandSize(me) shouldBe handBefore + 1
        d.library(me).size shouldBe libraryBefore - 1
        d.library(me).first() shouldBe sixth
        d.library(me).takeLast(4) shouldBe listOf(c4, c1, c5, c3)
        d.getGraveyard(me) shouldBe listOf(spell)
    }

    test("an empty chosen pile puts no card into hand, even from a library of fewer than five cards") {
        val d = duel()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        d.replaceState(d.state.copy(zones = d.state.zones + (ZoneKey(me, Zone.LIBRARY) to emptyList())))
        val cards = listOf("Forest", "Mountain", "Plains").map { d.putCardOnTopOfLibrary(me, it) }

        d.castTruthOrTale(me)
        val handBefore = d.getHandSize(me)
        d.submitCardSelection(me, emptyList())
        d.choosePile(opponent, emptySet())

        val order = d.pendingDecision.shouldBeInstanceOf<ReorderLibraryDecision>()
        order.cards shouldContainExactlyInAnyOrder cards
        d.submitOrderedResponse(me, cards)

        d.isPaused shouldBe false
        d.getHandSize(me) shouldBe handBefore
        d.library(me) shouldBe cards
    }

    test("with several opponents the caster decides which one chooses the pile") {
        val d = newDriver()
        val (me, _, third) = d.initMultiplayer(List(3) { Deck.of("Grizzly Bears" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.activePlayer shouldBe me
        val cards = listOf("Forest", "Mountain", "Plains", "Swamp", "Island")
            .map { d.putCardOnTopOfLibrary(me, it) }

        d.castTruthOrTale(me)
        d.submitCardSelection(me, listOf(cards[0]))

        val pick = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        pick.playerId shouldBe me
        d.submitDecision(me, OptionChosenResponse(pick.id, pick.options.indexOf("Player 3")))

        // A one-card pile leaves nothing to choose: that card goes to hand.
        d.choosePile(third, setOf(cards[0]))

        d.pendingDecision.shouldBeInstanceOf<ReorderLibraryDecision>()
        d.submitOrderedResponse(me, cards.drop(1))
        d.isPaused shouldBe false
        d.getHand(me) shouldContain cards[0]
        d.library(me).takeLast(4) shouldBe cards.drop(1)
    }
})
