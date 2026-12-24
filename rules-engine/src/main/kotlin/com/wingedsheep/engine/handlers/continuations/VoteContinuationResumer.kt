package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.PipelineOutputs
import com.wingedsheep.engine.handlers.effects.player.VoteExecutor
import com.wingedsheep.engine.state.GameState

/**
 * Resumes a [com.wingedsheep.sdk.scripting.effects.VoteEffect] one vote at a time: records and
 * announces the vote, asks the next player in turn order, and after the last vote publishes every
 * tally to the frame below so the rest of the spell or ability reads it.
 */
class VoteContinuationResumer : ContinuationResumerModule {

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(VoteContinuation::class, ::resumeVote)
    )

    fun resumeVote(
        state: GameState,
        continuation: VoteContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for a vote")
        }
        val choices = VoteExecutor.optionsFor(continuation)
        val choice = choices.getOrNull(response.optionIndex)
        val voter = continuation.currentPlayerId
        val pass = continuation.optionalVotesRemaining > 0 && response.optionIndex == choices.size
        if (choice == null && !pass) return ExecutionResult.error(state, "Invalid vote index: ${response.optionIndex}")
        val tallies = if (choice == null) continuation.tallies
            else continuation.tallies + (choice to (continuation.tallies[choice] ?: 0) + 1)
        val cast = listOfNotNull(choice?.let { VoteCastEvent(voter, it, continuation.sourceId, continuation.sourceName) })
        val ballots = continuation.ballots + cast
        val events = if (continuation.secret) emptyList() else cast
        val extra = if (continuation.choiceOnly) 0 else if (continuation.optionalVotesRemaining > 0) continuation.optionalVotesRemaining - 1
            else state.controlledBattlefield(voter).count {
                state.projectedState.hasKeyword(it, com.wingedsheep.sdk.core.AbilityFlag.MAY_VOTE_AGAIN)
            }
        if (extra > 0 && !pass) {
            return VoteExecutor.askVote(state, continuation.copy(tallies = tallies, ballots = ballots, optionalVotesRemaining = extra), events)
        }

        // Skip a voter who left the game while an earlier vote was pending.
        val next = continuation.remainingVoters.dropWhile { it !in state.activePlayers }
        if (next.isNotEmpty()) {
            return VoteExecutor.askVote(
                state,
                continuation.copy(currentPlayerId = next.first(), remainingVoters = next.drop(1), tallies = tallies, ballots = ballots, optionalVotesRemaining = 0),
                events = events,
            )
        }

        val numbers = continuation.voteCounts.mapValues { (_, tallied) -> tallies[tallied] ?: 0 }
        val collections = continuation.storeWinnersAs?.let { name ->
            val most = tallies.values.maxOrNull()
            mapOf(name to continuation.candidates.filterIndexed { index, _ ->
                tallies[continuation.choices[index]] == most
            })
        }.orEmpty()
            .plus(continuation.storeBallotsAs?.let { key ->
                mapOf(key to ballots.map { continuation.candidates[continuation.choices.indexOf(it.choice)] })
            }.orEmpty())
            .plus(continuation.storeVoters.mapValues { (_, option) ->
                ballots.filter { it.choice == option }.map { it.playerId }
            })
        val newState = exposeOutputsToNextFrame(state, PipelineOutputs(numbers = numbers, collections = collections))
        val reveal = if (continuation.secret) ballots else events
        val announcements = if (continuation.secret) ballots.mapIndexed { index, ballot ->
            DecisionSubmittedEvent("vote-$index", ballot.playerId, if (continuation.choiceOnly) "Chose ${ballot.choice}" else "Revealed vote: ${ballot.choice}")
        } else emptyList()
        if (continuation.choiceOnly) return checkForMore(newState, announcements)
        return checkForMore(newState, reveal + announcements + VotingFinishedEvent(ballots))
    }
}
