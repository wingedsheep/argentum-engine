package com.wingedsheep.engine.state

import com.wingedsheep.sdk.core.Zone
import kotlinx.serialization.Serializable

@Serializable
data class ZoneReturn(val source: ObjectRef, val movedObject: ObjectRef, val previousZone: Zone,
    /** Bounded by "until an opponent of this player becomes the monarch" instead of [source] (Palace Jailer). */
    val untilMonarchOpposes: com.wingedsheep.sdk.model.EntityId? = null)
