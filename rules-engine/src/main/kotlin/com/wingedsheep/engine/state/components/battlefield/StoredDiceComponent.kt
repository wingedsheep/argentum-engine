package com.wingedsheep.engine.state.components.battlefield

import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ObjectRef
import kotlinx.serialization.Serializable

@Serializable
data class StoredDie(val sides: Int, val value: Int)

/** Results belong to this battlefield object. A card that leaves and returns has a new reference. */
@Serializable
data class StoredDiceComponent(val source: ObjectRef, val results: List<StoredDie>) : Component
