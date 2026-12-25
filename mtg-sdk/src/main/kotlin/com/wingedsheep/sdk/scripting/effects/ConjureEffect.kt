package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Creates real cards owned by the player, with persistent identities across zone changes. */
@SerialName("Conjure")
@Serializable
data class ConjureEffect(
    val cardName: String,
    val destination: Zone,
    val count: Int = 1,
    val attachedTo: EffectTarget? = null,
    val player: EffectTarget = EffectTarget.Controller,
) : Effect {
    init {
        require(count >= 1)
        require(destination in setOf(Zone.HAND, Zone.LIBRARY, Zone.BATTLEFIELD))
        require(attachedTo == null || destination == Zone.BATTLEFIELD)
    }

    override val description: String = buildString {
        append("Conjure ")
        if (count > 1) append("$count copies of ")
        append("$cardName into ${player.description}'s ${destination.name.lowercase()}")
        if (attachedTo != null) append(" attached to ${attachedTo.description}")
    }
}
