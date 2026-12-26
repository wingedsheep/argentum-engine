package com.wingedsheep.engine.core

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * The rest of a step in which no player receives priority, parked beneath a choice that one of the
 * step's turn-based actions asked: a "may not untap" choice in the untap step (CR 502.3). Once the
 * choice is answered, the auto-resumer advances the game out of that step, exactly as the unpaused
 * path does. The cleanup step's discard no longer parks one (the settle after the answer finishes
 * that step, see [com.wingedsheep.engine.state.components.player.CleanupCheckPendingComponent]); a
 * frame saved beneath one by an older build advances into another cleanup step, which finishes the
 * same way.
 */
@Serializable
data object AdvanceStepContinuation : AutomaticContinuation

/**
 * The rest of starting [activePlayerId]'s turn, parked beneath a choice asked by its untap step.
 * Once the untap step is over, "until your next turn" effects, goad designations, and effects
 * that last until that player's next untap step end, then the game advances to the upkeep step.
 * See `TurnManager.finishUntapStep`.
 */
@Serializable
data class FinishUntapStepContinuation(
    val activePlayerId: EntityId,
    val skippedUntapStep: Set<EntityId>,
    val pendingSkipsToConsume: Set<EntityId>,
) : AutomaticContinuation

/** Select the replacement for a team's untap: at most one pending skip is spent. */
@Serializable
data class UntapStepSkipChoiceContinuation(val pendingPlayers: List<EntityId>) : AnswerContinuation

/** Type choices are collected before the untap and before applying any numeric caps. */
@Serializable
data class UntapTypeChoice(
    val source: EntityId,
    val player: EntityId,
    val types: List<CardType>,
    val matching: List<EntityId>,
)

@Serializable
data class UntapTypeContinuation(
    val remaining: List<UntapTypeChoice>,
    val candidates: List<EntityId>,
    val untappingTeam: Set<EntityId>,
) : AnswerContinuation
