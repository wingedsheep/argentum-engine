package com.wingedsheep.ai.engine

import com.wingedsheep.ai.arena.harnessRegistry
import com.wingedsheep.engine.core.ActionProcessor
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.GameConfig
import com.wingedsheep.engine.core.GameInitializer
import com.wingedsheep.engine.core.PlayerConfig
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.engine.view.LegalActionEnricher
import com.wingedsheep.mtg.sets.MtgSetCatalog
import java.lang.management.ManagementFactory
import kotlin.random.Random

/**
 * What the server adds on top of the engine after every step: each seat's view of the game, and the
 * priority player's legal actions. [EngineCostProbe] doesn't measure either. Same units and the same
 * rule: compare two builds only where their digests agree. The digest covers every view and every
 * action offered, so it also checks that the views themselves haven't changed.
 *
 * The AI only plays the games; its own cost isn't counted.
 *
 * Args: SET GAMES ROUNDS. The first round is warmup.
 */
fun main(args: Array<String>) {
    val set = MtgSetCatalog.requireByCode(args.getOrElse(0) { "BLB" })
    val games = args.getOrElse(1) { "4" }.toInt()
    val rounds = args.getOrElse(2) { "4" }.toInt()
    val registry = harnessRegistry(set)
    val states = (1..games).flatMap { game ->
        val rng = Random(game.toLong())
        val decks = List(2) { buildSeededSealedDeck(set.cards, rng) }
        playedStates(registry, decks.mapIndexed { i, deck -> PlayerConfig("P$i", deck) }, game.toLong())
    }

    val services = EngineServices(registry)
    val transformer = ClientStateTransformer(registry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
    val enumerator = LegalActionEnumerator(
        registry, services.manaSolver, services.costCalculator,
        services.predicateEvaluator, services.conditionEvaluator, services.turnManager,
    )
    val enricher = LegalActionEnricher(services.manaSolver, registry, services.costCalculator)

    repeat(rounds) { round ->
        val views = Meter()
        val actions = Meter()
        var digest = 17L
        for (state in states) {
            state.projectedState
            val seen = views.measure { state.turnOrder.map { transformer.transform(state, it) } }
            val seat = state.priorityPlayerId
            val offered = if (seat == null || state.pendingDecision != null) emptyList() else {
                actions.measure { enricher.enrich(enumerator.enumerate(state, seat), state, seat) }
            }
            digest = digest * 31 + seen.toString().hashCode()
            digest = digest * 31 + offered.toString().hashCode()
        }
        println("round=$round states=${states.size} views: $views actions: $actions digest=${java.lang.Long.toHexString(digest)}")
    }
}

private class Meter {
    private val threads = ManagementFactory.getThreadMXBean() as com.sun.management.ThreadMXBean
    private val self = Thread.currentThread().threadId()
    private var cpu = 0L
    private var allocated = 0L

    fun <T> measure(block: () -> T): T {
        val cpuBefore = threads.currentThreadCpuTime
        val allocatedBefore = threads.getThreadAllocatedBytes(self)
        return block().also {
            cpu += threads.currentThreadCpuTime - cpuBefore
            allocated += threads.getThreadAllocatedBytes(self) - allocatedBefore
        }
    }

    override fun toString() = "cpuMs=${cpu / 1_000_000} allocMB=${allocated / 1_000_000}"
}

private fun playedStates(registry: CardRegistry, players: List<PlayerConfig>, seed: Long): List<GameState> {
    val processor = ActionProcessor(registry)
    var state = GameInitializer(registry).initializeGame(
        GameConfig(players = players, skipMulligans = true, startingPlayerIndex = 0, seed = seed)
    ).state
    val ais = state.turnOrder.associateWith { AIPlayer.create(registry, it) }
    val states = mutableListOf(state)
    while (!state.gameOver && state.turnNumber < 60 && states.size < 6000) {
        val decision = state.pendingDecision
        val action = if (decision != null) {
            SubmitDecision(decision.playerId, ais.getValue(decision.playerId).respondToDecision(state, decision))
        } else {
            ais.getValue(state.priorityPlayerId ?: break).chooseAction(state)
        }
        val result = processor.process(state, action).result
        if (result.error != null) break
        state = result.state
        states += state
    }
    return states
}
