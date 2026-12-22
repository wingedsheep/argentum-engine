package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SimulationMemoTest : FunSpec({
    val you = EntityId.of("you")
    val opponent = EntityId.of("opponent")

    test("answers a repeated step from memory, and only that one") {
        val memo = SimulationMemo()
        val state = GameState(turnOrder = listOf(you, opponent))
        var processed = 0
        fun ask(from: GameState, player: EntityId) =
            memo.getOrPut(from, PassPriority(player)) { processed++; ExecutionResult.success(from.copy(timestamp = 1)) }

        val first = ask(state, you)
        (ask(state, you) === first) shouldBe true
        processed shouldBe 1
        ask(state, opponent)
        processed shouldBe 2
        // Equal, but another state object: comparing whole states would cost more than it saves.
        ask(state.copy(), you)
        processed shouldBe 3
        memo.clear()
        ask(state, you)
        processed shouldBe 4
    }

    test("holds no more than its capacity, dropping what was used longest ago") {
        val memo = SimulationMemo(capacity = 2)
        val states = List(3) { GameState(turnOrder = listOf(you)) }
        var processed = 0
        fun ask(n: Int) = memo.getOrPut(states[n], PassPriority(you)) { processed++; ExecutionResult.success(states[n]) }
        ask(0); ask(1); ask(0); ask(2)
        processed shouldBe 3
        ask(0)
        processed shouldBe 3
        ask(1)
        processed shouldBe 4
    }

    test("a simulator returns the same outcome for a repeated simulation, and again after forgetting") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(Deck.of("Forest" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val simulator = GameSimulator(driver.cardRegistry)
        val pass = PassPriority(driver.state.priorityPlayerId!!)

        val first = simulator.simulate(driver.state, pass).state
        (simulator.simulate(driver.state, pass).state === first) shouldBe true
        simulator.forgetSimulations()
        val afresh = simulator.simulate(driver.state, pass).state
        (afresh === first) shouldBe false
        afresh shouldBe first
    }
})
