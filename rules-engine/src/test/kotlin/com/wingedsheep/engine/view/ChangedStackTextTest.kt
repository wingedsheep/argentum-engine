package com.wingedsheep.engine.view

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.identity.TextReplacement
import com.wingedsheep.engine.state.components.identity.TextReplacementCategory
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** A spell on the stack shows its text as a text-changing effect (CR 612.1) left it, not as printed. */
class ChangedStackTextTest : FunSpec({

    fun color(from: String, to: String) = TextReplacement(from, to, TextReplacementCategory.COLOR_WORD)
    fun land(from: String, to: String) = TextReplacement(from, to, TextReplacementCategory.BASIC_LAND_TYPE)
    fun type(from: String, to: String) = TextReplacement(from, to, TextReplacementCategory.CREATURE_TYPE)

    val dread = card("Dread") {
        manaCost = "{B}"
        typeLine = "Instant"
        spell { effect = Effects.Destroy(target(TargetFilter.Creature.notColor(Color.BLACK)), noRegenerate = true) }
    }
    val count = card("Count") {
        manaCost = "{B}"
        typeLine = "Instant"
        spell { effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withColor(Color.BLACK)).count()) }
    }

    fun stackText(name: String, vararg changes: TextReplacement): String? {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(dread, count))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val you = driver.activePlayer!!
        val creature = driver.putCreatureOnBattlefield(you, "Centaur Courser")
        driver.giveMana(you, Color.BLACK, 1)
        val spell = driver.putCardInHand(you, name)
        driver.castSpell(you, spell, if (name == "Dread") listOf(creature) else emptyList())
        val state = driver.state.updateEntity(spell) { it.with(TextReplacementComponent(changes.toList())) }
        return ClientStateTransformer(driver.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
            .transform(state, you).cards[spell]!!.stackText
    }

    test("what it targets") {
        stackText("Dread", color("Black", "Red")) shouldBe
            "Target nonred creature can't be regenerated. Destroy target nonred creature"
    }

    test("an amount counted by the changed word") {
        stackText("Count", color("Black", "Red")) shouldBe "Draw 0 cards"
        stackText("Count", color("Black", "Green")) shouldBe "Draw a card"
    }

    test("each word is changed once, by every change in turn") {
        val changed = TextReplacementComponent(listOf(color("Red", "Blue"), color("Green", "Red")))
        changed.applyToText("Destroy target green creature or a red one.", "") shouldBe
            "Destroy target red creature or a blue one."
        TextReplacementComponent(listOf(color("Red", "Blue"), color("Blue", "Green")))
            .applyToText("Red and blue", "") shouldBe "Green and green"
    }

    test("a word after a capital \"Non\", and a land type inside a landwalk") {
        TextReplacementComponent(listOf(color("White", "Blue"))).applyToText("Nonwhite creatures get -1/-1.", "") shouldBe
            "Nonblue creatures get -1/-1."
        TextReplacementComponent(listOf(type("Elf", "Goblin"))).applyToText("Non-Elf creatures get -1/-1.", "") shouldBe
            "Non-Goblin creatures get -1/-1."
        TextReplacementComponent(listOf(land("Swamp", "Island"))).applyToText("It gains swampwalk. Swampwalk; a Swamp.", "") shouldBe
            "It gains islandwalk. Islandwalk; an Island."
    }

    test("a word in the card's own name stays, and a type changes in its plural too (CR 612.2)") {
        TextReplacementComponent(listOf(color("White", "Black")))
            .applyToText("Exile White Wind. Tap a white creature.", "White Wind") shouldBe "Exile White Wind. Tap a black creature."
        TextReplacementComponent(listOf(type("Elf", "Goblin")))
            .applyToText("An Elf, two Elves and a non-Elf creature; itself.", "") shouldBe
            "A Goblin, two Goblins and a non-Goblin creature; itself."
        TextReplacementComponent(listOf(type("Goblin", "Elf"))).applyToText("Create a Goblin.", "") shouldBe "Create an Elf."
    }
})
