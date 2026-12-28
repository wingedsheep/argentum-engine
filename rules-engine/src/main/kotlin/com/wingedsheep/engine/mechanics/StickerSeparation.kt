package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.continuations.exposeCollectionsToNextFrame
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.StickersComponent
import com.wingedsheep.sdk.model.EntityId

/** CR 123.5a–c. Each physical sticker is present on exactly one object throughout
 * melding, merging, and choosing which separated object it stays with. */
internal object StickerSeparation {
    fun combine(state: GameState, host: EntityId, partner: EntityId): GameState {
        val extra = state.getEntity(partner)?.get<StickersComponent>() ?: return state
        val existing = state.getEntity(host)?.get<StickersComponent>()?.placed.orEmpty()
        val combined = StickersComponent((existing + extra.placed).sortedBy { it.timestamp })
        return state.updateEntity(partner) { it.without<StickersComponent>() }.updateEntity(host) { it.with(combined) }
    }

    fun mark(state: GameState, host: EntityId, partners: List<EntityId>): GameState {
        val stickers = state.getEntity(host)?.get<StickersComponent>() ?: return state
        return state.updateEntity(host) { it.with(stickers.copy(pendingParts = listOf(host) + partners)) }
    }

    fun ask(result: EffectResult, sourceId: EntityId?): EffectResult? {
        for (move in result.events) {
            if (move !is ZoneChangeEvent || !move.isBattlefieldDeparture || move.lastKnown?.stickers.isNullOrEmpty()) continue
            val parts = result.state.getEntity(move.entityId)?.get<StickersComponent>()?.pendingParts.orEmpty()
            if (parts.isEmpty()) continue
            val state = exposeCollectionsToNextFrame(result.state, result.updatedCollections, result.updatedStoredNumbers,
                result.updatedChosenValues, result.updatedSubtypeGroups, result.updatedSacrificedPermanents, result.updatedDepartedPermanents)
            val paused = state.suspendForDecision(
                { id -> SelectCardsDecision(
                    id, move.ownerId, "Choose which part keeps the stickers",
                    DecisionContext(sourceId = sourceId, phase = DecisionPhase.RESOLUTION),
                    parts, minSelections = 1, maxSelections = 1
                ) },
                RetainStickersContinuation(move.entityId, result.events, sourceId)
            )
            return result.copy(state = paused.state, events = paused.events, outcome = paused.outcome)
        }
        return null
    }

    fun retain(state: GameState, host: EntityId, chosen: EntityId?): GameState? {
        val stickers = state.getEntity(host)?.get<StickersComponent>() ?: return null
        if (chosen == null || chosen !in stickers.pendingParts) return null
        return if (host == chosen) state.updateEntity(host) { it.with(stickers.copy(pendingParts = emptyList())) }
            else combine(state, chosen, host)
    }
}
