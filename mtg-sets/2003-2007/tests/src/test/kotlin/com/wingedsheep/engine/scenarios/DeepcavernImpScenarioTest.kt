package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.DeepcavernImp
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Deepcavern Imp (FUT #83) — "Flying, haste. Echo—Discard a card."
 *
 * Non-mana echo itself is proved in `EchoTest`; this pins the card: cast, then a card discarded at
 * the next upkeep keeps it, and the echo isn't owed again.
 */
class DeepcavernImpScenarioTest : FunSpec({

    test("discarding a card pays its echo once") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(DeepcavernImp))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val imp = d.putCardInHand(me, "Deepcavern Imp")
        d.giveMana(me, Color.BLACK, 3)
        d.castSpell(me, imp)
        d.bothPass()

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe me
        val card = d.getHand(me).first()
        d.submitCardSelection(me, listOf(card))
        (card in d.getGraveyard(me)) shouldBe true
        (imp in d.state.getBattlefield()) shouldBe true

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        d.stackSize shouldBe 0
    }
})
