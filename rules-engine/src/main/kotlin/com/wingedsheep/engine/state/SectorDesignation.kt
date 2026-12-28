package com.wingedsheep.engine.state

import com.wingedsheep.sdk.core.Sector
import kotlinx.serialization.Serializable

/** A designation belongs to just this visit to the battlefield (CR 702.158b). */
@Serializable
data class SectorDesignation(val permanent: ObjectRef, val sector: Sector)
