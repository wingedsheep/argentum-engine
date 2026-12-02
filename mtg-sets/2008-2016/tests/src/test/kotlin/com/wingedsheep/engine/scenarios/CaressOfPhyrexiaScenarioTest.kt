package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.CaressOfPhyrexia
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Caress of Phyrexia (NPH #53) — {3}{B}{B} Sorcery.
 *
 * "Target player draws three cards, loses 3 life, and gets three poison counters."
 */
class CaressOfPhyrexiaScenarioTest : FunSpec({

    fun newGame(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + CaressOfPhyrexia)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.poisonOf(player: EntityId): Int =
        state.getEntity(player)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    fun GameTestDriver.castCaressOn(target: EntityId) {
        val caster = activePlayer!!
        val spell = putCardInHand(caster, "Caress of Phyrexia")
        giveMana(caster, Color.BLACK, 5)
        castSpell(caster, spell, listOf(target)).error shouldBe null
        bothPass()
    }

    test("the targeted opponent gets all three parts and the caster none") {
        val driver = newGame()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        val yourHand = driver.getHandSize(you)
        val opponentHand = driver.getHandSize(opponent)

        driver.castCaressOn(opponent)

        driver.getHandSize(opponent) shouldBe opponentHand + 3
        driver.getLifeTotal(opponent) shouldBe 17
        driver.poisonOf(opponent) shouldBe 3
        driver.getHandSize(you) shouldBe yourHand
        driver.getLifeTotal(you) shouldBe 20
        driver.poisonOf(you) shouldBe 0
    }

    test("the caster may target themselves") {
        val driver = newGame()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        val yourHand = driver.getHandSize(you)

        driver.castCaressOn(you)

        driver.getHandSize(you) shouldBe yourHand + 3
        driver.getLifeTotal(you) shouldBe 17
        driver.poisonOf(you) shouldBe 3
        driver.poisonOf(opponent) shouldBe 0
    }

    test("counters add to existing poison, and reaching ten makes the target lose") {
        val driver = newGame()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        driver.addComponent(opponent, CountersComponent(mapOf(CounterType.POISON to 7)))

        driver.castCaressOn(opponent)

        driver.state.gameOver shouldBe true
        driver.state.winnerId shouldBe you
    }
})
