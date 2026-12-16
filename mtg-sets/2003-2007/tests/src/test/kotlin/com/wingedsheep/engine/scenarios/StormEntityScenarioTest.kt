package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Storm Entity — "enters with a +1/+1 counter on it for each other spell cast this turn."
 *
 * Proves the entry replacement counts every player's casts (including one cast in response while
 * Storm Entity waited on the stack) and never counts Storm Entity's own cast.
 */
class StormEntityScenarioTest : FunSpec({

    fun plusOneCounters(driver: GameTestDriver, entity: com.wingedsheep.sdk.model.EntityId): Int =
        driver.state.getEntity(entity)?.get<CountersComponent>()
            ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    test("counts both players' other spells, including one cast while it was on the stack") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val caster = driver.activePlayer!!
        val opponent = driver.getOpponent(caster)

        // Spell #1: the caster's own Lightning Bolt, resolved before Storm Entity is cast.
        val firstBolt = driver.putCardInHand(caster, "Lightning Bolt")
        driver.giveMana(caster, Color.RED, 1)
        driver.castSpell(caster, firstBolt, listOf(opponent)).error shouldBe null
        driver.bothPass()

        // Storm Entity goes on the stack.
        val entity = driver.putCardInHand(caster, "Storm Entity")
        driver.giveMana(caster, Color.RED, 2)
        driver.castSpell(caster, entity).error shouldBe null

        // Spell #2: the opponent responds with a Lightning Bolt while Storm Entity waits.
        driver.passPriority(caster)
        val response = driver.putCardInHand(opponent, "Lightning Bolt")
        driver.giveMana(opponent, Color.RED, 1)
        driver.castSpell(opponent, response, listOf(caster)).error shouldBe null

        driver.bothPass() // resolve the opponent's Bolt
        driver.bothPass() // resolve Storm Entity

        driver.assertPermanentExists(caster, "Storm Entity")
        val permanent = driver.findPermanent(caster, "Storm Entity")!!
        plusOneCounters(driver, permanent) shouldBe 2
        driver.state.projectedState.getPower(permanent) shouldBe 3
        driver.state.projectedState.getToughness(permanent) shouldBe 3
    }

    test("the first spell of the turn enters with no counters — it doesn't count itself") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val caster = driver.activePlayer!!
        val entity = driver.putCardInHand(caster, "Storm Entity")
        driver.giveMana(caster, Color.RED, 2)
        driver.castSpell(caster, entity).error shouldBe null
        driver.bothPass()

        driver.assertPermanentExists(caster, "Storm Entity")
        val permanent = driver.findPermanent(caster, "Storm Entity")!!
        plusOneCounters(driver, permanent) shouldBe 0
        driver.state.projectedState.getPower(permanent) shouldBe 1
        driver.state.projectedState.getToughness(permanent) shouldBe 1
    }
})
