package com.wingedsheep.engine.state

import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

/**
 * Reads games persisted while [ExtraTurnsComponent.pending] was a count of the extra turns that
 * hadn't begun yet; it is now one entry per turn, carrying that turn's riders. A count of N becomes
 * N rider-less turns — exactly right for those games, whose riders (a lose clause, Kang's power-up
 * lockout) were already applied when each turn was created.
 *
 * Those games, and later ones up to the extra-turn queue, also scheduled an extra turn by having
 * every other player skip a turn (`SkipNextTurnComponent.extraTurnBypasses`, counted in `turns`).
 * Those bypasses are taken back out, leaving the real skips.
 */
internal object ExtraTurnsPendingLift {
    private val COMPONENT = ExtraTurnsComponent::class.java.name
    private val SKIPS = SkipNextTurnComponent::class.java.name

    /** [components] with its scheduling bypasses taken out of its turn skips, or null if it had none. */
    private fun withoutBypasses(components: JsonObject): JsonObject? {
        val skips = components[SKIPS] as? JsonObject ?: return null
        val bypasses = (skips["extraTurnBypasses"] as? JsonPrimitive)?.intOrNull ?: return null
        val real = ((skips["turns"] as? JsonPrimitive)?.intOrNull ?: 1) - bypasses
        return JsonObject(if (real <= 0) components - SKIPS
            else components + (SKIPS to JsonObject(skips - "extraTurnBypasses" + ("turns" to JsonPrimitive(real)))))
    }

    fun lift(element: JsonElement): JsonElement {
        val state = element as? JsonObject ?: return element
        val entities = state["entities"] as? JsonObject ?: return state
        var changed = false
        val lifted = entities.mapValues { (_, container) ->
            val components = (container as? JsonObject ?: return@mapValues container)
                .let { withoutBypasses(it)?.also { changed = true } ?: it }
            val component = components[COMPONENT] as? JsonObject ?: return@mapValues components
            val count = (component["pending"] as? JsonPrimitive)?.intOrNull ?: return@mapValues components
            changed = true
            val turns = JsonArray(List(count.coerceAtLeast(0)) { JsonObject(emptyMap()) })
            JsonObject(components + (COMPONENT to JsonObject(component + ("pending" to turns))))
        }
        return if (changed) JsonObject(state + ("entities" to JsonObject(lifted))) else state
    }
}
