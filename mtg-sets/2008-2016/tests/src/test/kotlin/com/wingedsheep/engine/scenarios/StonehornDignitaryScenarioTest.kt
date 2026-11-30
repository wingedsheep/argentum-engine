package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.StepChangedEvent
import com.wingedsheep.engine.state.components.player.SkipNextCombatPhaseComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m12.cards.StonehornDignitary
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Stonehorn Dignitary (M12 #37) — "When this creature enters, target opponent skips their next
 * combat phase."
 *
 * Pins that the skip lands on the targeted opponent, leaves its controller's own combat alone, takes
 * out exactly the opponent's next combat phase, and is spent by it — their following turn fights.
 */
class StonehornDignitaryScenarioTest : FunSpec({

    val cards = TestCards.all + StonehornDignitary

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(cards)
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    /** Pass through the rest of the active player's turn, returning the steps it entered. */
    fun GameTestDriver.stepsThroughTurn(): List<Step> {
        val player = activePlayer
        val from = events.size
        var guard = 0
        while (activePlayer == player && guard++ < 400) {
            if (state.pendingDecision != null) autoResolveDecision() else bothPass()
        }
        return events.drop(from).filterIsInstance<StepChangedEvent>().map { it.newStep }
    }

    fun GameTestDriver.castDignitary() {
        val dignitary = putCardInHand(player1, "Stonehorn Dignitary")
        giveMana(player1, Color.WHITE, 4)
        castSpell(player1, dignitary).error shouldBe null
        bothPass() // the creature spell resolves; its enters trigger goes on the stack
        (state.pendingDecision as? ChooseTargetsDecision)?.let {
            submitTargetSelection(player1, listOf(player2)).error shouldBe null
        }
        bothPass() // the trigger resolves
    }

    fun GameTestDriver.pending(player: EntityId): Int =
        state.getEntity(player)?.get<SkipNextCombatPhaseComponent>()?.phases ?: 0

    test("the targeted opponent skips their next combat phase, and only that one") {
        val d = driver()
        d.castDignitary()

        withClue("the skip is the opponent's, not its controller's") {
            d.pending(d.player2) shouldBe 1
            d.pending(d.player1) shouldBe 0
        }
        withClue("the controller's own combat this turn still happens") {
            d.stepsThroughTurn() shouldContain Step.BEGIN_COMBAT
        }

        val opponentTurn = d.stepsThroughTurn()
        withClue("the opponent's turn has no combat phase at all. Walked: $opponentTurn") {
            opponentTurn shouldNotContain Step.BEGIN_COMBAT
            opponentTurn shouldNotContain Step.DECLARE_ATTACKERS
            opponentTurn shouldContain Step.POSTCOMBAT_MAIN
        }
        d.pending(d.player2) shouldBe 0

        d.stepsThroughTurn() // the controller's next turn
        withClue("the skip was spent: the opponent's following turn has its combat") {
            d.stepsThroughTurn() shouldContain Step.BEGIN_COMBAT
        }
    }
})
