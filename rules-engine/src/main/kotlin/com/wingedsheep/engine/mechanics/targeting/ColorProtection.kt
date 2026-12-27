package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.sdk.model.EntityId

/**
 * The colour axis of protection (CR 702.16a): "protection from <colour>", and the three qualities
 * read off how many colors the source has ([countQuality]) rather than which: colorless, monocolored
 * and multicolored.
 *
 * Protection from everything (CR 702.16j) is answered here too: it protects from each object whatever
 * its characteristics, so it matches first. It is its own ability, not a bundle of colours: a
 * creature that loses protection from black keeps all of it.
 *
 * Every protection read site (targeting, attach, blocking, damage) asks this one question so none of
 * the qualities can be forgotten at one of them.
 */
object ColorProtection {
    /** The quality name protection from colorless is keyed by: `PROTECTION_FROM_COLORLESS`. */
    const val COLORLESS = "COLORLESS"
    const val PROTECTION_FROM_COLORLESS = "PROTECTION_FROM_$COLORLESS"

    /** The quality name protection from monocolored is keyed by: `PROTECTION_FROM_MONOCOLORED`. */
    const val MONOCOLORED = "MONOCOLORED"
    const val PROTECTION_FROM_MONOCOLORED = "PROTECTION_FROM_$MONOCOLORED"

    /** The quality name protection from multicolored is keyed by: `PROTECTION_FROM_MULTICOLORED`. */
    const val MULTICOLORED = "MULTICOLORED"
    const val PROTECTION_FROM_MULTICOLORED = "PROTECTION_FROM_$MULTICOLORED"

    /** The quality name protection from everything is keyed by: `PROTECTION_FROM_EVERYTHING`. */
    const val EVERYTHING = "EVERYTHING"
    const val PROTECTION_FROM_EVERYTHING = "PROTECTION_FROM_$EVERYTHING"

    /**
     * The one quality an object with [colorNames] has by its number of colors: [COLORLESS] with none
     * (CR 105.2c), [MONOCOLORED] with exactly one (CR 105.2a), [MULTICOLORED] with two or more
     * (CR 105.2b).
     */
    fun countQuality(colorNames: Collection<String>): String = when (if (colorNames is Set) colorNames.size else colorNames.toSet().size) {
        0 -> COLORLESS
        1 -> MONOCOLORED
        else -> MULTICOLORED
    }

    /** The projected keyword protecting from the [countQuality] of an object with [colorNames]. */
    fun countKeyword(colorNames: Collection<String>): String = COUNT_KEYWORDS.getValue(countQuality(colorNames))

    private val COUNT_KEYWORDS =
        listOf(COLORLESS, MONOCOLORED, MULTICOLORED).associateWith { "PROTECTION_FROM_$it" }

    /**
     * The colour quality [protectedId] has protection from that a source with [sourceColorNames]
     * carries — [EVERYTHING] for any source at all, one of its colours, or its [countQuality] — or
     * null when protection doesn't apply. Callers pass colours only for a source they actually know:
     * an unknown source has no colours either, and must not read as colorless.
     */
    fun matchedQuality(projected: ProjectedState, protectedId: EntityId, sourceColorNames: Collection<String>): String? =
        if (projected.hasKeyword(protectedId, PROTECTION_FROM_EVERYTHING)) EVERYTHING
        else sourceColorNames.firstOrNull { projected.hasKeyword(protectedId, "PROTECTION_FROM_$it") }
            ?: countQuality(sourceColorNames).takeIf { projected.hasKeyword(protectedId, countKeyword(sourceColorNames)) }

    fun isProtected(projected: ProjectedState, protectedId: EntityId, sourceColorNames: Collection<String>): Boolean =
        matchedQuality(projected, protectedId, sourceColorNames) != null

    /** Display text for a matched quality: "red", "colorless", "everything". */
    fun describe(quality: String): String = quality.lowercase()
}
