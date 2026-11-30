package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lea.cards.GrizzlyBears
import com.wingedsheep.mtg.sets.definitions.lea.cards.LightningBolt
import com.wingedsheep.mtg.sets.definitions.m10.cards.ChildOfNight
import com.wingedsheep.mtg.sets.definitions.m12.cards.BloodlordOfVaasgoth
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Bloodlord of Vaasgoth — {3}{B}{B} Creature — Vampire Warrior, 3/3 (M12).
 *
 *   Bloodthirst 3. Flying.
 *   Whenever you cast a Vampire creature spell, it gains bloodthirst 3.
 */
class BloodlordOfVaasgothScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(BloodlordOfVaasgoth, ChildOfNight, GrizzlyBears, LightningBolt))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.plusOnes(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while ((state.stack.isNotEmpty() || state.pendingDecision != null) && guard++ < 50) {
            if (state.pendingDecision != null) autoResolveDecision() else bothPass()
        }
    }

    fun GameTestDriver.cast(me: EntityId, name: String, color: Color, amount: Int): EntityId {
        val before = state.getBattlefield().toSet()
        val spell = putCardInHand(me, name)
        giveMana(me, color, amount)
        castSpell(me, spell).error shouldBe null
        resolveAll()
        return state.getBattlefield().single { state.getEntity(it)?.get<CardComponent>()?.name == name && it !in before }
    }

    fun GameTestDriver.boltOpponent(me: EntityId) {
        val bolt = putCardInHand(me, "Lightning Bolt")
        giveMana(me, Color.RED, 1)
        castSpell(me, bolt, listOf(getOpponent(me))).error shouldBe null
        resolveAll()
    }

    test("its own bloodthirst 3 needs an opponent to have been dealt damage this turn") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.plusOnes(driver.cast(me, "Bloodlord of Vaasgoth", Color.BLACK, 5)) shouldBe 0

        val driver2 = createDriver()
        val me2 = driver2.activePlayer!!
        driver2.boltOpponent(me2)
        val lord = driver2.cast(me2, "Bloodlord of Vaasgoth", Color.BLACK, 5)
        driver2.plusOnes(lord) shouldBe 3
        driver2.state.projectedState.getPower(lord) shouldBe 6
    }

    test("a Vampire creature spell you cast gains bloodthirst 3") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.putCreatureOnBattlefield(me, "Bloodlord of Vaasgoth")
        driver.boltOpponent(me)

        val child = driver.cast(me, "Child of Night", Color.BLACK, 2)
        driver.plusOnes(child) shouldBe 3
        driver.state.projectedState.getPower(child) shouldBe 5
    }

    test("without damage dealt to an opponent the granted bloodthirst does nothing") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.putCreatureOnBattlefield(me, "Bloodlord of Vaasgoth")

        driver.plusOnes(driver.cast(me, "Child of Night", Color.BLACK, 2)) shouldBe 0
    }

    test("a non-Vampire creature spell, and a Vampire put onto the battlefield, don't gain it") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.putCreatureOnBattlefield(me, "Bloodlord of Vaasgoth")
        driver.boltOpponent(me)

        driver.plusOnes(driver.cast(me, "Grizzly Bears", Color.GREEN, 2)) shouldBe 0
        driver.plusOnes(driver.putCreatureOnBattlefield(me, "Child of Night")) shouldBe 0
    }

    test("two Bloodlords grant two instances, which are cumulative") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.putCreatureOnBattlefield(me, "Bloodlord of Vaasgoth")
        driver.putCreatureOnBattlefield(me, "Bloodlord of Vaasgoth")
        driver.boltOpponent(me)

        driver.plusOnes(driver.cast(me, "Child of Night", Color.BLACK, 2)) shouldBe 6
    }
})
