package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.CastFromCollectionTargetsContinuation
import com.wingedsheep.engine.core.FinishFreeCastContinuation
import com.wingedsheep.engine.state.GameState

/**
 * Slip a [FinishFreeCastContinuation] beneath the questions of a synthesized cast that paused, so
 * the cast's outcome is settled however those questions end. Everything above [before]'s frames
 * belongs to the cast.
 */
internal fun GameState.withFreeCastFinish(before: GameState, cast: CastFromCollectionTargetsContinuation): GameState {
    val depth = before.continuationStack.size
    return copy(
        continuationStack = continuationStack.take(depth) + FinishFreeCastContinuation(cast) + continuationStack.drop(depth)
    )
}
