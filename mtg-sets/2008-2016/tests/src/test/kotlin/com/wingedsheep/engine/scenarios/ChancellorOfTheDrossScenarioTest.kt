package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.KeepHand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lci.cards.BloodletterOfAclazotz
import com.wingedsheep.mtg.sets.definitions.nph.cards.ChancellorOfTheDross
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Chancellor of the Dross — the opening-hand reveal drains each opponent for 3 at the game's first
 * upkeep, gaining the life actually lost.
 */
class ChancellorOfTheDrossScenarioTest : FunSpec({

    /** A real [players]-player game start with the Chancellor in P1's opening hand. */
    fun openingHandWithChancellor(players: Int = 2, startingPlayer: Int = 1): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + ChancellorOfTheDross + BloodletterOfAclazotz)
        val ids = d.initMultiplayer(
            listOf(Deck.of("Chancellor of the Dross" to 1, "Swamp" to 39)) +
                List(players - 1) { Deck.of("Mountain" to 40) },
            skipMulligans = false,
            startingPlayer = startingPlayer
        )
        var s = d.state
        val p1 = d.player1
        val chancellor = s.getLibrary(p1).firstOrNull {
            s.getEntity(it)?.get<CardComponent>()?.name == "Chancellor of the Dross"
        }
        if (chancellor != null) {
            val swapped = s.getHand(p1).first()
            s = s.removeFromZone(ZoneKey(p1, Zone.LIBRARY), chancellor).addToZone(ZoneKey(p1, Zone.HAND), chancellor)
                .removeFromZone(ZoneKey(p1, Zone.HAND), swapped).addToZone(ZoneKey(p1, Zone.LIBRARY), swapped)
            d.replaceState(s)
        }
        for (offset in ids.indices) {
            d.submit(KeepHand(ids[(startingPlayer + offset) % ids.size])).error shouldBe null
        }
        d.passEmptyOpeningHands()
        return d
    }

    test("revealed: drains 3 at the game's first upkeep, even on the opponent's turn, and only once") {
        val d = openingHandWithChancellor()
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        d.answerOpeningHand(d.player1, use = true).error shouldBe null

        d.passPriorityUntil(Step.UPKEEP)
        d.activePlayer shouldBe d.player2
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 17
        d.getLifeTotal(d.player1) shouldBe 23
        d.state.delayedTriggers shouldBe emptyList()

        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.stackSize shouldBe 0
        d.getLifeTotal(d.player2) shouldBe 17
        d.getLifeTotal(d.player1) shouldBe 23
    }

    test("not revealed: the first upkeep drains nobody") {
        val d = openingHandWithChancellor()
        d.answerOpeningHand(d.player1, use = false).error shouldBe null
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.getLifeTotal(d.player1) shouldBe 20
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("multiplayer: each opponent loses 3 and the gain is the total lost") {
        val d = openingHandWithChancellor(players = 3)
        d.answerOpeningHand(d.player1, use = true).error shouldBe null
        d.passPriorityUntil(Step.UPKEEP)
        repeat(3) { d.passPriority(d.state.priorityPlayerId!!).error shouldBe null }
        val opponents = d.state.turnOrder.filter { it != d.player1 }
        opponents.map { d.getLifeTotal(it) } shouldBe listOf(17, 17)
        d.getLifeTotal(d.player1) shouldBe 26
    }

    test("the gain follows the life actually lost: Bloodletter of Aclazotz doubles both") {
        val d = openingHandWithChancellor(startingPlayer = 0)
        d.answerOpeningHand(d.player1, use = true).error shouldBe null
        d.passPriorityUntil(Step.UPKEEP)
        d.activePlayer shouldBe d.player1
        d.putPermanentOnBattlefield(d.player1, "Bloodletter of Aclazotz")
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 14
        d.getLifeTotal(d.player1) shouldBe 26
    }
})
