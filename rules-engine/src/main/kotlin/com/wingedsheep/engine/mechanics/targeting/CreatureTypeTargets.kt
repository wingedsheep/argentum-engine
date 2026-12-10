package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/**
 * The one reading of a target's creature types for the cross-target creature-type constraints
 * ([TargetObject.sameCreatureType], [TargetObject.noSharedCreatureType]) — shared by announcement
 * (`TargetValidator`), enumeration, targeting pauses and resolution so they can't drift.
 */
object CreatureTypeTargets {
    private val creatureTypes: Set<String> = Subtype.ALL_CREATURE_TYPES.toSet()

    /**
     * A permanent's *projected* creature subtypes (granted or changed types count, a changeling
     * already holds every one); a card in another zone its printed creature types, every one of
     * them for a changeling card (CR 702.73a). Empty for anything else.
     */
    fun typesOf(state: GameState, id: EntityId): Set<String> =
        if (id in state.getBattlefield()) {
            state.projectedState.getSubtypes(id).filterTo(mutableSetOf()) { it in creatureTypes }
        } else {
            state.getEntity(id)?.get<CardComponent>()?.let { card ->
                if (Keyword.CHANGELING in card.baseKeywords) creatureTypes
                else card.typeLine.subtypes.map { it.value }.filterTo(mutableSetOf()) { it in creatureTypes }
            } ?: emptySet()
        }

    /** "… that share no creature types": no two of [ids] hold a creature type in common. */
    fun shareNone(state: GameState, ids: List<EntityId>): Boolean {
        val seen = mutableSetOf<String>()
        return ids.all { id -> typesOf(state, id).all(seen::add) }
    }

    /** The requirement this applies to, or null when it has no `noSharedCreatureType` constraint. */
    fun noSharedOf(requirement: TargetRequirement): TargetObject? =
        DynamicTargetCount.objectOf(requirement)?.takeIf { it.noSharedCreatureType }

    /**
     * One exclusive pool per creature type held by two or more of [candidates] — at most one pick
     * from each — so the client and the AI can only build a set that shares no creature type. A
     * candidate may sit in several pools (a changeling sits in all of them); one with no creature
     * type sits in none and pairs with anything.
     */
    fun exclusiveGroups(state: GameState, candidates: List<EntityId>): List<List<EntityId>> {
        val byType = linkedMapOf<String, MutableList<EntityId>>()
        for (id in candidates) for (type in typesOf(state, id)) byType.getOrPut(type) { mutableListOf() } += id
        return byType.values.filter { it.size > 1 }.distinct()
    }

    /**
     * Whether [minimum] of [candidates] share no creature type with one another — when not, no
     * legal choice of targets exists (CR 601.2c) and the spell or ability can't be put on the stack.
     */
    fun canChoose(state: GameState, candidates: List<EntityId>, minimum: Int): Boolean {
        if (minimum < 2) return candidates.size >= minimum
        val types = candidates.map { typesOf(state, it) }.sortedBy { it.size }
        fun search(from: Int, used: Set<String>, picked: Int): Boolean {
            if (picked == minimum) return true
            for (i in from until types.size) {
                if (types.size - i < minimum - picked) return false
                if (types[i].none { it in used } && search(i + 1, used + types[i], picked + 1)) return true
            }
            return false
        }
        return search(0, emptySet(), 0)
    }
}
