package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.VoteEffect
import kotlin.reflect.KClass

/**
 * Executor for [VoteEffect] (CR 701.38): starting with the controller and proceeding in turn order,
 * each player still in the game votes for one of the choices. Every vote pauses for a
 * [ChooseOptionDecision] — or, for objects on the battlefield or in a graveyard, a
 * [SelectCardsDecision] over the objects — whose prompt shows the votes cast so far, and is announced with a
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
            // Copies of a card are told apart by whose they are, and by number only when that isn't enough.
            val duplicated = names.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
            val owned = names.mapIndexed { index, name ->
                val controller = if (name in duplicated) state.projectedState.getController(candidates[index]) else null
                controller?.let { state.getEntity(it)?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name }
                    ?.let { "$name ($it)" } ?: name
            }
            val counts = owned.groupingBy { it }.eachCount()
            val seen = mutableMapOf<String, Int>()
            owned.map { name -> if (counts[name] == 1) name else "$name (#${seen.merge(name, 1, Int::plus)})" }
        }
        val voters = state.turnOrderStartingWith(context.controllerId).flatMap { voter ->
            val additional = state.controlledBattlefield(voter).count {
                state.projectedState.hasKeyword(it, AbilityFlag.ADDITIONAL_VOTE)
            }
            List(1 + additional) { voter }
        }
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

        /** The option a click on [candidate] stands for, or null if it isn't on the ballot. */
        fun optionOf(continuation: VoteContinuation, candidate: EntityId): Int? =
            offered(continuation).indexOfFirst { continuation.candidates.getOrNull(it) == candidate }.takeIf { it >= 0 }

        /**
         * [state] with its pending vote [decisionId] made the only one: whatever is voted for next is
         * what the vote comes to. Lets the AI see what a ballot does without guessing the others'.
         * Null when another question is pending.
         */
        fun asOnlyVote(state: GameState, decisionId: String): GameState? {
            val pending = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decisionId } ?: return null
            val vote = pending.answer as? VoteContinuation ?: return null
            val only = vote.copy(
                remainingVoters = emptyList(), ballots = emptyList(), tallies = vote.tallies.mapValues { 0 },
                optionalVotesRemaining = 1, // nobody is asked again after it
            )
            return state.copy(continuationStack = state.continuationStack.dropLast(1) + pending.copy(answer = only))
        }

        /**
         * The zone every candidate lies in, when voters can see and click the candidates themselves
         * instead of reading a list: the battlefield, or graveyards.
         */
        private fun visibleZone(state: GameState, continuation: VoteContinuation): Zone? {
            val candidates = continuation.candidates
            return when {
                candidates.isEmpty() -> null
                candidates.all { it in state.getBattlefield() } -> Zone.BATTLEFIELD
                candidates.all { id -> state.turnOrder.any { id in state.getGraveyard(it) } } -> Zone.GRAVEYARD
                else -> null
            }
        }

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
                // The chooser can change, but the vote belongs to the original voter (CR 701.38).
                val voter = continuation.currentPlayerId
                val chooser = state.grantedStaticAbilities.lastOrNull {
                    it.entityId in state.activePlayers && (it.ability as? GrantKeyword)?.keyword == AbilityFlag.CONTROL_VOTES.name
                }?.entityId ?: voter
                // Illusion of Choice chooses a ballot's outcome, never whether a player uses
                // Ballot Broker. Ask the voter first, then give the chooser a mandatory ballot.
                val optional = continuation.optionalVotesRemaining > 0 && !continuation.optionalVoteAccepted
                if (optional && chooser != voter) return@suspendForDecision YesNoDecision(
                    id = decisionId,
                    playerId = voter,
                    prompt = "Cast an additional vote? Another player chooses how you vote.",
                    context = DecisionContext(
                        sourceId = continuation.sourceId,
                        sourceName = continuation.sourceName,
                        phase = DecisionPhase.RESOLUTION
                    )
                )
                val voterName = state.getEntity(voter)?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name
                val prefix = if (chooser == voter) "" else "For ${voterName ?: "another player"} — "
                val zone = visibleZone(state, continuation)
                if (zone != null) SelectCardsDecision(
                    id = decisionId,
                    playerId = chooser,
                    prompt = prefix + objectVotePrompt(continuation, if (zone == Zone.BATTLEFIELD) "a permanent" else "a card"),
                    context = DecisionContext(
                        sourceId = continuation.sourceId,
                        sourceName = continuation.sourceName,
                        phase = DecisionPhase.RESOLUTION
                    ),
                    options = offered(continuation).map { continuation.candidates[it] },
                    minSelections = if (optional) 0 else 1,
                    maxSelections = 1,
                    useTargetingUI = zone == Zone.BATTLEFIELD,
                    previouslyChosenPermanents = if (continuation.secret || zone != Zone.BATTLEFIELD) emptyList()
                        else continuation.ballots.map { continuation.candidates[continuation.choices.indexOf(it.choice)] }.distinct(),
                ) else ChooseOptionDecision(
                    id = decisionId,
                    playerId = chooser,
                    prompt = prefix + votePrompt(continuation),
                    context = DecisionContext(
                        sourceId = continuation.sourceId,
                        sourceName = continuation.sourceName,
                        phase = DecisionPhase.RESOLUTION
                    ),
                    options = optionsFor(continuation).map { choice -> choice.replaceFirstChar { it.uppercase() } } +
                        if (optional) listOf("Pass additional vote") else emptyList(),
                    optionCardIds = optionCards(state, continuation),
                )
            },
            answer = continuation,
            events = events,
        )

        private fun objectVotePrompt(continuation: VoteContinuation, what: String): String {
            val ask = when {
                continuation.optionalVotesRemaining > 0 && !continuation.optionalVoteAccepted -> "You may vote for $what again"
                continuation.secret -> "Vote secretly for $what"
                else -> "Vote for $what"
            }
            val votes = continuation.tallies.filterValues { it > 0 }
            return if (votes.isEmpty() || continuation.secret) ask
            else "$ask (votes so far: ${votes.entries.joinToString(", ") { "${it.key} ${it.value}" }})"
        }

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
