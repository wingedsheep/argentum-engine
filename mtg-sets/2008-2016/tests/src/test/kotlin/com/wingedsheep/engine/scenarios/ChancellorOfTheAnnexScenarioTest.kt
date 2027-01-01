package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.KeepHand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.support.answerForcedPayments
import com.wingedsheep.mtg.sets.definitions.nph.cards.ChancellorOfTheAnnex
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Chancellor of the Annex — the opening-hand reveal taxes each opponent's first spell of the game
 * by {1}; on the battlefield it taxes every spell an opponent casts.
 */
class ChancellorOfTheAnnexScenarioTest : FunSpec({

    /** A real game start with the Chancellor in P1's opening hand and P2 as the starting player. */
    fun openingHandWithChancellor(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + ChancellorOfTheAnnex)
        d.initGame(
            Deck.of("Chancellor of the Annex" to 1, "Plains" to 39),
            Deck.of("Mountain" to 40),
            skipMulligans = false,
            startingPlayer = 1
        )
        var s = d.state
        val p1 = d.player1
        val chancellor = s.getLibrary(p1).firstOrNull {
            s.getEntity(it)?.get<CardComponent>()?.name == "Chancellor of the Annex"
        }
        if (chancellor != null) {
            val swapped = s.getHand(p1).first()
            s = s.removeFromZone(ZoneKey(p1, Zone.LIBRARY), chancellor).addToZone(ZoneKey(p1, Zone.HAND), chancellor)
                .removeFromZone(ZoneKey(p1, Zone.HAND), swapped).addToZone(ZoneKey(p1, Zone.LIBRARY), swapped)
            d.replaceState(s)
        }
        d.submit(KeepHand(d.player2)).error shouldBe null
        d.submit(KeepHand(d.player1)).error shouldBe null
        d.passEmptyOpeningHands()
        return d
    }

    /** P2 (the active player) bolts P1 with exactly [mana] red in pool. */
    fun GameTestDriver.opponentBolts(mana: Int) {
        val bolt = putCardInHand(player2, "Lightning Bolt")
        giveMana(player2, Color.RED, mana)
        castSpell(player2, bolt, listOf(player1)).error shouldBe null
    }

    test("revealed: the opponent's first spell is countered when they can't pay {1}; the second is not taxed") {
        val d = openingHandWithChancellor()
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        d.answerOpeningHand(d.player1, use = true).error shouldBe null
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.activePlayer shouldBe d.player2

        d.opponentBolts(1)
        d.stackSize shouldBe 2
        d.bothPass()
        d.answerForcedPayments()
        d.stackSize shouldBe 0
        d.getLifeTotal(d.player1) shouldBe 20
        d.getGraveyardCardNames(d.player2) shouldContain "Lightning Bolt"
        d.state.delayedTriggers shouldBe emptyList()

        // The delayed trigger is spent; the Chancellor is still in hand, so nothing taxes this one.
        d.opponentBolts(1)
        d.stackSize shouldBe 1
        d.bothPass()
        d.getLifeTotal(d.player1) shouldBe 17
    }

    test("revealed: the opponent may pay {1} and the first spell resolves") {
        val d = openingHandWithChancellor()
        d.answerOpeningHand(d.player1, use = true).error shouldBe null
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.opponentBolts(2)
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe d.player2
        d.submitYesNo(d.player2, true).error shouldBe null
        d.bothPass()
        d.getLifeTotal(d.player1) shouldBe 17
    }

    test("not revealed: the opponent's first spell is not taxed") {
        val d = openingHandWithChancellor()
        d.answerOpeningHand(d.player1, use = false).error shouldBe null
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.opponentBolts(1)
        d.stackSize shouldBe 1
        d.state.delayedTriggers shouldBe emptyList()
    }

    test("on the battlefield: every opponent spell is taxed, its controller's own are not") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + ChancellorOfTheAnnex)
            initMirrorMatch(deck = Deck.of("Mountain" to 40))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, "Chancellor of the Annex")

        val mine = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, mine, listOf(opp)).error shouldBe null
        d.stackSize shouldBe 1
        d.bothPass()

        d.passPriority(me)
        val theirs = d.putCardInHand(opp, "Lightning Bolt")
        d.giveMana(opp, Color.RED, 1)
        d.castSpell(opp, theirs, listOf(me)).error shouldBe null
        d.stackSize shouldBe 2
        d.bothPass()
        d.bothPass()
        d.getLifeTotal(me) shouldBe 20
    }
})
