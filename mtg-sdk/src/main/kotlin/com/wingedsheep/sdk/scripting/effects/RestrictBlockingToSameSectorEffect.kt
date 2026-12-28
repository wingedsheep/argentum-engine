package com.wingedsheep.sdk.scripting.effects

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A rule of combat, checked when blockers are declared, including for later arrivals. */
@Serializable
@SerialName("RestrictBlockingToSameSector")
data object RestrictBlockingToSameSectorEffect : Effect {
    override val description: String = "Creatures in each sector can be blocked this turn only by creatures in the same sector"
}
