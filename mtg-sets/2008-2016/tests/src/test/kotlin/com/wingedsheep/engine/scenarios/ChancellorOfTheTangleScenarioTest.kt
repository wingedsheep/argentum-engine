package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.KeepHand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.ChancellorOfTheTangle
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Chancellor of the Tangle — the opening-hand reveal adds {G} at the beginning of the revealer's
 * own first main phase, skipping an opponent's earlier first turn, and only once.
 */
class ChancellorOfTheTangleScenarioTest : FunSpec({

    /** A real two-player game start with the Chancellor in P1's opening hand. */
    fun openingHandWithChancellor(startingPlayer: Int = 1): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + ChancellorOfTheTangle)
        val ids = d.initMultiplayer(
            listOf(Deck.of("Chancellor of the Tangle" to 1, "Forest" to 39), Deck.of("Mountain" to 40)),
            skipMulligans = false,
            startingPlayer = startingPlayer
        )
        var s = d.state
        val p1 = d.player1
        val chancellor = s.getLibrary(p1).firstOrNull {
            s.getEntity(it)?.get<CardComponent>()?.name == "Chancellor of the Tangle"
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

    fun GameTestDriver.green(player: EntityId): Int =
        state.getEntity(player)?.get<ManaPoolComponent>()?.green ?: 0

    test("revealed: the opponent's first main phase passes by; the revealer's adds {G} once") {
        val d = openingHandWithChancellor()
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        d.answerOpeningHand(d.player1, use = true).error shouldBe null

        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.activePlayer shouldBe d.player2
        d.stackSize shouldBe 0
        d.green(d.player1) shouldBe 0
        d.green(d.player2) shouldBe 0

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player1)
        d.stackSize shouldBe 1
        d.bothPass()
        d.stackSize shouldBe 0
        d.green(d.player1) shouldBe 1
        d.state.delayedTriggers shouldBe emptyList()

        d.passPriorityUntil(Step.POSTCOMBAT_MAIN, d.player1)
        d.green(d.player1) shouldBe 0
        d.stackSize shouldBe 0
    }

    test("revealed on the play: fires in the revealer's very first turn") {
        val d = openingHandWithChancellor(startingPlayer = 0)
        d.answerOpeningHand(d.player1, use = true).error shouldBe null
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.activePlayer shouldBe d.player1
        d.bothPass()
        d.green(d.player1) shouldBe 1
    }

    test("not revealed: no mana at the first main phase") {
        val d = openingHandWithChancellor(startingPlayer = 0)
        d.answerOpeningHand(d.player1, use = false).error shouldBe null
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.stackSize shouldBe 0
        d.green(d.player1) shouldBe 0
    }
})
