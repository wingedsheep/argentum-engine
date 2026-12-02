package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.MayLookAtInExileComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * Shuffles a pile so nothing about a face-down card says where it went in: each card that is face
 * down outside the library is re-identified, and the pile's cards are dealt in the shuffled order
 * into the zone slots they occupy and into the linked exile piles that hold them. A look at a
 * face-down exiled card ends here (CR 406.3).
 */
internal object FaceDownPileShuffle {

    /** [pile] is the shuffled pile under its new ids; [rewritten] the stored collections that named an old id. */
    class Result(val state: GameState, val pile: List<EntityId>, val rewritten: Map<String, List<EntityId>>)

    /** A library keeps its own order; permanents and spells keep their places (and their ids). */
    private val UNSHUFFLED_ZONES = setOf(Zone.LIBRARY, Zone.BATTLEFIELD, Zone.STACK)

    fun shuffle(state: GameState, pile: List<EntityId>, stored: Map<String, List<EntityId>>): Result {
        val (shuffled, afterShuffle) = state.nextRandom { shuffle(pile) }
        var current = afterShuffle
        val renamed = mutableMapOf<EntityId, EntityId>()
        val result = shuffled.map { cardId ->
            if (!isHiddenFaceDown(current, cardId)) return@map cardId
            val (newId, next) = current.reidentify(cardId)
            current = next.updateEntity(newId) {
                it.without<MayLookAtInExileComponent>().without<RevealedToComponent>()
            }
            if (newId != cardId) renamed[cardId] = newId
            newId
        }

        // Renaming keeps each card in its slot, so a pile left where it is (say, in exile) would still
        // line up old ids with new ones by position: deal the shuffled pile back into those slots.
        for ((zone, members) in result.groupBy { current.logicalZone(it) }) {
            if (zone == null || zone.zoneType in UNSHUFFLED_ZONES || members.size < 2) continue
            current = current.reorderZone(zone, dealInto(current.getZone(zone), members) ?: continue)
        }
        // A linked pile's order is the order its cards are taken in ("the top card of the pile you
        // exiled", Parallel Thoughts).
        for ((sourceId, source) in current.entities) {
            val linked = source.get<LinkedExileComponent>() ?: continue
            val members = result.filter { it in linked.exiledIds }
            if (members.size < 2) continue
            val dealt = dealInto(linked.exiledIds, members) ?: continue
            current = current.updateEntity(sourceId) { it.with(LinkedExileComponent(dealt)) }
        }

        // A card the shuffle hid is no longer one anybody looked at.
        val rewritten = if (renamed.isEmpty()) emptyMap() else stored
            .filterValues { ids -> ids.any { it in renamed } }
            .mapValues { (key, ids) ->
                if (key.startsWith(PipelineState.LOOKED_AT_PREFIX)) ids.filterNot { it in renamed }
                else ids.map { renamed[it] ?: it }
            }
        return Result(current, result, rewritten)
    }

    /** [contents] with the slots [members] occupy refilled in [members]' order; null unless each has one slot. */
    private fun dealInto(contents: List<EntityId>, members: List<EntityId>): List<EntityId>? {
        val slots = contents.indices.filter { contents[it] in members }
        if (slots.size != members.size) return null
        val dealt = contents.toMutableList()
        slots.forEachIndexed { i, slot -> dealt[slot] = members[i] }
        return dealt
    }

    fun isHiddenFaceDown(state: GameState, cardId: EntityId): Boolean {
        val zone = state.logicalZone(cardId)?.zoneType ?: return false
        return zone !in UNSHUFFLED_ZONES && state.getEntity(cardId)?.has<FaceDownComponent>() == true
    }
}
