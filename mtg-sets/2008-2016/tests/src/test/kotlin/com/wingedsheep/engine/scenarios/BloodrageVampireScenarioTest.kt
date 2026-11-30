package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lea.cards.LightningBolt
import com.wingedsheep.mtg.sets.definitions.m12.cards.BloodrageVampire
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Bloodrage Vampire — {2}{B} Creature — Vampire, 3/1 (M12).
 *
 *   Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1
 *   counter on it.)
 */
class BloodrageVampireScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(BloodrageVampire, LightningBolt))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.plusOnes(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun GameTestDriver.castVampire(me: EntityId): EntityId {
        val spell = putCardInHand(me, "Bloodrage Vampire")
        giveMana(me, Color.BLACK, 3)
        castSpell(me, spell).error shouldBe null
        bothPass()
        return findPermanent(me, "Bloodrage Vampire")!!
    }

    test("enters with a +1/+1 counter after an opponent was dealt damage this turn") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val bolt = driver.putCardInHand(me, "Lightning Bolt")
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, bolt, listOf(driver.getOpponent(me))).error shouldBe null
        driver.bothPass()

        val vampire = driver.castVampire(me)
        driver.plusOnes(vampire) shouldBe 1
        driver.state.projectedState.getToughness(vampire) shouldBe 2
    }

    test("enters without a counter when no opponent was dealt damage, even if you were") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val bolt = driver.putCardInHand(me, "Lightning Bolt")
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, bolt, listOf(me)).error shouldBe null
        driver.bothPass()

        driver.plusOnes(driver.castVampire(me)) shouldBe 0
    }
})
