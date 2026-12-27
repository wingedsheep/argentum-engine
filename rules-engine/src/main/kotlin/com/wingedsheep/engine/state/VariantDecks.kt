package com.wingedsheep.engine.state

import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/** Ordered hidden decks are server-only. Turning a card up creates a fresh command-zone object. */
@Serializable
data class VariantDecks(
    val planarDeck: List<String> = emptyList(),
    val schemeDeck: List<String> = emptyList(),
    val archenemy: EntityId? = null,
    val planes: List<EntityId> = emptyList(),
    val schemes: List<EntityId> = emptyList(),
    val rolls: Int = 0,
    val blanksAreChaos: Boolean = false,
    val replaceRollWalkUntil: EntityId? = null,
    /** Replacements waiting for the next scheme. Each turns one scheme set in motion into three. */
    val pendingSchemeTriples: Int = 0,
) {
    val faceUp: List<EntityId> get() = planes + schemes
}
