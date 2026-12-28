package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.state.components.stack.isFaceDownObject
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.roomDoors
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent

/**
 * The names an object has, and whether two objects share one (CR 201.2a).
 *
 * A name string stands for a *set* of names: a split card is "Wax // Wane" and has both (CR 709.4a),
 * any other name is a set of one. That lets every captured name — a snapshot, a cast record, a
 * name stored in a pipeline — carry all of an object's names without a second field.
 */
object ObjectNames {
    private const val SEPARATOR = " // "

    /** The names [name] stands for; none when it is blank or missing. */
    fun each(name: String?): List<String> = when {
        name.isNullOrBlank() -> emptyList()
        SEPARATOR in name -> name.split(SEPARATOR).map { it.trim() }
        else -> listOf(name)
    }

    /** True when the two have at least one name in common. A nameless side shares none (CR 201.2a). */
    fun share(first: String?, second: String?): Boolean {
        if (first.isNullOrBlank() || second.isNullOrBlank()) return false
        if (first.equals(second, ignoreCase = true)) return true
        if (SEPARATOR !in first && SEPARATOR !in second) return false
        val others = each(second)
        return each(first).any { name -> others.any { it.equals(name, ignoreCase = true) } }
    }

    /**
     * The name (or joined names) the object has right now, null when it has none:
     * - face down, as a permanent, a card or a spell — nameless (CR 708.2a);
     * - a spell cast as one half of a split card, an Adventure or the like — only that face's name
     *   (CR 709.3b, 716.3b); a fused spell has both halves' (CR 702.102b);
     * - a Room permanent — its unlocked halves' names (CR 709.5). Off the battlefield a Room card has
     *   both (CR 709.4a); its doors outlast the move, the controller component doesn't;
     * - anything else — [projectedName] when a continuous effect renamed it, else the card's own.
     */
    fun of(container: ComponentContainer, projectedName: String? = null): String? {
        val stickers = container.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()
        if (stickers != null) {
            // The battlefield projection already inserted these words at their own timestamps.
            return projectedName ?: stickers.nameOf(unstickered(container))
        }
        return unstickered(container, projectedName)
    }

    internal fun unstickered(container: ComponentContainer, projectedName: String? = null): String? {
        val card = container.get<CardComponent>() ?: return null
        val spell = container.get<SpellOnStackComponent>()
        if (container.isFaceDownObject) return null
        spell?.faceName?.let { return it }
        projectedName?.takeIf { it.isNotBlank() && it != card.name }?.let { return it }
        val doors = container.roomDoors?.takeIf { container.has<ControllerComponent>() }
            ?: return card.name.takeIf { it.isNotBlank() }
        return doors.unlockedFaces.joinToString(SEPARATOR) { it.name }.takeIf { it.isNotBlank() }
    }
}
