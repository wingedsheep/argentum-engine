package com.wingedsheep.ai.engine

import com.wingedsheep.ai.arena.harnessRegistry
import com.wingedsheep.engine.core.ActionProcessor
import com.wingedsheep.engine.core.GameConfig
import com.wingedsheep.engine.core.GameInitializer
import com.wingedsheep.engine.core.PlayerConfig
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.model.Deck
import java.lang.management.ManagementFactory
import kotlin.random.Random

/**
 * Single-threaded engine cost probe that stays comparable on a busy machine: it reports thread CPU
 * time and allocated bytes instead of wall clock, and a digest of every action the AI chose, so two
 * builds can be checked for playing the same games before their costs are compared.
 *
 * The AI's combat search also stops at a wall-clock deadline, so on a loaded machine a round can play
 * out differently: compare costs only between rounds whose digests agree.
 *
 * Args: SET GAMES ROUNDS. The first round is warmup.
 */
fun main(args: Array<String>) {
    val set = MtgSetCatalog.requireByCode(args.getOrElse(0) { "BLB" })
    val games = args.getOrElse(1) { "10" }.toInt()
    val rounds = args.getOrElse(2) { "4" }.toInt()
    val registry = harnessRegistry(set)
    val threads = ManagementFactory.getThreadMXBean() as com.sun.management.ThreadMXBean
    val self = Thread.currentThread().threadId()

    repeat(rounds) { round ->
        val cpu = threads.currentThreadCpuTime
        val allocated = threads.getThreadAllocatedBytes(self)
        var digest = 17L
        var steps = 0
        for (game in 1..games) {
            val rng = Random(game.toLong())
            val played = playProbeGame(registry, buildSeededSealedDeck(set.cards, rng), buildSeededSealedDeck(set.cards, rng), game.toLong())
            digest = digest * 1_000_003 + played.first
            steps += played.second
        }
        val cpuMs = (threads.currentThreadCpuTime - cpu) / 1_000_000
        val mb = (threads.getThreadAllocatedBytes(self) - allocated) / 1_000_000
        println("round=$round steps=$steps cpuMs=$cpuMs allocMB=$mb digest=${java.lang.Long.toHexString(digest)}")
    }
}

private fun playProbeGame(registry: CardRegistry, deck1: Deck, deck2: Deck, seed: Long): Pair<Long, Int> {
    val processor = ActionProcessor(registry)
    var state: GameState = GameInitializer(registry).initializeGame(
        GameConfig(
            players = listOf(PlayerConfig("P1", deck1), PlayerConfig("P2", deck2)),
            skipMulligans = true,
            startingPlayerIndex = 0,
            seed = seed,
        )
    ).state
    val ais = state.turnOrder.associateWith { AIPlayer.create(registry, it) }
    var digest = seed
    var steps = 0
    while (!state.gameOver && state.turnNumber < 60 && steps < 6000) {
        val decision = state.pendingDecision
        val action = if (decision != null) {
            SubmitDecision(decision.playerId, ais.getValue(decision.playerId).respondToDecision(state, decision))
        } else {
            ais.getValue(state.priorityPlayerId ?: break).chooseAction(state)
        }
        val result = processor.process(state, action).result
        digest = digest * 31 + action.toString().hashCode()
        digest = digest * 31 + result.events.size
        if (result.error != null) break
        state = result.state
        steps++
    }
    for (player in state.turnOrder) digest = digest * 31 + state.lifeTotal(player)
    return digest * 31 + state.turnNumber to steps
}
