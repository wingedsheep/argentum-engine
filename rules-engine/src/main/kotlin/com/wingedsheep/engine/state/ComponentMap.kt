package com.wingedsheep.engine.state

/**
 * The immutable map behind [ComponentContainer]: parallel arrays in insertion order, searched by
 * class identity.
 *
 * An entity has a handful of components and most questions about it are "does it have this rare
 * one?", so [find] first asks [present], a 64-bit summary of the keys, and usually answers "no"
 * without looking at them. Replacing a component copies one array and shares the keys.
 */
@PublishedApi
internal class ComponentMap private constructor(
    private val types: Array<Class<*>>,
    private val components: Array<Component>,
    /** The [bit] of every key; a clear bit proves a type absent, a set one may be a collision. */
    private val present: Long,
) : AbstractMap<Class<*>, Component>() {

    override val size: Int get() = types.size

    fun find(type: Class<*>): Component? {
        if (present and bit(type) == 0L) return null
        val at = positionOf(type)
        return if (at < 0) null else components[at]
    }

    override fun get(key: Class<*>): Component? = find(key)

    override fun containsKey(key: Class<*>): Boolean = present and bit(key) != 0L && positionOf(key) >= 0

    /** This map with [type] mapped to [component]: in place when present, else added at the end. */
    fun with(type: Class<*>, component: Component): ComponentMap {
        val at = positionOf(type)
        if (at >= 0) {
            val replaced = components.clone()
            replaced[at] = component
            return ComponentMap(types, replaced, present)
        }
        return ComponentMap(types + type, components + component, present or bit(type))
    }

    /** This map without [type]; the other components keep their order. */
    fun without(type: Class<*>): ComponentMap {
        val at = positionOf(type)
        if (at < 0) return this
        if (size == 1) return EMPTY
        val keptTypes = Array(size - 1) { types[if (it < at) it else it + 1] }
        return ComponentMap(
            keptTypes,
            Array(size - 1) { components[if (it < at) it else it + 1] },
            summaryOf(keptTypes),
        )
    }

    /** Whether this and [other] hold the very same components, disregarding those of the [ignored] types. */
    fun sameExcept(other: ComponentMap, ignored: Set<Class<*>>): Boolean =
        holdsAllOf(other, ignored) && (types === other.types || other.holdsAllOf(this, ignored))

    /** Whether this is known to have the same keys as [other]: true after replacing a component, never wrongly true. */
    fun sameTypes(other: ComponentMap): Boolean = types === other.types

    private fun holdsAllOf(other: ComponentMap, ignored: Set<Class<*>>): Boolean {
        for (at in other.types.indices) {
            val type = other.types[at]
            val here = if (at < types.size && types[at] === type) components[at] else find(type)
            if (here !== other.components[at] && type !in ignored) return false
        }
        return true
    }

    private fun positionOf(type: Class<*>): Int {
        for (at in types.indices) if (types[at] === type) return at
        return -1
    }

    override val values: Collection<Component> get() = components.asList()

    override val entries: Set<Map.Entry<Class<*>, Component>> get() = Entries()

    private inner class Entries : AbstractSet<Map.Entry<Class<*>, Component>>() {
        override val size: Int get() = types.size
        override fun iterator() = object : Iterator<Map.Entry<Class<*>, Component>> {
            private var next = 0
            override fun hasNext(): Boolean = next < types.size
            override fun next(): Map.Entry<Class<*>, Component> {
                if (next >= types.size) throw NoSuchElementException()
                val at = next++
                return java.util.AbstractMap.SimpleImmutableEntry(types[at], components[at])
            }
        }
    }

    companion object {
        val EMPTY = ComponentMap(emptyArray(), emptyArray(), 0L)

        /** [map] as a [ComponentMap], itself when it already is one. */
        fun of(map: Map<Class<*>, Component>): ComponentMap {
            if (map is ComponentMap) return map
            if (map.isEmpty()) return EMPTY
            val types = map.keys.toTypedArray()
            return ComponentMap(types, map.values.toTypedArray(), summaryOf(types))
        }

        private fun bit(type: Class<*>): Long = 1L shl type.hashCode()

        private fun summaryOf(types: Array<Class<*>>): Long = types.fold(0L) { bits, type -> bits or bit(type) }
    }
}
