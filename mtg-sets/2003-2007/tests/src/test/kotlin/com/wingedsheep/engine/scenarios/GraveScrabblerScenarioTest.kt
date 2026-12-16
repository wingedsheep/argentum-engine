package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Grave Scrabbler (FUT #86) — {3}{B} 2/2 Zombie, madness {1}{B}. "When this creature enters, if
 * its madness cost was paid, you may return target creature card from a graveyard to its owner's
 * hand."
 *
 * The intervening "if" reads the madness-cast stamp the spell carries onto the permanent: cast
 * from hand, the trigger never goes on the stack; cast for its madness cost after a discard, it
 * returns a creature card — here from the opponent's graveyard, to the opponent's hand.
 */
class GraveScrabblerScenarioTest : FunSpec({
    val selfDiscard = card("Self Discard") {
        manaCost = "{1}"
        typeLine = "Sorcery"
        spell { effect = Effects.Discard(1) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(selfDiscard))
        initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (state.stack.isNotEmpty() && state.pendingDecision == null && guard++ < 20) bothPass()
    }

    fun GameTestDriver.opponentOf(p: EntityId) = if (p == player1) player2 else player1

    test("cast from hand for its mana cost, the enters trigger does not fire") {
        val d = driver()
        val p = d.activePlayer!!
        val bears = d.putCardInGraveyard(p, "Grizzly Bears")
        val scrabbler = d.putCardInHand(p, "Grave Scrabbler")

        d.giveMana(p, Color.BLACK, 4)
        d.castSpell(p, scrabbler).outcome shouldBe Outcome.Done
        d.resolveStack()

        d.findPermanent(p, "Grave Scrabbler").shouldNotBeNull()
        d.pendingDecision shouldBe null
        d.state.stack.isEmpty() shouldBe true
        d.getGraveyard(p) shouldContain bears
        d.getHand(p) shouldNotContain bears
    }

    test("cast for its madness cost, it returns a creature card from an opponent's graveyard to its owner's hand") {
        val d = driver()
        val p = d.activePlayer!!
        val opp = d.opponentOf(p)
        val bears = d.putCardInGraveyard(opp, "Grizzly Bears")
        val scrabbler = d.putCardInHand(p, "Grave Scrabbler")

        val discard = d.putCardInHand(p, "Self Discard")
        d.giveColorlessMana(p, 1)
        d.submitSuccess(CastSpell(p, discard, paymentStrategy = PaymentStrategy.FromPool))
        d.bothPass()
        d.submitCardSelection(p, listOf(scrabbler))
        d.resolveStack()

        d.giveMana(p, Color.BLACK, 2) // madness {1}{B}
        d.submitYesNo(p, true)
        d.resolveStack()

        d.findPermanent(p, "Grave Scrabbler").shouldNotBeNull()
        val ask = d.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        ask.legalTargets.getValue(0) shouldContain bears
        d.submitTargetSelection(p, listOf(bears)).error shouldBe null
        d.bothPass().error shouldBe null
        d.submitYesNo(p, true).error shouldBe null
        d.resolveStack()

        d.getHand(opp) shouldContain bears
        d.getGraveyard(opp) shouldNotContain bears
        d.getHand(p) shouldNotContain bears
    }
})
