package com.wingedsheep.engine.state

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.components.identity.EmblemActivatedAbilityComponent
import com.wingedsheep.engine.state.components.identity.EmblemOwnedActivatedAbilityComponent
import com.wingedsheep.engine.state.components.identity.EmblemSourceComponent
import com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.model.EntityId

/**
 * The immutable map behind [GameState.entities], built for what the engine does to it most:
 * replacing one entity's components. Keys and their hash index are shared between versions, so
 * [with] on an entity already present copies a single array of references where a hash map would
 * copy every entry.
 *
 * Iterates in insertion order and keeps an entity's place when it is replaced, like the
 * [LinkedHashMap] a plain `map + pair` makes: game logic walks this map, so its order has to be
 * reproducible.
 */
internal class EntityMap private constructor(
    /** The first [size] slots hold the keys, in insertion order. */
    private val ids: Array<EntityId?>,
    /** The entry for each of [ids]. Kept as entries so walking the map allocates nothing per entity. */
    private val slots: Array<Map.Entry<EntityId, ComponentContainer>?>,
    /** Open-addressed hash index with a power-of-two length: position in [ids] plus one, 0 when free. */
    private val index: IntArray,
) : AbstractMap<EntityId, ComponentContainer>() {

    override val size: Int get() = ids.size

    override fun get(key: EntityId): ComponentContainer? = find(key)

    /** [get] for callers that know they have an [EntityMap]: no boxed key, unlike the [Map] method. */
    fun find(id: EntityId): ComponentContainer? {
        val at = positionOf(id)
        return if (at < 0) null else slots[at]!!.value
    }

    /**
     * The entities whose container [isEmblem], in map order. Kept across versions while no entity
     * becomes or stops being one, so a game looks for them once rather than in every state.
     */
    val emblems: List<EntityId>
        get() = knownEmblems ?: idsWhere { it.isEmblem() }.also { knownEmblems = it }

    @Volatile
    private var knownEmblems: List<EntityId>? = null

    /** The entities that are tokens, wherever they are, in map order. Kept across versions like [emblems]. */
    val tokens: List<EntityId>
        get() = knownTokens ?: idsWhere { it.has<TokenComponent>() }.also { knownTokens = it }

    @Volatile
    private var knownTokens: List<EntityId>? = null

    private inline fun idsWhere(matches: (ComponentContainer) -> Boolean): List<EntityId> =
        ids.indices.filter { matches(slots[it]!!.value) }.map { ids[it]!! }

    /**
     * The last projection made from these entities or from the ones they were derived from, for
     * [com.wingedsheep.engine.mechanics.layers.ProjectionReuse] to carry on from. Each new
     * projection replaces it, so versions never chain further back than one.
     */
    @Volatile
    var lastProjection: ProjectedState? = null

    /** What earlier versions found out about which component types are in use; see [anyHas]. */
    @Volatile
    private var typesInUse: TypesInUse = TypesInUse.UNKNOWN

    /**
     * Whether any entity has a component of [type]. The answer is kept across versions until an
     * entity that could change it gains or loses the type, so asking about a rare component costs
     * next to nothing where looking for it means reading the whole battlefield.
     */
    fun anyHas(type: Class<*>): Boolean {
        val known = typesInUse
        if (type in known.absent) return false
        if (type in known.present) return true
        val found = slots.any { it!!.value.components.containsKey(type) }
        typesInUse = if (found) known.copy(present = known.present + type) else known.copy(absent = known.absent + type)
        return found
    }

    /** Take over what [previous] knew, given that this map differs from it in one entity: [before] became [after]. */
    private fun succeeding(previous: EntityMap, before: ComponentContainer?, after: ComponentContainer?): EntityMap = apply {
        lastProjection = previous.lastProjection
        typesInUse = previous.typesInUse.after(before, after)
        if ((before != null && before.isEmblem()) == (after != null && after.isEmblem())) knownEmblems = previous.knownEmblems
        if ((before != null && before.has<TokenComponent>()) == (after != null && after.has<TokenComponent>())) knownTokens = previous.knownTokens
    }

    override fun containsKey(key: EntityId): Boolean = positionOf(key) >= 0

    /** This map with [id] mapped to [container]: in place when present, else added at the end. */
    fun with(id: EntityId, container: ComponentContainer): EntityMap {
        val at = positionOf(id)
        if (at >= 0) {
            val replaced = slots.copyOf()
            replaced[at] = entry(id, container)
            return EntityMap(ids, replaced, index).succeeding(this, slots[at]!!.value, container)
        }
        val newIds = ids.copyOf(size + 1)
        val newSlots = slots.copyOf(size + 1)
        newIds[size] = id
        newSlots[size] = entry(id, container)
        val newIndex = if (index.size >= 2 * newIds.size) index.copyOf().also { insert(it, id, size) } else indexOf(newIds)
        return EntityMap(newIds, newSlots, newIndex).succeeding(this, null, container)
    }

    /** This map without [id]; the other entities keep their order. */
    fun without(id: EntityId): EntityMap {
        val at = positionOf(id)
        if (at < 0) return this
        val newIds = arrayOfNulls<EntityId>(size - 1)
        val newSlots = arrayOfNulls<Map.Entry<EntityId, ComponentContainer>>(size - 1)
        ids.copyInto(newIds, 0, 0, at)
        ids.copyInto(newIds, at, at + 1, size)
        slots.copyInto(newSlots, 0, 0, at)
        slots.copyInto(newSlots, at, at + 1, size)
        return EntityMap(newIds, newSlots, indexOf(newIds)).succeeding(this, slots[at]!!.value, null)
    }

    /**
     * This map with [transform] applied to every entity, or this very map when it changes none. It
     * must return the container it was given when there's nothing to change.
     */
    fun mapContainers(transform: (EntityId, ComponentContainer) -> ComponentContainer): EntityMap {
        var changed: Array<Map.Entry<EntityId, ComponentContainer>?>? = null
        for (at in ids.indices) {
            val id = ids[at]!!
            val before = slots[at]!!.value
            val after = transform(id, before)
            if (after !== before) (changed ?: slots.copyOf().also { changed = it })[at] = entry(id, after)
        }
        return changed?.let { EntityMap(ids, it, index).also { next -> next.lastProjection = lastProjection } } ?: this
    }

    private fun positionOf(id: EntityId): Int = positionOf(id, ids, index)

    override val entries: Set<Map.Entry<EntityId, ComponentContainer>> get() = Entries()

    private inner class Entries : AbstractSet<Map.Entry<EntityId, ComponentContainer>>() {
        override val size: Int get() = ids.size
        override fun iterator() = object : Iterator<Map.Entry<EntityId, ComponentContainer>> {
            private var next = 0
            override fun hasNext(): Boolean = next < ids.size
            override fun next(): Map.Entry<EntityId, ComponentContainer> {
                if (next >= slots.size) throw NoSuchElementException()
                return slots[next++]!!
            }
        }
    }

    companion object {
        /** [map] as an [EntityMap], itself when it already is one. */
        fun of(map: Map<EntityId, ComponentContainer>): EntityMap {
            if (map is EntityMap) return map
            val ids = arrayOfNulls<EntityId>(map.size)
            val slots = arrayOfNulls<Map.Entry<EntityId, ComponentContainer>>(map.size)
            var at = 0
            for ((id, container) in map) {
                ids[at] = id
                slots[at++] = entry(id, container)
            }
            return EntityMap(ids, slots, indexOf(ids))
        }

        /** Whether this is an emblem: an entity in no zone that holds one of the emblem components. */
        private fun ComponentContainer.isEmblem(): Boolean =
            has<EmblemStaticAbilityComponent>() || has<EmblemActivatedAbilityComponent>() ||
                has<EmblemOwnedActivatedAbilityComponent>() || has<EmblemSourceComponent>()

        private fun entry(id: EntityId, container: ComponentContainer): Map.Entry<EntityId, ComponentContainer> =
            java.util.AbstractMap.SimpleImmutableEntry(id, container)

        private fun hash(id: EntityId): Int = id.value.hashCode().let { it xor (it ushr 16) }

        /** Where [id] is in [ids] according to their [index], or -1. */
        internal fun positionOf(id: EntityId, ids: Array<EntityId?>, index: IntArray): Int {
            val mask = index.size - 1
            var slot = hash(id) and mask
            while (true) {
                val at = index[slot] - 1
                if (at < 0 || ids[at]!!.value == id.value) return at
                slot = (slot + 1) and mask
            }
        }

        /** An index over [ids], at most half full and with room to grow. */
        internal fun indexOf(ids: Array<EntityId?>): IntArray {
            val index = IntArray(Integer.highestOneBit(maxOf(ids.size, 4)) * 4)
            for (at in ids.indices) insert(index, ids[at]!!, at)
            return index
        }

        private fun insert(index: IntArray, id: EntityId, at: Int) {
            val mask = index.size - 1
            var slot = hash(id) and mask
            while (index[slot] != 0) slot = (slot + 1) and mask
            index[slot] = at + 1
        }
    }
}

/**
 * Component types some entity is known to have ([present]) and types known to be on none
 * ([absent]). A type in neither hasn't been asked about, or its last answer may no longer hold.
 */
private class TypesInUse(val present: Array<Class<*>>, val absent: Array<Class<*>>) {
    fun copy(present: Array<Class<*>> = this.present, absent: Array<Class<*>> = this.absent) = TypesInUse(present, absent)

    /** What still holds once one entity's components went from [before] to [after]. */
    fun after(before: ComponentContainer?, after: ComponentContainer?): TypesInUse {
        val had = before?.components ?: ComponentMap.EMPTY
        val has = after?.components ?: ComponentMap.EMPTY
        if (had.sameTypes(has)) return this
        val outdated = { type: Class<*> -> had.containsKey(type) && !has.containsKey(type) }
        val gained = absent.any { has.containsKey(it) }
        val lost = present.any(outdated)
        if (!gained && !lost) return this
        return TypesInUse(
            present = if (lost) present.filterNot(outdated).toTypedArray() else present,
            absent = if (gained) absent.filterNot { has.containsKey(it) }.toTypedArray() else absent,
        )
    }

    companion object {
        val UNKNOWN = TypesInUse(emptyArray(), emptyArray())
    }
}
