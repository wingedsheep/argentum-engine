package com.wingedsheep.engine.view

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * [ClientCard.protections] draws the protection icons. On the battlefield it must be what the
 * projection says, even when that is nothing: falling back to the printed protection would show a
 * permanent as still having the ability it lost. In other zones the printed protection is shown.
 */
class LostProtectionVisibilityTest : FunSpec({

    fun knight(vararg colors: Color) = card("Knight against ${colors.joinToString()}") {
        manaCost = "{0}"
        typeLine = "Creature — Knight"
        power = 2
        toughness = 2
        colors.forEach { keywordAbility(KeywordAbility.protectionFrom(it)) }
    }

    val unbinding = card("Unbinding") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.RemoveProtectionFromColor(Color.BLACK, target(TargetFilter.Creature)) }
    }

    val blackKnight = knight(Color.BLACK)
    val doubleKnight = knight(Color.BLACK, Color.RED)

    val avatar = card("Avatar") {
        manaCost = "{0}"
        typeLine = "Creature — Avatar"
        power = 2
        toughness = 2
        keywordAbility(KeywordAbility.Protection(ProtectionScope.Everything))
    }

    fun game(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(blackKnight, doubleKnight, avatar, unbinding))
        initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** The card's protection colours, which must be the same for both players. */
    fun GameTestDriver.shownProtections(card: EntityId): List<Color> {
        val transformer = ClientStateTransformer(cardRegistry = cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
        val views = listOf(activePlayer!!, getOpponent(activePlayer!!)).map {
            transformer.transform(state, viewingPlayerId = it).cards[card].shouldNotBeNull()
        }
        views.forEach { (Keyword.PROTECTION in it.keywords) shouldBe it.protections.isNotEmpty() }
        return views.map { it.protections }.distinct().single()
    }

    fun GameTestDriver.unbind(creature: EntityId) {
        castSpell(activePlayer!!, putCardInHand(activePlayer!!, unbinding.name), listOf(creature))
        bothPass()
    }

    test("a creature that lost its only printed protection shows none, until it returns") {
        val driver = game()
        val knight = driver.putCreatureOnBattlefield(driver.activePlayer!!, blackKnight.name)
        driver.shownProtections(knight) shouldBe listOf(Color.BLACK)

        driver.unbind(knight)
        driver.shownProtections(knight) shouldBe emptyList()

        driver.passPriorityUntil(Step.UPKEEP)
        driver.shownProtections(knight) shouldBe listOf(Color.BLACK)
    }

    test("the protection it still has is shown") {
        val driver = game()
        val knight = driver.putCreatureOnBattlefield(driver.activePlayer!!, doubleKnight.name)
        driver.unbind(knight)
        driver.shownProtections(knight) shouldBe listOf(Color.RED)
    }

    test("protection from everything shows every color") {
        val driver = game()
        val creature = driver.putCreatureOnBattlefield(driver.activePlayer!!, avatar.name)
        driver.shownProtections(creature) shouldBe Color.entries
    }

    test("a card off the battlefield shows its printed protection") {
        val driver = game()
        val knight = driver.putCardInGraveyard(driver.activePlayer!!, blackKnight.name)
        driver.shownProtections(knight) shouldBe listOf(Color.BLACK)
    }
})
