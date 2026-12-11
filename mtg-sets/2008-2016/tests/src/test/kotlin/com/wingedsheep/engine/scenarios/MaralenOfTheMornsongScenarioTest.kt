package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Maralen of the Mornsong {1}{B}{B} — Legendary Creature (MOR #65).
 * "Players can't draw cards.
 *  At the beginning of each player's draw step, that player loses 3 life, searches their library
 *  for a card, puts it into their hand, then shuffles."
 *
 * Pins: on the opponent's draw step the turn-based draw is prevented, and the trigger acts for the
 * draw-step player rather than Maralen's controller: they lose the life, they search their own
 * library, and the found card goes to their hand.
 */
class MaralenOfTheMornsongScenarioTest : FunSpec({

    test("the draw-step player loses 3 life and tutors from their own library instead of drawing") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putPermanentOnBattlefield(d.player1, "Maralen of the Mornsong")
        val opponent = d.player2
        val bolt = d.putCardOnTopOfLibrary(opponent, "Lightning Bolt")
        val handBefore = d.getHandSize(opponent)

        d.passPriorityUntil(Step.DRAW, opponent)
        d.currentStep shouldBe Step.DRAW
        withClue("players can't draw: the turn-based draw did nothing") {
            d.getHandSize(opponent) shouldBe handBefore
        }
        withClue("Maralen's trigger is waiting on the stack") { d.stackSize shouldBe 1 }

        d.bothPass()
        val search = d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("the draw-step player searches, not Maralen's controller") { search.playerId shouldBe opponent }
        search.options shouldContain bolt
        d.submitCardSelection(opponent, listOf(bolt)).error shouldBe null

        d.getHand(opponent) shouldContain bolt
        d.getHandSize(opponent) shouldBe handBefore + 1
        d.getLifeTotal(opponent) shouldBe 17
        withClue("Maralen's controller loses nothing") { d.getLifeTotal(d.player1) shouldBe 20 }
    }
})
