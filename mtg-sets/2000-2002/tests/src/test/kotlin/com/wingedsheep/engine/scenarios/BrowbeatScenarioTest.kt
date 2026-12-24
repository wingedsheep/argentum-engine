package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.jud.cards.Browbeat
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Browbeat (JUD #82) — "Any player may have Browbeat deal 5 damage to them. If no one does, target
 * player draws three cards."
 *
 * Every player is asked, the caster included, even after someone accepts; the draw happens only when
 * all of them decline.
 */
class BrowbeatScenarioTest : FunSpec({
    val cards = TestCards.all + Browbeat

    /** Player 1 casts Browbeat, naming themselves as the player who draws, and it starts to resolve. */
    fun browbeatResolving(): GameTestDriver = GameTestDriver().apply {
        registerCards(cards)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        val browbeat = putCardInHand(player1, "Browbeat")
        giveMana(player1, Color.RED, 3)
        castSpellWithTargets(player1, browbeat, listOf(ChosenTarget.Player(player1))).error shouldBe null
        bothPass().error shouldBe null
    }

    fun GameTestDriver.answer(first: Boolean, second: Boolean) {
        withClue("the active player is asked first") {
            pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe player1
        }
        submitYesNo(player1, first).error shouldBe null
        withClue("the other player is asked whatever the first one said") {
            pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe player2
        }
        submitYesNo(player2, second).error shouldBe null
        pendingDecision shouldBe null
    }

    test("nobody takes the damage, so the target player draws three cards") {
        val d = browbeatResolving()
        val hand = d.getHandSize(d.player1)
        d.answer(first = false, second = false)

        d.getHandSize(d.player1) shouldBe hand + 3
        d.getLifeTotal(d.player1) shouldBe 20
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("one player takes 5 damage and no cards are drawn") {
        val d = browbeatResolving()
        val hand = d.getHandSize(d.player1)
        d.answer(first = false, second = true)

        d.getHandSize(d.player1) shouldBe hand
        d.getLifeTotal(d.player1) shouldBe 20
        d.getLifeTotal(d.player2) shouldBe 15
    }

    test("both players may take the damage") {
        val d = browbeatResolving()
        val hand = d.getHandSize(d.player1)
        d.answer(first = true, second = true)

        d.getHandSize(d.player1) shouldBe hand
        d.getLifeTotal(d.player1) shouldBe 15
        d.getLifeTotal(d.player2) shouldBe 15
    }
})
