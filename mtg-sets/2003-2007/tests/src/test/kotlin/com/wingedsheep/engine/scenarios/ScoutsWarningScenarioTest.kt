package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.DryadArbor
import com.wingedsheep.mtg.sets.definitions.fut.cards.ScoutsWarning
import com.wingedsheep.mtg.sets.definitions.mh3.cards.DrownerOfTruth
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Scout's Warning (FUT #16) — "The next creature card you play this turn can be played as though it
 * had flash. Draw a card." The grant's rules are pinned in `CardPlayedFlashGrantTest`; this pins the
 * card: it draws, and it covers Dryad Arbor and an ordinary creature, whichever comes first.
 */
class ScoutsWarningScenarioTest : FunSpec({

    fun warnedAtEndStep(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ScoutsWarning, DryadArbor, DrownerOfTruth))
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.END)
        val warning = d.putCardInHand(d.player1, "Scout's Warning")
        val handBefore = d.getHandSize(d.player1)
        d.giveMana(d.player1, Color.WHITE, 1)
        d.submitSuccess(CastSpell(d.player1, warning, paymentStrategy = PaymentStrategy.FromPool))
        d.bothPass()
        d.getHandSize(d.player1) shouldBe handBefore // Scout's Warning left, one card drawn
        return d
    }

    test("Dryad Arbor is played in the end step, and the next creature waits for sorcery speed") {
        val d = warnedAtEndStep()
        val arbor = d.putCardInHand(d.player1, "Dryad Arbor")
        val bears = d.putCardInHand(d.player1, "Grizzly Bears")
        d.playLand(d.player1, arbor).error shouldBe null
        d.findPermanent(d.player1, "Dryad Arbor") shouldBe arbor
        d.giveMana(d.player1, Color.GREEN, 2)
        d.castSpell(d.player1, bears).error shouldNotBe null
    }

    test("a creature spell is cast in the end step, and Dryad Arbor then waits") {
        val d = warnedAtEndStep()
        val arbor = d.putCardInHand(d.player1, "Dryad Arbor")
        val bears = d.putCardInHand(d.player1, "Grizzly Bears")
        d.giveMana(d.player1, Color.GREEN, 2)
        d.castSpell(d.player1, bears).error shouldBe null
        d.bothPass()
        d.findPermanent(d.player1, "Grizzly Bears") shouldBe bears
        d.playLand(d.player1, arbor).error shouldNotBe null
    }

    test("the land side of Drowner of Truth is no creature card: it neither gains flash nor spends the grant") {
        val d = warnedAtEndStep()
        val drowner = d.putCardInHand(d.player1, "Drowner of Truth")
        val arbor = d.putCardInHand(d.player1, "Dryad Arbor")
        d.legalActions(d.player1).none { (it.action as? PlayLand)?.cardId == drowner } shouldBe true
        d.submit(PlayLand(d.player1, drowner, asBackFace = true)).error shouldNotBe null
        d.playLand(d.player1, arbor).error shouldBe null
    }
})
