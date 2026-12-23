package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** A life auction lets a player bid more than their life total; the AI must never do it. */
class LifeAuctionAiTest : FunSpec({
    fun auction(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val creature = d.putCreatureOnBattlefield(d.player2, "Force of Nature")
        val spell = d.putCardInHand(d.player1, "Illicit Auction")
        d.giveMana(d.player1, Color.RED, 5)
        d.castSpell(d.player1, spell, listOf(creature)).error shouldBe null
        d.bothPass()
        return d
    }

    test("a bid stays below the bidder's life total") {
        val d = auction()
        d.submitYesNo(d.player2, true)
        val bid = d.pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
        val answer = AIPlayer.create(d.cardRegistry, d.player2).respondToDecision(d.state, bid)
            .shouldBeInstanceOf<NumberChosenResponse>()
        answer.number shouldBeLessThan 20
    }

    test("a bid that can only be topped by dying is passed") {
        val d = auction()
        d.submitYesNo(d.player2, true)
        val bid = d.pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
        d.submitDecision(d.player2, NumberChosenResponse(bid.id, 19))
        val top = d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        AIPlayer.create(d.cardRegistry, d.player1).respondToDecision(d.state, top)
            .shouldBeInstanceOf<YesNoResponse>().choice shouldBe false
    }
})
