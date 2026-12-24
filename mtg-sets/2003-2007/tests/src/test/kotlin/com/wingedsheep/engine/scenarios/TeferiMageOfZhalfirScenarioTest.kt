package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.iko.cards.Slitherwisp
import com.wingedsheep.mtg.sets.definitions.tsp.cards.DurkwoodBaloth
import com.wingedsheep.mtg.sets.definitions.tsp.cards.TeferiMageOfZhalfir
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Teferi, Mage of Zhalfir (TSP #83). The flash grant's rules are covered clause by clause in
 * `OffBattlefieldKeywordGrantTest` and the lock's in `CouldCastSorceryRestrictionTest`; this checks
 * the card and its rulings.
 */
class TeferiMageOfZhalfirScenarioTest : FunSpec({

    fun driver(startingPlayer: Int = 0): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(TeferiMageOfZhalfir, Slitherwisp, DurkwoodBaloth))
        it.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = startingPlayer)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.offers(playerId: EntityId, cardId: EntityId): Boolean =
        legalActions(playerId).any { (it.action as? CastSpell)?.cardId == cardId }

    fun GameTestDriver.timeCounters(card: EntityId): Int =
        state.getEntity(card)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    test("your creature is cast on the opponent's turn and counts as a spell with flash for Slitherwisp") {
        val d = driver(startingPlayer = 1)
        d.putPermanentOnBattlefield(d.player1, "Teferi, Mage of Zhalfir")
        d.putPermanentOnBattlefield(d.player1, "Slitherwisp")
        val courser = d.putCardInHand(d.player1, "Centaur Courser")
        d.giveMana(d.player1, Color.GREEN, 3)
        d.passPriority(d.player2)

        d.castSpell(d.player1, courser).outcome shouldBe Outcome.Done
        withClue("Slitherwisp triggered above the Courser") { d.state.stack.size shouldBe 2 }
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 19
        d.bothPass()
        d.findPermanent(d.player1, "Centaur Courser") shouldNotBe null
    }

    test("you may suspend a creature card any time you could cast an instant") {
        val d = driver(startingPlayer = 1)
        val baloth = d.putCardInHand(d.player1, "Durkwood Baloth")
        d.giveMana(d.player1, Color.GREEN, 1)
        d.passPriority(d.player2)
        d.submitExpectFailure(SuspendCardFromHand(d.player1, baloth))

        d.putPermanentOnBattlefield(d.player1, "Teferi, Mage of Zhalfir")
        d.submitSuccess(SuspendCardFromHand(d.player1, baloth))
        d.timeCounters(baloth) shouldBe 5
    }

    test("an opponent can't cast an instant on your turn") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Teferi, Mage of Zhalfir")
        val bolt = d.putCardInHand(d.player2, "Lightning Bolt")
        d.giveMana(d.player2, Color.RED, 1)
        d.passPriority(d.player1)
        d.offers(d.player2, bolt) shouldBe false
        d.castSpell(d.player2, bolt, listOf(d.player1)).outcome shouldNotBe Outcome.Done
    }

    /** Player 2's Baloth loses its last time counter in their upkeep and they say yes to casting it. */
    fun resolveLastCounter(withTeferi: Boolean): Pair<GameTestDriver, EntityId> {
        val d = driver(startingPlayer = 1)
        val baloth = d.putCardInHand(d.player2, "Durkwood Baloth")
        d.giveMana(d.player2, Color.GREEN, 1)
        d.submitSuccess(SuspendCardFromHand(d.player2, baloth))
        if (withTeferi) d.putPermanentOnBattlefield(d.player1, "Teferi, Mage of Zhalfir")
        d.addComponent(baloth, CountersComponent().withAdded(CounterType.TIME, 1))

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player1)
        d.passPriorityUntil(Step.UPKEEP, d.player2)
        repeat(6) {
            if (d.state.pendingDecision is YesNoDecision) d.submitYesNo(d.player2, true)
            else if (d.state.step == Step.UPKEEP && d.state.stack.isNotEmpty()) d.bothPass()
        }
        d.timeCounters(baloth) shouldBe 0
        return d to baloth
    }

    test("an opponent's suspended card can't be cast as its last time counter comes off, and stays exiled") {
        val (locked, baloth) = resolveLastCounter(withTeferi = true)
        locked.getExile(locked.player2) shouldBe listOf(baloth)
        locked.findPermanent(locked.player2, "Durkwood Baloth") shouldBe null

        withClue("without Teferi the same answer casts it") {
            val (free, _) = resolveLastCounter(withTeferi = false)
            free.findPermanent(free.player2, "Durkwood Baloth") shouldNotBe null
        }
    }
})
