package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * "You may … instead": whether [objectRef] goes where [instead] says. Answered by
 * [ActionProcessor], which records the answer and replays [action] from the state it started from
 * ([com.wingedsheep.engine.replacement.OptionalReplacements]).
 */
@Serializable
data class OptionalReplacementReplay(
    val action: GameAction,
    val objectRef: ObjectRef,
    val instead: String,
) : AnswerContinuation

/**
 * [ownerId]'s order, top card first, for the [cards] they chose to put on top of their library
 * during [action]. Answered by [ActionProcessor], which replays [action] with the order recorded.
 */
@Serializable
data class OptionalReplacementOrderReplay(
    val action: GameAction,
    val ownerId: EntityId,
    val cards: List<EntityId>,
) : AnswerContinuation
