package com.wingedsheep.engine.state

import com.wingedsheep.engine.state.components.player.MulliganStateComponent
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

/**
 * Reads games persisted while [MulliganStateComponent.freeMulligans] was a `freeMulligan` flag for the
 * multiplayer first mulligan (CR 103.5c). Dropping the flag would charge a player who already used it
 * for that mulligan, leaving their opening hand unsettled for the rest of the restored game.
 */
internal object FreeMulligansLift {
    private val COMPONENT = MulliganStateComponent::class.java.name

    fun lift(element: JsonElement): JsonElement {
        val state = element as? JsonObject ?: return element
        val entities = state["entities"] as? JsonObject ?: return state
        var changed = false
        val lifted = entities.mapValues { (_, container) ->
            val components = container as? JsonObject ?: return@mapValues container
            val component = components[COMPONENT] as? JsonObject ?: return@mapValues components
            val free = (component["freeMulligan"] as? JsonPrimitive)?.booleanOrNull ?: return@mapValues components
            changed = true
            val current = component - "freeMulligan" + ("freeMulligans" to JsonPrimitive(if (free) 1 else 0))
            JsonObject(components + (COMPONENT to JsonObject(current)))
        }
        return if (changed) JsonObject(state + ("entities" to JsonObject(lifted))) else state
    }
}
