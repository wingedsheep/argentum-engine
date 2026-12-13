package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.RiftElemental
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Rift Elemental — {1}{R}, Remove a time counter from a permanent you control or suspended card you
 * own: +2/+0 until end of turn.
 *
 * The pool is the interesting half: permanents by control, suspended cards (CR 702.62b) by ownership.
 */
class RiftElementalScenarioTest : FunSpec({

    val abilityId = RiftElemental.activatedAbilities.single().id

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(RiftElemental, AncestralVision))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.timeCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun GameTestDriver.setTimeCounters(id: EntityId, count: Int) = replaceState(
        state.updateEntity(id) { it.with(CountersComponent(mapOf(CounterType.TIME to count))) }
    )

    fun GameTestDriver.suspendVision(player: EntityId): EntityId {
        val vision = putCardInHand(player, "Ancestral Vision")
        giveMana(player, Color.BLUE, 1)
        submitSuccess(SuspendCardFromHand(player, vision))
        return vision
    }

    fun GameTestDriver.offer(player: EntityId) =
        legalActions(player).firstOrNull { (it.action as? ActivateAbility)?.abilityId == abilityId && it.affordable }

    fun GameTestDriver.pump(player: EntityId, elemental: EntityId, vararg from: Pair<EntityId, Int>): ExecutionResult {
        giveMana(player, Color.RED, 2)
        return submit(
            ActivateAbility(
                player, elemental, abilityId,
                costPayment = AdditionalCostPayment(
                    distributedCounterRemovals = from.map { (id, n) ->
                        DistributedCounterRemoval(id, CounterType.TIME.printed, n)
                    }
                ),
            )
        )
    }

    test("a suspended card you own pays the cost from exile") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val elemental = driver.putCreatureOnBattlefield(me, "Rift Elemental")
        val vision = driver.suspendVision(me)

        driver.pump(me, elemental, vision to 1).outcome shouldBe Outcome.Done
        driver.timeCounters(vision) shouldBe 3
        // Counters left on it: nothing but the pump is on the stack.
        driver.state.stack.size shouldBe 1
        driver.bothPass()
        driver.state.projectedState.getPower(elemental) shouldBe 3
        driver.state.projectedState.getToughness(elemental) shouldBe 1
    }

    test("taking a suspended card's last time counter triggers its free cast above the pump") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val elemental = driver.putCreatureOnBattlefield(me, "Rift Elemental")
        val vision = driver.suspendVision(me)
        driver.setTimeCounters(vision, 1)

        driver.pump(me, elemental, vision to 1).outcome shouldBe Outcome.Done
        driver.state.stack.size shouldBe 2
        driver.state.getEntity(driver.state.stack.last())
            ?.get<TriggeredAbilityOnStackComponent>()?.sourceId shouldBe vision

        val handBefore = driver.getHand(me).size
        driver.bothPass()
        driver.submitYesNo(me, true)
        driver.submitTargetSelection(me, listOf(me))
        driver.bothPass()
        driver.getHand(me).size shouldBe handBefore + 3
        driver.state.projectedState.getPower(elemental) shouldBe 1
        driver.bothPass()
        driver.state.projectedState.getPower(elemental) shouldBe 3
    }

    test("the offer lists your permanents and your suspended cards, and nothing of your opponent's") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        val elemental = driver.putCreatureOnBattlefield(me, "Rift Elemental")
        val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        val theirs = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        // In exile with a time counter, but never suspended.
        val notSuspended = driver.putCardInExile(me, "Grizzly Bears")
        val vision = driver.suspendVision(me)
        listOf(bears, theirs, notSuspended).forEach { driver.setTimeCounters(it, 2) }
        driver.giveMana(me, Color.RED, 2)

        val info = driver.offer(me)!!.additionalCostInfo!!
        info.counterRemovalCreatures.map { it.entityId } shouldContainExactlyInAnyOrder listOf(bears, vision)
        info.distributedCounterRemovalTotal shouldBe 1

        driver.pump(me, elemental, theirs to 1).outcome.shouldBeInstanceOf<Outcome.Rejected>()
        driver.pump(me, elemental, notSuspended to 1).outcome.shouldBeInstanceOf<Outcome.Rejected>()
        driver.pump(me, elemental, bears to 1).outcome shouldBe Outcome.Done
        driver.timeCounters(bears) shouldBe 1
    }

    test("an opponent's suspended card can't pay, so with no other time counter it isn't offered") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        val vision = driver.suspendVision(me)
        val theirElemental = driver.putCreatureOnBattlefield(opponent, "Rift Elemental")
        driver.passPriority(me)

        driver.giveMana(opponent, Color.RED, 2)
        driver.offer(opponent) shouldBe null
        driver.pump(opponent, theirElemental, vision to 1).outcome.shouldBeInstanceOf<Outcome.Rejected>()
        driver.timeCounters(vision) shouldBe 4

        // A time counter of their own, on the Elemental itself, is all they were missing.
        driver.setTimeCounters(theirElemental, 1)
        driver.offer(opponent)!!.additionalCostInfo!!.counterRemovalCreatures.map { it.entityId } shouldBe
            listOf(theirElemental)
        driver.pump(opponent, theirElemental, theirElemental to 1).outcome shouldBe Outcome.Done
        driver.timeCounters(theirElemental) shouldBe 0
    }
})
