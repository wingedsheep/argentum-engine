package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.FungalBehemoth
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Fungal Behemoth (PLC #128): P/T is the number of +1/+1 counters on creatures you control (its
 * own included, which then pump it again); suspended, each time counter removed lets you put a
 * +1/+1 counter on target creature.
 */
class FungalBehemothScenarioTest : FunSpec({

    fun GameTestDriver.seedPlusOnes(id: EntityId, count: Int) {
        replaceState(state.updateEntity(id) { c ->
            c.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to count)))
        })
    }

    fun GameTestDriver.plusOnes(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    test("P/T counts +1/+1 counters on creatures you control, its own counting twice (ruling 2007-02-01)") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(FungalBehemoth))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val behemoth = driver.putCreatureOnBattlefield(me, "Fungal Behemoth")
        val courser = driver.putCreatureOnBattlefield(me, "Centaur Courser")
        val theirs = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.seedPlusOnes(behemoth, 2)
        driver.seedPlusOnes(courser, 3)
        driver.seedPlusOnes(theirs, 4) // an opponent's counters don't count

        // Base 5 (2 + 3) from the characteristic-defining ability, plus its own two counters.
        driver.state.projectedState.getPower(behemoth) shouldBe 7
        driver.state.projectedState.getToughness(behemoth) shouldBe 7
    }

    test("suspended, removing a time counter lets you put a +1/+1 counter on target creature") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(FungalBehemoth))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val courser = driver.putCreatureOnBattlefield(me, "Centaur Courser")
        val behemoth = driver.putCardInHand(me, "Fungal Behemoth")
        driver.giveMana(me, Color.GREEN, 4)
        driver.submitSuccess(SuspendCardFromHand(me, behemoth, xValue = 2))
        driver.getExile(me).contains(behemoth) shouldBe true

        do {
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            driver.passPriorityUntil(Step.UPKEEP)
        } while (driver.activePlayer != me)

        driver.bothPass() // countdown removes one of two time counters
        (driver.pendingDecision is ChooseTargetsDecision) shouldBe true
        driver.submitTargetSelection(me, listOf(courser))
        driver.stackSize shouldBe 1
        driver.bothPass()
        driver.submitYesNo(me, true).error shouldBe null

        driver.plusOnes(courser) shouldBe 1
        driver.state.projectedState.getPower(courser) shouldBe 4
        driver.getExile(me).contains(behemoth) shouldBe true
    }
})
