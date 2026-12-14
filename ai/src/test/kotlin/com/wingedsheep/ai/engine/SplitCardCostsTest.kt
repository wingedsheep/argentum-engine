package com.wingedsheep.ai.engine

import com.wingedsheep.ai.draftsim.DraftsimMana
import com.wingedsheep.ai.draftsim.toScorerCard
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.llm.CardSummary
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Deck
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

    test("an aftermath half is no reason to keep a hand") {
        val aftermath = CardSummary("Left // Right", "{6}{R} // {1}{R}", "Sorcery", oracleText = "Aftermath")
        val rest = hand("{1}{R}", "{6}{R}")
        OpeningHandReader.shouldMulligan(rest + aftermath.copy(oracleText = null), onThePlay = true) shouldBe false
        OpeningHandReader.shouldMulligan(rest + aftermath, onThePlay = true) shouldBe true
    }

    test("a deck's lands answer the more demanding half in each color, not both halves at once") {
        val card = split("{2}{B}", "{3}{B}{B}")
        card.pipsPerCast shouldBe mapOf(Color.BLACK to 2)
        DraftsimMana.castRequirement(card.printedManaCost).plainPips shouldBe mapOf("B" to 2)
        DraftsimMana.pipCounts(card.printedManaCost) shouldBe mapOf("B" to 2.0)

        val hybrid = DraftsimMana.castRequirement("{G/W}{G/W} // {G/W}{R}")
        hybrid.plainPips shouldBe mapOf("R" to 1)
        hybrid.hybridGroups.size shouldBe 2
    }

    fun game(card: com.wingedsheep.sdk.model.CardDefinition, land: String, lands: Int) = GameTestDriver().apply {
        registerCards(TestCards.all + card)
        initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(lands) { putLandOnBattlefield(activePlayer!!, land) }
    }

    test("a cast is priced at the half it casts, and at both when fused") {
        val card = split("{1}{R}", "{3}{U}")
        val d = game(card, "Island", 0)
        val p = d.activePlayer!!
        val id = d.putCardInHand(p, card.name)
        val intents = IntentCatalog.of(d.cardRegistry)
        val component = d.state.getEntity(id)!!.get<CardComponent>()!!
        component.manaValue shouldBe 6
        intents.asCast(component).manaValue shouldBe 2
        intents.asCast(component, CastSpell(p, id, faceIndex = 1)).manaValue shouldBe 4
        intents.asCast(component, CastSpell(p, id, castFused = true)).manaValue shouldBe 6
    }

    test("a card is as castable as whichever half the lands pay for") {
        val card = split("{1}{R}", "{1}{U}")
        fun score(land: String): Double {
            val d = game(card, land, lands = 2)
            val p = d.activePlayer!!
            val id = d.putCardInHand(p, card.name)
            return CardSelectionValue.of(d.state, p, IntentCatalog.of(d.cardRegistry)).score(id)
        }
        score("Island") shouldBe score("Mountain")
        (score("Island") > score("Swamp")) shouldBe true
    }
})
