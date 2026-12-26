package com.wingedsheep.engine.state

import com.wingedsheep.sdk.scripting.predicates.CombatDeed
import kotlinx.serialization.Serializable

/** The [deeds] one battlefield visit, [objectRef], has done in combat. */
@Serializable
data class CombatDeeds(val objectRef: ObjectRef, val deeds: Set<CombatDeed>)
