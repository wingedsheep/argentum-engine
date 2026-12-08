package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.RockslideElemental
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Rockslide Elemental (Shards of Alara) — {2}{R} Creature — Elemental 1/1, first strike.
 *
 * "Whenever another creature dies, you may put a +1/+1 counter on this creature."
 */
class RockslideElementalScenarioTest : FunSpec({

    fun GameTestDriver.plusOneCounters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    /** Puts Rockslide Elemental on your side, Bolts an opposing Grizzly Bears, and resolves up to the may. */
    fun killABear(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + RockslideElemental)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val creature = driver.putCreatureOnBattlefield(me, "Rockslide Elemental")
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val bolt = driver.putCardInHand(me, "Lightning Bolt")
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, bolt, listOf(bears)).outcome shouldBe Outcome.Done
        driver.bothPass() // Bolt resolves; the Bears die -> trigger goes on the stack
        driver.bothPass() // the trigger resolves -> may
        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        return Triple(driver, me, creature)
    }

    test("another creature dying lets it take a +1/+1 counter") {
        val (driver, me, creature) = killABear()
        driver.submitYesNo(me, true)
        driver.plusOneCounters(creature) shouldBe 1
        driver.state.projectedState.getPower(creature) shouldBe 2
        driver.state.projectedState.getToughness(creature) shouldBe 2
    }

    test("declining the may leaves it without a counter") {
        val (driver, me, creature) = killABear()
        driver.submitYesNo(me, false)
        driver.plusOneCounters(creature) shouldBe 0
        driver.state.projectedState.getPower(creature) shouldBe 1
    }
})
