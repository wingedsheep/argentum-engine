package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/** CR 123.5c. The component cards have arrived, but their events wait for this decision. */
@Serializable
data class RetainStickersContinuation(
    val host: EntityId,
    val events: List<GameEvent>,
    val sourceId: EntityId?,
) : AnswerContinuation

/** The moves have happened; publish their events only after all owners order their new cards. */
@Serializable
data class GraveyardOrderContinuation(
    val ownerId: EntityId,
    val cards: List<EntityId>,
    val remaining: Map<EntityId, List<EntityId>>,
    val events: List<GameEvent>,
    val collections: Map<String, List<EntityId>> = emptyMap(),
    val numbers: Map<String, Int> = emptyMap(),
    val chosenValues: Map<String, String> = emptyMap(),
    val subtypeGroups: Map<String, List<Set<String>>> = emptyMap(),
    val sacrificed: List<EntitySnapshot> = emptyList(),
    /** The spell or ability whose moves these are, so a later owner's prompt names it too. */
    val sourceId: EntityId? = null,
    /** Permanents the paused move took off the battlefield, for the instructions after it. */
    val departed: List<EntitySnapshot> = emptyList(),
) : AnswerContinuation

/** The planar controller orders the revealed cards at the bottom of the planar deck, by prompt id. */
@Serializable
data class PlanarBottomOrderContinuation(val cards: Map<EntityId, String>) : AnswerContinuation
