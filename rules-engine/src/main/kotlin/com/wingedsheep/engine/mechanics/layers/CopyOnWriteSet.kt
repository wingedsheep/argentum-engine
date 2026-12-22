package com.wingedsheep.engine.mechanics.layers

/**
 * A mutable set that shares its contents until the first change.
 *
 * Projection starts every permanent from its printed characteristics and most permanents keep most
 * of them, so the layers work on these instead of copying each set up front: [freeze] hands the
 * contents out without copying, and a later change copies them first. Iteration order is insertion
 * order, as long as the set it starts from has one.
 *
 * Not thread-safe: one projection owns it. What [freeze] returned never changes and may be shared.
 */
internal class CopyOnWriteSet<E>(private var contents: Set<E> = emptySet()) : AbstractMutableSet<E>() {
    /** Non-null exactly while [contents] is a private copy nobody else has seen. */
    private var own: LinkedHashSet<E>? = null

    private fun writable(): LinkedHashSet<E> = own ?: LinkedHashSet(contents).also {
        own = it
        contents = it
    }

    /** The current contents as an immutable snapshot. */
    fun freeze(): Set<E> {
        own = null
        return contents
    }

    override val size: Int get() = contents.size
    override fun isEmpty(): Boolean = contents.isEmpty()
    override fun contains(element: E): Boolean = contents.contains(element)
    override fun add(element: E): Boolean = !contents.contains(element) && writable().add(element)
    override fun remove(element: E): Boolean = contents.contains(element) && writable().remove(element)
    override fun clear() {
        own = null
        contents = emptySet()
    }

    override fun iterator(): MutableIterator<E> {
        val source = own
        val walk = (source ?: contents).iterator()
        return object : MutableIterator<E> {
            private var last: E? = null
            override fun hasNext(): Boolean = walk.hasNext()
            override fun next(): E = walk.next().also { last = it }

            @Suppress("UNCHECKED_CAST")
            override fun remove() {
                // A shared set is left alone: the walk goes on over it while the copy loses the element.
                if (source != null && source === own) (walk as MutableIterator<E>).remove()
                else this@CopyOnWriteSet.remove(last as E)
            }
        }
    }
}
