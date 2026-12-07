package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.mechanics.layers.StateProjector
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.AvenMimeomancer
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Aven Mimeomancer (Alara Reborn #2) — {1}{W}{U} 3/1 Flying.
 *
 * "At the beginning of your upkeep, you may put a feather counter on target creature. If you do,
 * that creature has base power and toughness 3/1 and has flying for as long as it has a feather
 * counter on it."
 *
 * The 3/1 + flying is a resolution-created effect gated on the target's feather counter: it
 * outlives the Mimeomancer (ruling), keeps counters/modifiers applying on top of the layer 7b set,
 * and ends for good once the counter is gone.
 */
class AvenMimeomancerScenarioTest : FunSpec({

    val projector = StateProjector()

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + AvenMimeomancer)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun advanceToUpkeepOf(driver: GameTestDriver, player: EntityId) {
        driver.passPriorityUntil(Step.DRAW, maxPasses = 200)
        if (driver.activePlayer == player) driver.passPriorityUntil(Step.DRAW, maxPasses = 200)
        driver.passPriorityUntil(Step.UPKEEP, maxPasses = 200)
        driver.activePlayer shouldBe player
    }

    fun feathers(driver: GameTestDriver, id: EntityId): Int =
        driver.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.FEATHER) ?: 0

    /** Target [target] with the upkeep trigger and answer its "you may" with [accept]. */
    fun resolveTrigger(driver: GameTestDriver, me: EntityId, target: EntityId, accept: Boolean) {
        driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        driver.submitTargetSelection(me, listOf(target))
        driver.bothPass()
        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(me, accept)
    }

    test("feathered creature becomes a 3/1 flier that keeps it after the Mimeomancer leaves") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)

        val mimeomancer = driver.putCreatureOnBattlefield(me, "Aven Mimeomancer")
        val courser = driver.putCreatureOnBattlefield(opp, "Centaur Courser")

        advanceToUpkeepOf(driver, me)
        resolveTrigger(driver, me, courser, accept = true)

        feathers(driver, courser) shouldBe 1
        projector.getProjectedPower(driver.state, courser) shouldBe 3
        projector.getProjectedToughness(driver.state, courser) shouldBe 1
        projector.project(driver.state).hasKeyword(courser, Keyword.FLYING) shouldBe true

        // Ruling: the effect continues even if Aven Mimeomancer leaves the battlefield.
        driver.moveToGraveyard(mimeomancer)
        projector.getProjectedPower(driver.state, courser) shouldBe 3
        projector.getProjectedToughness(driver.state, courser) shouldBe 1
        projector.project(driver.state).hasKeyword(courser, Keyword.FLYING) shouldBe true

        // Losing the feather counter ends both halves; Centaur Courser is a 3/3 without flying.
        driver.replaceState(driver.state.updateEntity(courser) {
            it.with(it.get<CountersComponent>()!!.withRemoved(CounterType.FEATHER, 1))
        })
        projector.getProjectedPower(driver.state, courser) shouldBe 3
        projector.getProjectedToughness(driver.state, courser) shouldBe 3
        projector.project(driver.state).hasKeyword(courser, Keyword.FLYING) shouldBe false
    }

    test("declining the may puts no counter and leaves the creature unchanged") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)

        driver.putCreatureOnBattlefield(me, "Aven Mimeomancer")
        val courser = driver.putCreatureOnBattlefield(opp, "Centaur Courser")

        advanceToUpkeepOf(driver, me)
        resolveTrigger(driver, me, courser, accept = false)

        feathers(driver, courser) shouldBe 0
        projector.getProjectedToughness(driver.state, courser) shouldBe 3
        projector.project(driver.state).hasKeyword(courser, Keyword.FLYING) shouldBe false
    }
})
