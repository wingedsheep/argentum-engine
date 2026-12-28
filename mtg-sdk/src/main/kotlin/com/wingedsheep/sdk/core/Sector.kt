package com.wingedsheep.sdk.core

import kotlinx.serialization.Serializable

/** The three sector designations of space sculptor (CR 702.158). */
@Serializable
enum class Sector(val label: String) {
    ALPHA("Alpha"),
    BETA("Beta"),
    GAMMA("Gamma")
}
