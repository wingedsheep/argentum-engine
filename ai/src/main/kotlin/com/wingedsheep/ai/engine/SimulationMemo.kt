package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.state.GameState

/**
 * Remembers what the engine made of an action taken from a state, for the length of one decision.
 *
 * The AI's searches overlap: choosing a spell's targets or modes simulates the cast that is then
 * scored as a candidate, and combat asks whether a block is legal before playing it out. The engine
 * is a pure function of the state and the action, so the second answer is the first one. A repeated
 * step also returns the *same* state object, which makes every step simulated on from it a repeat
 * too, and keeps whatever that state had already worked out about itself.
 *
 * States are matched by identity: comparing two of them would cost more than it saves. The least
 * recently used answers go first once there are [capacity]; [GameSimulator.forgetSimulations] drops
 * the rest when the decision is made. Not thread-safe, like the simulator that owns it.
 */
internal class SimulationMemo(private val capacity: Int = 256) {
    private class Step(private val state: GameState, private val action: GameAction) {
        private val hash = System.identityHashCode(state) * 31 + action.hashCode()
        override fun hashCode(): Int = hash
        override fun equals(other: Any?): Boolean =
            other is Step && other.state === state && other.hash == hash && other.action == action
    }

    private val results = object : LinkedHashMap<Step, ExecutionResult>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Step, ExecutionResult>): Boolean =
            size > capacity
    }

    fun getOrPut(state: GameState, action: GameAction, process: () -> ExecutionResult): ExecutionResult {
        val step = Step(state, action)
        return results[step] ?: process().also { results[step] = it }
    }

    fun clear() = results.clear()
}
