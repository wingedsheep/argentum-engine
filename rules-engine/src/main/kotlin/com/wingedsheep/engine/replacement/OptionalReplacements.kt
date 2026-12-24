package com.wingedsheep.engine.replacement

import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DecisionRequestedEvent
import com.wingedsheep.engine.core.DecisionSubmittedEvent
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.OptionalReplacementOrderReplay
import com.wingedsheep.engine.core.OptionalReplacementReplay
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PendingDecision
import com.wingedsheep.engine.core.SearchCardInfo
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.handlers.effects.LibraryPlacement
import com.wingedsheep.engine.handlers.effects.ZoneChangeRedirectResult
import com.wingedsheep.engine.mechanics.GraveyardOrdering
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * A player's answer to an optional replacement ("you may … instead") for one object: whether
 * [objectRef] goes where [instead] says. Keyed by both, so declining one optional replacement
 * leaves a different one on the same object still to ask.
 */
@Serializable
data class OptionalReplacementAnswer(val objectRef: ObjectRef, val instead: String, val accept: Boolean)

/**
 * The order, top card first, in which [ownerId] puts the cards they chose to send to the top of
 * their library with optional replacements in one simultaneous event (Pulmonic Sliver's ruling:
 * the player chooses the order and doesn't reveal it).
 */
@Serializable
data class LibraryTopOrder(val ownerId: EntityId, val topFirst: List<EntityId>)

/**
 * A card an accepted optional replacement put on top of its owner's library, and the event it
 * moved in: `GameState.nextObjectGeneration` as the event's look-back state stood (CR 603.10a).
 * The cards of one simultaneous event share it; each later event of the action starts after an
 * earlier one moved something, so its counter is higher.
 */
@Serializable
data class LibraryTopArrival(val entityId: EntityId, val event: Long)

/**
 * An optional replacement a run of an action met with no answer recorded: [chooserId] must say
 * whether [objectRef], about to move to [originalDestination], goes where [instead] says; "no"
 * sends it to [declinedDestination] (another replacement may still change it). [event] is the
 * simultaneous event it was met in (see [LibraryTopArrival]).
 */
@Serializable
data class OptionalReplacementQuestion(
    val objectRef: ObjectRef,
    val chooserId: EntityId,
    val sourceId: EntityId?,
    val originalDestination: Zone,
    val instead: String,
    val declinedDestination: Zone = originalDestination,
    val event: Long = 0,
    /** The other replacement when both options keep the object on the battlefield. */
    val alternative: String? = null,
)

/**
 * What one action has learned about the optional replacements it meets — see [OptionalReplacements].
 * Empty between actions.
 *
 * @property answers The answers given so far for this action, each for one object (CR 400.7: a
 *   card that moves becomes a new object, so a later event asks again).
 * @property libraryOrders The owners' orders for simultaneous arrivals on top of their library.
 * @property unasked The question the latest run must ask next: its first event's, and within that
 *   event the first in APNAP order (CR 616.1, simultaneous choices).
 * @property acceptedToLibraryTop Cards the latest run put on top of their owner's library through
 *   an accepted optional replacement, in arrival order.
 */
@Serializable
data class ReplacementChoices(
    val answers: List<OptionalReplacementAnswer> = emptyList(),
    val libraryOrders: List<LibraryTopOrder> = emptyList(),
    val unasked: OptionalReplacementQuestion? = null,
    val acceptedToLibraryTop: List<LibraryTopArrival> = emptyList(),
) {
    val isEmpty: Boolean
        get() = answers.isEmpty() && libraryOrders.isEmpty() && unasked == null && acceptedToLibraryTop.isEmpty()

    fun answerFor(ref: ObjectRef, instead: String): Boolean? =
        answers.lastOrNull { it.objectRef == ref && it.instead == instead }?.accept

    companion object {
        val NONE = ReplacementChoices()
    }
}

/**
 * Optional replacement effects — "if this permanent would be put into a graveyard, you may put it
 * on top of its owner's library instead" (Pulmonic Sliver).
 *
 * The answer is due as the event would happen, and the event can happen anywhere a permanent
 * leaves the battlefield: inside a resolving spell, as a cost is paid, in a state-based action,
 * in combat damage. None of those movers can stop half-way through a zone change for a question.
 * The action is a pure function of the state it starts from (its randomness included), so instead
 * of pausing the mover, the [com.wingedsheep.engine.core.ActionProcessor] runs the action, and if
 * the run met an optional replacement it had no answer for, it throws the run away, asks the
 * question on the state the action started from, and replays the action with the answer recorded.
 * Each further unanswered question costs one more rewind; a replay that meets no new question is
 * the action's real result. The players never see a discarded run.
 *
 * A run with no answer reads the replacement as declined, so it still finishes (and then asks).
 * Code that executes effects outside the processor (an AI's static estimate) therefore sees the
 * declined branch, and never a question.
 *
 * Several cards one owner put on top of their library in one simultaneous event are ordered by
 * that owner (they don't reveal the order): the run that found them is rewound once more for the
 * order, and the replay places each card below the ones the owner put above it. Cards from
 * separate events of one action just stack in the order they arrived.
 */
object OptionalReplacements {

    /** [state] without anything a run that never reached the processor's end left behind. */
    fun begin(state: GameState): GameState {
        val choices = state.replacementChoices
        if (choices.unasked == null && choices.acceptedToLibraryTop.isEmpty()) return state
        return state.copy(replacementChoices = choices.copy(unasked = null, acceptedToLibraryTop = emptyList()))
    }

    /** [result] with the action's choices dropped: the action is over, and its answers with it. */
    fun finish(result: ExecutionResult): ExecutionResult =
        if (result.state.replacementChoices.isEmpty) result
        else result.copy(state = result.state.copy(replacementChoices = ReplacementChoices.NONE))

    /** Whether [action] answers a question asked by [ask]. */
    fun answersReplay(state: GameState, action: GameAction): Boolean =
        action is SubmitDecision && (state.peekContinuation() as? Suspension)?.answer.let {
            it is OptionalReplacementReplay || it is OptionalReplacementOrderReplay
        }

    /**
     * Record [action]'s answer and return the state the original action started from, with the
     * answer in it, together with that action and the answer's log event.
     */
    fun resume(state: GameState, action: SubmitDecision): Triple<GameState, GameAction, GameEvent> {
        val suspension = state.peekContinuation() as Suspension
        val popped = state.copy(continuationStack = state.continuationStack.dropLast(1))
        val choices = popped.replacementChoices
        return when (val answer = suspension.answer) {
            is OptionalReplacementReplay -> {
                val accept = (action.response as YesNoResponse).choice
                val event = DecisionSubmittedEvent(
                    suspension.question.id, action.playerId,
                    description = "(${suspension.question.context.sourceName ?: "Replacement"}) " +
                        if (accept) (suspension.question as YesNoDecision).yesText else (suspension.question as YesNoDecision).noText
                )
                Triple(popped.copy(replacementChoices = choices.copy(
                    answers = choices.answers + OptionalReplacementAnswer(answer.objectRef, answer.instead, accept)
                )), answer.action, event)
            }
            is OptionalReplacementOrderReplay -> {
                val order = (action.response as OrderedResponse).orderedObjects
                // The order stays hidden: the log only says it was chosen.
                val event = DecisionSubmittedEvent(suspension.question.id, action.playerId, description = null)
                Triple(popped.copy(replacementChoices = choices.copy(
                    libraryOrders = choices.libraryOrders + LibraryTopOrder(answer.ownerId, order)
                )), answer.action, event)
            }
            else -> error("Not an optional replacement question: $answer")
        }
    }

    /**
     * The question [executed] (a run of [action] from [start]) still needs answered before it can
     * stand, asked on [start]; null when the run is the action's real result.
     */
    fun question(start: GameState, action: GameAction, executed: ExecutionResult): ExecutionResult? {
        if (executed.outcome is Outcome.Rejected) return null
        val choices = executed.state.replacementChoices
        choices.unasked?.let { return askYesNo(start, action, it) }
        if (choices.acceptedToLibraryTop.size < 2) return null
        val seen = executed.state
        val unordered = choices.acceptedToLibraryTop
            .filter { it.entityId in seen.getLibrary(ownerOf(seen, it.entityId) ?: return@filter false) }
            .groupBy({ ownerOf(seen, it.entityId)!! to it.event }, { it.entityId })
            .filter { (key, cards) ->
                cards.size > 1 && !GraveyardOrdering.allSameCard(seen, cards) &&
                    choices.libraryOrders.none { it.ownerId == key.first && it.topFirst.containsAll(cards) }
            }
        val (key, cards) = unordered.entries.firstOrNull() ?: return null
        return askOrder(start, action, key.first, cards, seen)
    }

    /**
     * Where an accepted optional replacement puts [entityId] in its owner's library: below every
     * card its owner ordered above it that is already there, else on top.
     */
    fun libraryPlacement(state: GameState, entityId: EntityId): LibraryPlacement {
        val owner = ownerOf(state, entityId) ?: return LibraryPlacement.Top
        val order = state.replacementChoices.libraryOrders
            .firstOrNull { it.ownerId == owner && entityId in it.topFirst }?.topFirst
            ?: return LibraryPlacement.Top
        val library = state.getLibrary(owner)
        val below = order.takeWhile { it != entityId }.maxOfOrNull { library.indexOf(it) } ?: -1
        return if (below < 0) LibraryPlacement.Top else LibraryPlacement.NthFromTop(below + 1)
    }

    /**
     * [state] with what the mover learned from [redirect] for [entityId]'s move, made in the
     * simultaneous event [event] (see [LibraryTopArrival]).
     */
    fun note(state: GameState, entityId: EntityId, redirect: ZoneChangeRedirectResult?, event: Long): GameState {
        if (redirect == null) return state
        val unasked = redirect.unaskedOptional?.copy(event = event)
        if (unasked == null && !redirect.acceptedOptional) return state
        val choices = state.replacementChoices
        return state.copy(replacementChoices = choices.copy(
            unasked = firstToAsk(state, choices.unasked, unasked),
            acceptedToLibraryTop = if (redirect.acceptedOptional && redirect.destinationZone == Zone.LIBRARY &&
                redirect.libraryPlacement !is LibraryPlacement.Bottom && redirect.libraryPlacement !is LibraryPlacement.Shuffled
            ) choices.acceptedToLibraryTop + LibraryTopArrival(entityId, event) else choices.acceptedToLibraryTop
        ))
    }

    /**
     * The earlier event's question; within one event, the one whose chooser comes first in APNAP
     * order (CR 616.1: players affected by simultaneous replacements choose in APNAP order).
     */
    private fun firstToAsk(
        state: GameState,
        current: OptionalReplacementQuestion?,
        met: OptionalReplacementQuestion?,
    ): OptionalReplacementQuestion? {
        if (current == null || met == null || met.event != current.event) return current ?: met
        val order = state.apnapOrder
        return if (order.indexOf(met.chooserId) in 0 until order.indexOf(current.chooserId)) met else current
    }

    /** The action will replay after the affected player chooses between these replacements. */
    internal fun ask(state: GameState, question: OptionalReplacementQuestion): GameState =
        state.copy(replacementChoices = state.replacementChoices.copy(
            unasked = firstToAsk(state, state.replacementChoices.unasked, question)
        ))

    private fun ownerOf(state: GameState, entityId: EntityId): EntityId? =
        state.getEntity(entityId)?.get<CardComponent>()?.ownerId

    private fun askYesNo(start: GameState, action: GameAction, q: OptionalReplacementQuestion): ExecutionResult {
        val name = start.getEntity(q.objectRef.entityId)?.get<CardComponent>()?.name ?: "This permanent"
        val sourceName = q.sourceId?.let { start.getEntity(it)?.get<CardComponent>()?.name }
        val would = when (q.originalDestination) {
            Zone.GRAVEYARD -> "be put into a graveyard"
            Zone.HAND, Zone.LIBRARY -> "be put into its owner's ${q.originalDestination.name.lowercase()}"
            else -> "be put into ${q.originalDestination.displayName}"
        }
        return suspend(start, { id ->
            YesNoDecision(
                id, q.chooserId, "$name would $would. ${q.instead.replaceFirstChar { it.uppercase() }} instead?",
                // A permanent's own ability ("if this permanent would …") is shown once, as the
                // card the question is about, not a second time as its source.
                DecisionContext(sourceId = q.sourceId?.takeIf { it != q.objectRef.entityId },
                    sourceName = sourceName, phase = DecisionPhase.RESOLUTION,
                    subjectEntityId = q.objectRef.entityId),
                yesText = q.instead.replaceFirstChar { it.uppercase() },
                noText = q.alternative ?: when (q.declinedDestination) {
                    Zone.GRAVEYARD -> "Put it into the graveyard"
                    Zone.EXILE -> "Exile it"
                    Zone.HAND, Zone.LIBRARY -> "Put it into its owner's ${q.declinedDestination.name.lowercase()}"
                    else -> "Decline"
                },
            )
        }, OptionalReplacementReplay(action, q.objectRef, q.instead))
    }

    private fun askOrder(start: GameState, action: GameAction, owner: EntityId, cards: List<EntityId>, seen: GameState): ExecutionResult =
        suspend(start, { id ->
            OrderObjectsDecision(
                id, owner, "Order the cards going on top of your library (top card first)",
                DecisionContext(phase = DecisionPhase.RESOLUTION), cards,
                cards.associateWith { cardId ->
                    val c = (start.getEntity(cardId) ?: seen.getEntity(cardId))?.get<CardComponent>()
                    SearchCardInfo(name = c?.name ?: "Card", manaCost = c?.manaCost?.toString() ?: "",
                        typeLine = c?.typeLine?.toString() ?: "", imageUri = c?.imageUri)
                },
                orderingTitle = "Order Library", firstLabel = "TOP OF LIBRARY", lastLabel = "DEEPER IN LIBRARY",
            )
        }, OptionalReplacementOrderReplay(action, owner, cards))

    /**
     * Put the question on top of [start]'s continuation stack. [start] may itself be waiting on a
     * question (the rewound action answered it); that question returns once this one is answered.
     */
    private fun suspend(
        start: GameState,
        question: (String) -> PendingDecision,
        answer: com.wingedsheep.engine.core.AnswerContinuation,
    ): ExecutionResult {
        val (id, allocated) = start.newRoutingId()
        val decision = question(id)
        val suspended = allocated.copy(continuationStack = allocated.continuationStack + Suspension(decision, answer))
        return ExecutionResult.propagatePause(
            suspended,
            listOf(DecisionRequestedEvent(id, decision.playerId,
                if (decision is YesNoDecision) "YES_NO" else "ORDER_OBJECTS", decision.prompt))
        )
    }
}
