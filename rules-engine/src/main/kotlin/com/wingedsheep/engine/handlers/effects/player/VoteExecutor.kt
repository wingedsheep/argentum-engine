package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.effects.VoteEffect
import kotlin.reflect.KClass

/**
 * Executor for [VoteEffect] (CR 701.38): starting with the controller and proceeding in turn order,
 * each player still in the game votes for one of the choices. Every vote pauses for a
 * [ChooseOptionDecision] whose prompt shows the votes cast so far, and is announced with a
 * [VoteCastEvent]; [com.wingedsheep.engine.handlers.continuations.VoteContinuationResumer] asks the
 * next voter and, after the last vote, publishes each tally under its pipeline number name.
 */
class VoteExecutor : EffectExecutor<VoteEffect> {

    override val effectType: KClass<VoteEffect> = VoteEffect::class

    override fun execute(state: GameState, effect: VoteEffect, context: EffectContext): EffectResult {
        val candidates = effect.from?.let { key ->
            context.pipeline.storedCollections[key]?.distinct()
                ?: return EffectResult.error(state, "No collection named '$key' in storedCollections")
        }.orEmpty()
        val choices = if (effect.from == null) effect.choices else {
            if (candidates.isEmpty()) return EffectResult(
                state = state,
                updatedCollections = listOfNotNull(effect.storeWinnersAs, effect.storeBallotsAs).associateWith { emptyList() }
            )
            // Every seat sees the ballot, so a face-down permanent stands on it unnamed (CR 708.5).
            val names = candidates.map {
                state.getEntity(it)?.get<CardComponent>()?.let { card -> nameVisibleToAll(state, it, card.name) }
                    ?: state.getEntity(it)?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name
                    ?: "Card"
            }
            val counts = names.groupingBy { it }.eachCount()
            val seen = mutableMapOf<String, Int>()
            names.map { name -> if (counts[name] == 1) name else "$name (#${seen.merge(name, 1, Int::plus)})" }
        }
        val voters = state.turnOrderStartingWith(context.controllerId)
        val first = voters.firstOrNull()
            ?: return EffectResult(state = state, updatedStoredNumbers = effect.voteCounts.mapValues { 0 })
        val continuation = VoteContinuation(
            sourceId = context.sourceId,
            sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
            currentPlayerId = first,
            remainingVoters = voters.drop(1),
            choices = choices,
            candidates = candidates,
            storeWinnersAs = effect.storeWinnersAs,
            secret = effect.secret,
            storeBallotsAs = effect.storeBallotsAs,
            storeVoters = effect.storeVoters,
            excludeVoter = effect.excludeVoter,
            tallies = choices.associateWith { 0 },
            voteCounts = effect.voteCounts,
            objectReferences = context.objectReferences,
        )
        return EffectResult.from(askVote(state, continuation))
    }

    companion object {
        fun optionsFor(continuation: VoteContinuation): List<String> =
            offered(continuation).map { continuation.choices[it] }

        private fun offered(continuation: VoteContinuation): List<Int> = continuation.choices.indices.filter {
            !continuation.excludeVoter || continuation.candidates[it] != continuation.currentPlayerId
        }

        /** The permanent or card behind each option, for the client to preview; players and plain words have none. */
        private fun optionCards(state: GameState, continuation: VoteContinuation) =
            if (continuation.candidates.isEmpty()) null
            else offered(continuation).withIndex()
                .filter { (_, choice) -> continuation.candidates[choice] !in state.turnOrder }
                .associate { (option, choice) -> option to listOf(continuation.candidates[choice]) }
                .ifEmpty { null }

        /** Pause for [continuation]'s current voter to vote. */
        fun askVote(
            state: GameState,
            continuation: VoteContinuation,
            events: List<GameEvent> = emptyList(),
        ): ExecutionResult = state.suspendForDecision(
            question = { decisionId ->
                ChooseOptionDecision(
                    id = decisionId,
                    playerId = continuation.currentPlayerId,
                    prompt = votePrompt(continuation),
                    context = DecisionContext(
                        sourceId = continuation.sourceId,
                        sourceName = continuation.sourceName,
                        phase = DecisionPhase.RESOLUTION
                    ),
                    options = optionsFor(continuation).map { choice -> choice.replaceFirstChar { it.uppercase() } } +
                        if (continuation.optionalVotesRemaining > 0) listOf("Pass additional vote") else emptyList(),
                    optionCardIds = optionCards(state, continuation),
                )
            },
            answer = continuation,
            events = events,
        )

        private fun votePrompt(continuation: VoteContinuation): String {
            val choices = optionsFor(continuation)
            // A ballot of permanents can list a whole board: the options show it, the prompt doesn't repeat it.
            if (continuation.candidates.isNotEmpty() && choices.size > 3) {
                val ask = if (continuation.secret) "Vote for one secretly" else "Vote for one"
                val votes = continuation.tallies.filterValues { it > 0 }
                return if (votes.isEmpty() || continuation.secret) ask
                else "$ask (votes so far: ${votes.entries.joinToString(", ") { "${it.key} ${it.value}" }})"
            }
            val ask = "Vote for " + when (choices.size) {
                1 -> choices.single()
                2 -> "${choices[0]} or ${choices[1]}"
                else -> choices.dropLast(1).joinToString(", ") + ", or " + choices.last()
            }
            if (continuation.secret) return ask.replaceFirst("Vote for", "Vote secretly for")
            if (continuation.tallies.values.all { it == 0 }) return ask
            val soFar = choices.joinToString(", ") { "$it ${continuation.tallies[it] ?: 0}" }
            return "$ask (votes so far: $soFar)"
        }
    }
}
