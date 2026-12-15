package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.NullProfusion
import com.wingedsheep.mtg.sets.definitions.rav.cards.EyeOfTheStorm
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Null Profusion — {4}{B}{B} Enchantment (Planar Chaos #89)
 *
 * "Skip your draw step.
 *  Whenever you play a card, draw a card.
 *  Your maximum hand size is two."
 *
 * "Play a card" is both halves of one trigger: casting a card as a spell and playing a land. The
 * ruling that matters is the negative one — casting a *copy* of a card isn't playing a card — so a
 * free copy cast through Eye of the Storm must not draw a second card.
 */
class NullProfusionScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + NullProfusion + EyeOfTheStorm)
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putPermanentOnBattlefield(d.player1, "Null Profusion")
        return d
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while ((state.stack.isNotEmpty() || state.pendingDecision != null) && guard < 40) {
            if (state.pendingDecision != null) autoResolveDecision() else bothPass()
            guard++
        }
    }

    test("casting a spell card draws a card") {
        val d = driver()
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        val handWithBolt = d.getHandSize(d.player1)
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, bolt, listOf(d.player2)).error shouldBe null
        d.resolveStack()

        withClue("Bolt left the hand and the trigger replaced it") {
            d.getHandSize(d.player1) shouldBe handWithBolt
        }
        d.getLifeTotal(d.player2) shouldBe 17
    }

    test("playing a land draws a card") {
        val d = driver()
        val mountain = d.putCardInHand(d.player1, "Mountain")
        val handWithLand = d.getHandSize(d.player1)
        d.playLand(d.player1, mountain).error shouldBe null
        d.resolveStack()

        withClue("the land play is playing a card") {
            d.getHandSize(d.player1) shouldBe handWithLand
        }
    }

    test("casting a copy of a card doesn't draw") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Eye of the Storm")
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        val handWithBolt = d.getHandSize(d.player1)
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, bolt, listOf(d.player2)).error shouldBe null

        // Eye exiles the Bolt card and offers a free cast of its copy; cast it at the opponent.
        var guard = 0
        while ((d.state.stack.isNotEmpty() || d.state.pendingDecision != null) && guard < 80) {
            val decision = d.state.pendingDecision
            when {
                decision is ChooseTargetsDecision ->
                    d.submitTargetSelection(d.player1, listOf(d.player2)).error shouldBe null
                decision is SelectCardsDecision ->
                    d.submitCardSelection(d.player1, listOf(decision.options.first())).error shouldBe null
                decision != null -> d.autoResolveDecision()
                else -> d.bothPass()
            }
            guard++
        }

        withClue("the copy was cast and resolved") { d.getLifeTotal(d.player2) shouldBe 17 }
        withClue("only the cast Bolt card drew; the cast copy didn't") {
            d.getHandSize(d.player1) shouldBe handWithBolt
        }
    }

    test("its controller skips their draw step and discards down to two at cleanup") {
        val d = driver()
        val startingHand = d.getHandSize(d.player1)

        d.passPriorityUntil(Step.END)
        d.bothPass()

        val decision = d.pendingDecision
        decision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe d.player1
        decision.minSelections shouldBe startingHand - 2
        d.submitCardSelection(d.player1, d.getHand(d.player1).take(startingHand - 2))
        d.getHandSize(d.player1) shouldBe 2

        val opponentHand = d.getHandSize(d.player2)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        withClue("the opponent's draw step is untouched") {
            d.getHandSize(d.player2) shouldBe opponentHand + 1
        }

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player1)
        withClue("the controller's draw step was skipped") {
            d.getHandSize(d.player1) shouldBe 2
        }
    }
})
