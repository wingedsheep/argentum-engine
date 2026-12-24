package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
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
            val names = candidates.map {
                state.getEntity(it)?.get<CardComponent>()?.name
                    ?: state.getEntity(it)?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name
                    ?: "Card"
            }
            val counts = names.groupingBy { it }.eachCount()
            names.mapIndexed { index, name -> if (counts[name] == 1) name else "$name (#${index + 1})" }
        }
        val voters = state.turnOrderStartingWith(context.controllerId)
            .filter { effect.participants == com.wingedsheep.sdk.scripting.references.Player.Each || state.isOpponentOf(it, context.controllerId) }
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
            choiceOnly = effect.choiceOnly,
            tallies = choices.associateWith { 0 },
            voteCounts = effect.voteCounts,
            objectReferences = context.objectReferences,
        )
        return EffectResult.from(askVote(state, continuation))
    }

    companion object {
        fun optionsFor(continuation: VoteContinuation): List<String> =
            if (!continuation.excludeVoter) continuation.choices else continuation.choices.filterIndexed { index, _ ->
                continuation.candidates[index] != continuation.currentPlayerId
            }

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
                        if (continuation.optionalVotesRemaining > 0) listOf("Pass additional vote") else emptyList()
                )
            },
            answer = continuation,
            events = events,
        )

        private fun votePrompt(continuation: VoteContinuation): String {
            val choices = optionsFor(continuation)
            val ask = "Vote for " + when (choices.size) {
                1 -> choices.single()
                2 -> "${choices[0]} or ${choices[1]}"
                else -> choices.dropLast(1).joinToString(", ") + ", or " + choices.last()
            }
            if (continuation.choiceOnly) return ask.replaceFirst("Vote for", "Choose secretly:")
            if (continuation.secret) return ask.replaceFirst("Vote for", "Vote secretly for")
            if (continuation.tallies.values.all { it == 0 }) return ask
            val soFar = choices.joinToString(", ") { "$it ${continuation.tallies[it] ?: 0}" }
            return "$ask (votes so far: $soFar)"
        }
    }
}
