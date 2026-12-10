package com.wingedsheep.engine.mechanics.cost

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.costs.CostAtom
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * The group rule behind `CostAtom.RevealFromHand.sharedColor` — which hand cards can be part of a
 * legal payment, the color groups the choice is confined to, and whether a chosen set shares a
 * color. Plus `SelectCardsDecision.narrowedToSelectionGroup`, the responder-side half.
 */
class SharedColorRevealCostTest : FunSpec({

    fun spell(name: String, manaCost: String) = card(name) {
        this.manaCost = manaCost
        typeLine = "Sorcery"
    }

    val red = spell("Test Red", "{R}")
    val green = spell("Test Green", "{G}")
    val white = spell("Test White", "{W}")
    val greenWhite = spell("Test Green White", "{G}{W}")
    val colorless = spell("Test Colorless", "{2}")

    val pair = CostAtom.RevealFromHand(count = 2, sharedColor = true)

    fun driver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(red, green, white, greenWhite, colorless))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 20), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("cards with no color partner are dropped; the axis off is a no-op") {
        val d = driver()
        val me = d.activePlayer!!
        val r = d.putCardInHand(me, "Test Red")
        val g = d.putCardInHand(me, "Test Green")
        val gw = d.putCardInHand(me, "Test Green White")

        SharedColorRevealCost.eligible(d.state, pair, listOf(r, g, gw)) shouldContainExactlyInAnyOrder listOf(g, gw)
        SharedColorRevealCost.eligible(d.state, pair.copy(sharedColor = false), listOf(r, g, gw)) shouldBe listOf(r, g, gw)
        SharedColorRevealCost.groups(d.state, pair.copy(sharedColor = false), listOf(r, g, gw)) shouldBe null
    }

    test("colorless cards share a color with nothing, not even each other") {
        val d = driver()
        val me = d.activePlayer!!
        val c1 = d.putCardInHand(me, "Test Colorless")
        val c2 = d.putCardInHand(me, "Test Colorless")

        SharedColorRevealCost.eligible(d.state, pair, listOf(c1, c2)) shouldBe emptyList()
        SharedColorRevealCost.satisfiedBy(d.state, pair, listOf(c1, c2)) shouldBe false
    }

    test("a multicolored card sits in a group per color; a pair must share one") {
        val d = driver()
        val me = d.activePlayer!!
        val g = d.putCardInHand(me, "Test Green")
        val w = d.putCardInHand(me, "Test White")
        val gw = d.putCardInHand(me, "Test Green White")

        val groups = SharedColorRevealCost.groups(d.state, pair, listOf(g, w, gw))!!
        groups.map { it.toSet() } shouldContainExactlyInAnyOrder listOf(setOf(g, gw), setOf(w, gw))
        SharedColorRevealCost.satisfiedBy(d.state, pair, listOf(g, gw)) shouldBe true
        SharedColorRevealCost.satisfiedBy(d.state, pair, listOf(w, gw)) shouldBe true
        SharedColorRevealCost.satisfiedBy(d.state, pair, listOf(g, w)) shouldBe false
    }

    test("the largest group leads, so taking the first count candidates is a legal payment") {
        val d = driver()
        val me = d.activePlayer!!
        val w = d.putCardInHand(me, "Test White")
        val g1 = d.putCardInHand(me, "Test Green")
        val gw = d.putCardInHand(me, "Test Green White")
        val g2 = d.putCardInHand(me, "Test Green")

        val pool = SharedColorRevealCost.eligible(d.state, pair, listOf(w, g1, gw, g2))
        SharedColorRevealCost.satisfiedBy(d.state, pair, pool.take(2)) shouldBe true
    }

    test("narrowedToSelectionGroup confines the options to one group able to fill the minimum") {
        val d = driver()
        val me = d.activePlayer!!
        val g = d.putCardInHand(me, "Test Green")
        val w = d.putCardInHand(me, "Test White")
        val gw = d.putCardInHand(me, "Test Green White")
        val decision = SelectCardsDecision(
            id = "d", playerId = me, prompt = "Reveal", context = DecisionContext(),
            options = listOf(g, w, gw), minSelections = 2, maxSelections = 2,
            selectionGroups = listOf(listOf(g, gw), listOf(w, gw))
        )
        val narrowed = decision.narrowedToSelectionGroup()
        narrowed.options shouldBe listOf(g, gw)
        narrowed.selectionGroups shouldBe null
        decision.copy(selectionGroups = null).narrowedToSelectionGroup().options shouldBe listOf(g, w, gw)
    }
})
