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

/** A player's answer to an optional replacement ("you may … instead") for one object. */
@Serializable
data class OptionalReplacementAnswer(val objectRef: ObjectRef, val accept: Boolean)

/**
 * The order, top card first, in which [ownerId] puts the cards they chose to send to the top of
 * their library with optional replacements during one action (Pulmonic Sliver's ruling: the
 * player chooses the order and doesn't reveal it).
 */
@Serializable
data class LibraryTopOrder(val ownerId: EntityId, val topFirst: List<EntityId>)

/**
 * An optional replacement a run of an action met with no answer recorded: [chooserId] must say
 * whether [objectRef], about to move to [originalDestination], goes where [instead] says.
 */
@Serializable
data class OptionalReplacementQuestion(
    val objectRef: ObjectRef,
    val chooserId: EntityId,
    val sourceId: EntityId?,
    val originalDestination: Zone,
    val instead: String,
)

/**
 * What one action has learned about the optional replacements it meets — see [OptionalReplacements].
 * Empty between actions.
 *
 * @property answers The answers given so far for this action, each for one object (CR 400.7: a
 *   card that moves becomes a new object, so a later event asks again).
 * @property libraryOrders The owners' orders for simultaneous arrivals on top of their library.
 * @property unasked The first question the latest run met without an answer.
 * @property acceptedToLibraryTop Cards the latest run put on top of their owner's library through
 *   an accepted optional replacement, in arrival order.
 */
@Serializable
data class ReplacementChoices(
    val answers: List<OptionalReplacementAnswer> = emptyList(),
    val libraryOrders: List<LibraryTopOrder> = emptyList(),
    val unasked: OptionalReplacementQuestion? = null,
    val acceptedToLibraryTop: List<EntityId> = emptyList(),
) {
    val isEmpty: Boolean
        get() = answers.isEmpty() && libraryOrders.isEmpty() && unasked == null && acceptedToLibraryTop.isEmpty()

    fun answerFor(ref: ObjectRef): Boolean? = answers.lastOrNull { it.objectRef == ref }?.accept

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
 * Several cards one owner put on top of their library in one action are ordered by that owner
 * (they don't reveal the order): the run that found them is rewound once more for the order, and
 * the replay places each card below the ones the owner put above it.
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
                    answers = choices.answers + OptionalReplacementAnswer(answer.objectRef, accept)
                )), answer.action, event)
            }
            is OptionalReplacementOrderReplay -> {
                val order = (action.response as OrderedResponse).orderedObjects
                // The order stays hidden: the log only says it was chosen.
                val event = DecisionSubmittedEvent(suspension.question.id, action.playerId, description = null)
                Triple(popped.copy(replacementChoices = choices.copy(
                    libraryOrders = choices.libraryOrders.filter { it.ownerId != answer.ownerId } +
                        LibraryTopOrder(answer.ownerId, order)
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
        val unordered = choices.acceptedToLibraryTop
            .filter { it in executed.state.getLibrary(ownerOf(executed.state, it) ?: return@filter false) }
            .groupBy { ownerOf(executed.state, it)!! }
            .filterValues { cards -> cards.size > 1 && !GraveyardOrdering.allSameCard(executed.state, cards) }
            .filter { (owner, cards) ->
                val order = choices.libraryOrders.firstOrNull { it.ownerId == owner }?.topFirst.orEmpty()
                !order.containsAll(cards)
            }
        val (owner, cards) = unordered.entries.firstOrNull() ?: return null
        return askOrder(start, action, owner, cards, executed.state)
    }

    /**
     * Where an accepted optional replacement puts [entityId] in its owner's library: below every
     * card its owner ordered above it that is already there, else on top.
     */
    fun libraryPlacement(state: GameState, entityId: EntityId): LibraryPlacement {
        val owner = ownerOf(state, entityId) ?: return LibraryPlacement.Top
        val order = state.replacementChoices.libraryOrders.firstOrNull { it.ownerId == owner }?.topFirst
            ?: return LibraryPlacement.Top
        if (entityId !in order) return LibraryPlacement.Top
        val library = state.getLibrary(owner)
        val below = order.takeWhile { it != entityId }.maxOfOrNull { library.indexOf(it) } ?: -1
        return if (below < 0) LibraryPlacement.Top else LibraryPlacement.NthFromTop(below + 1)
    }

    /** [state] with what the mover learned from [redirect] for [entityId]'s move. */
    fun note(state: GameState, entityId: EntityId, redirect: ZoneChangeRedirectResult?): GameState {
        if (redirect == null) return state
        val unasked = redirect.unaskedOptional
        if (unasked == null && !redirect.acceptedOptional) return state
        val choices = state.replacementChoices
        return state.copy(replacementChoices = choices.copy(
            unasked = choices.unasked ?: unasked,
            acceptedToLibraryTop = if (redirect.acceptedOptional && redirect.destinationZone == Zone.LIBRARY &&
                redirect.libraryPlacement !is LibraryPlacement.Bottom && redirect.libraryPlacement !is LibraryPlacement.Shuffled
            ) choices.acceptedToLibraryTop + entityId else choices.acceptedToLibraryTop
        ))
    }

    private fun ownerOf(state: GameState, entityId: EntityId): EntityId? =
        state.getEntity(entityId)?.get<CardComponent>()?.ownerId

    private fun askYesNo(start: GameState, action: GameAction, q: OptionalReplacementQuestion): ExecutionResult {
        val name = start.getEntity(q.objectRef.entityId)?.get<CardComponent>()?.name ?: "This permanent"
        val sourceName = q.sourceId?.let { start.getEntity(it)?.get<CardComponent>()?.name }
        val would = when (q.originalDestination) {
            Zone.GRAVEYARD -> "be put into a graveyard"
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
                noText = if (q.originalDestination == Zone.GRAVEYARD) "Put it into the graveyard" else "Decline",
            )
        }, OptionalReplacementReplay(action, q.objectRef))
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
