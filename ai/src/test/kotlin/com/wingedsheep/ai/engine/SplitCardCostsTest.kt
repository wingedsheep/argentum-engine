package com.wingedsheep.ai.engine

import com.wingedsheep.ai.draftsim.toScorerCard
import com.wingedsheep.ai.llm.CardSummary
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * A split card carries both halves' costs combined off the stack (CR 709.4b) but is cast one half at
 * a time (CR 709.3), so the AI judges when and whether it can cast one half by half.
 */
class SplitCardCostsTest : FunSpec({

    fun split(left: String, right: String, vararg rightKeywords: Keyword) = card("Left // Right") {
        layout = CardLayout.SPLIT
        face("Left") { manaCost = left; typeLine = "Sorcery"; spell { effect = Effects.DrawCards(1) } }
        face("Right") {
            manaCost = right
            typeLine = "Sorcery"
            keywords(*rightKeywords)
            spell { effect = Effects.DrawCards(2) }
        }
    }

    test("a split card sits on the curve at its cheaper half") {
        val card = split("{3}{R}", "{1}{U}")
        card.castingManaValue shouldBe 2
        card.toScorerCard().cmc shouldBe 2.0
        card.toScorerCard().manaCost shouldBe "{3}{R} // {1}{U}"
    }

    test("an aftermath half is no early play, since it isn't cast from hand") {
        split("{3}{R}", "{U}", Keyword.AFTERMATH).castingManaValue shouldBe 4
    }

    test("a split card fits a deck only if every half can be paid") {
        val card = split("{3}{R}", "{1}{U}")
        castableWithColors(card, setOf(Color.RED, Color.BLUE)) shouldBe true
        castableWithColors(card, setOf(Color.RED)) shouldBe false
    }

    fun hand(vararg spells: String) = buildList {
        repeat(2) { add(CardSummary("Mountain", typeLine = "Basic Land — Mountain")) }
        spells.forEachIndexed { i, cost -> add(CardSummary("Spell $i", cost, "Sorcery")) }
    }

    test("a two-land hand keeps a split card whose one half it can cast on two") {
        OpeningHandReader.shouldMulligan(hand("{1}{R}", "{1}{R} // {4}{U}", "{6}{R}"), onThePlay = true) shouldBe false
        // The same symbols as one cost are a seven-drop it has no blue for.
        OpeningHandReader.shouldMulligan(hand("{1}{R}", "{1}{R}{4}{U}", "{6}{R}"), onThePlay = true) shouldBe true
    }
})
