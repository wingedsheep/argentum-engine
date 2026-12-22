package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.sok.cards.Twincast
import com.wingedsheep.mtg.sets.definitions.tsp.cards.HauntingHymn
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Haunting Hymn (TSP #112): "Target player discards two cards. If you cast this spell during your
 * main phase, that player discards four cards instead."
 *
 * Player 1 always casts it at player 2; the four-card mode needs both the caster's own main phase
 * and a spell that was actually cast.
 */
class HauntingHymnScenarioTest : FunSpec({

    fun driver(startingPlayer: Int = 0): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(HauntingHymn, Twincast))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingPlayer = startingPlayer)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castHymn(): EntityId {
        val hymn = putCardInHand(player1, "Haunting Hymn")
        giveMana(player1, Color.BLACK, 6)
        castSpell(player1, hymn, listOf(player2)).error shouldBe null
        return hymn
    }

    /** Player 2 is asked for exactly [count] cards, and the ones they pick are discarded. */
    fun GameTestDriver.discard(count: Int) {
        val decision = pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("the targeted player chooses exactly $count") {
            decision.playerId shouldBe player2
            decision.minSelections shouldBe count
            decision.maxSelections shouldBe count
        }
        val handBefore = getHandSize(player2)
        val picked = decision.options.takeLast(count)
        submitCardSelection(player2, picked).error shouldBe null
        getHandSize(player2) shouldBe handBefore - count
        getGraveyard(player2).containsAll(picked) shouldBe true
    }

    test("cast during your main phase: the target discards four") {
        val d = driver()
        d.castHymn()
        d.bothPass()
        d.discard(4)
    }

    test("cast on your turn outside a main phase: the target discards two") {
        val d = driver()
        d.passPriorityUntil(Step.END)
        d.castHymn()
        d.bothPass()
        d.discard(2)
    }

    test("cast during the opponent's main phase: the target discards two") {
        val d = driver(startingPlayer = 1)
        d.passPriority(d.player2)
        d.castHymn()
        d.bothPass()
        d.discard(2)
    }

    test("a copy made during your main phase was not cast, so it makes the target discard only two") {
        val d = driver()
        val hymn = d.castHymn()
        val twincast = d.putCardInHand(d.player1, "Twincast")
        d.giveMana(d.player1, Color.BLUE, 2)
        d.castSpellWithTargets(d.player1, twincast, listOf(ChosenTarget.Spell(hymn))).error shouldBe null
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        d.submitTargetSelection(d.player1, emptyList()).error shouldBe null

        withClue("the copy resolves first") {
            d.stackSize shouldBe 2
        }
        d.bothPass()
        d.discard(2)

        withClue("the original was cast in the main phase") {
            d.stackSize shouldBe 1
        }
        d.bothPass()
        d.discard(4)
    }

    test("a target with fewer than four cards discards their whole hand") {
        val d = driver()
        d.castHymn()
        d.bothPass()
        d.discard(4)
        d.getHandSize(d.player2) shouldBe 3

        d.castHymn()
        d.bothPass()
        d.pendingDecision shouldBe null
        d.getHandSize(d.player2) shouldBe 0
    }
})
