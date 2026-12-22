package com.wingedsheep.engine.state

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

    override fun get(key: EntityId): ComponentContainer? {
        val at = positionOf(key)
        return if (at < 0) null else slots[at]!!.value
    }

    override fun containsKey(key: EntityId): Boolean = positionOf(key) >= 0

    /** This map with [id] mapped to [container]: in place when present, else added at the end. */
    fun with(id: EntityId, container: ComponentContainer): EntityMap {
        val at = positionOf(id)
        if (at >= 0) {
            val replaced = slots.copyOf()
            replaced[at] = entry(id, container)
            return EntityMap(ids, replaced, index)
        }
        val newIds = ids.copyOf(size + 1)
        val newSlots = slots.copyOf(size + 1)
        newIds[size] = id
        newSlots[size] = entry(id, container)
        val newIndex = if (index.size >= 2 * newIds.size) index.copyOf().also { insert(it, id, size) } else indexOf(newIds)
        return EntityMap(newIds, newSlots, newIndex)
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
        return EntityMap(newIds, newSlots, indexOf(newIds))
    }

    private fun positionOf(id: EntityId): Int {
        val mask = index.size - 1
        var slot = hash(id) and mask
        while (true) {
            val at = index[slot] - 1
            if (at < 0 || ids[at] == id) return at
            slot = (slot + 1) and mask
        }
    }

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

        private fun entry(id: EntityId, container: ComponentContainer): Map.Entry<EntityId, ComponentContainer> =
            java.util.AbstractMap.SimpleImmutableEntry(id, container)

        private fun hash(id: EntityId): Int = id.value.hashCode().let { it xor (it ushr 16) }

        /** An index over [ids], at most half full and with room to grow. */
        private fun indexOf(ids: Array<EntityId?>): IntArray {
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
