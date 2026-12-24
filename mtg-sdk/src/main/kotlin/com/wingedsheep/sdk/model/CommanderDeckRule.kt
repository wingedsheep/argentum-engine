package com.wingedsheep.sdk.model

import com.wingedsheep.sdk.core.Keyword
import kotlinx.serialization.Serializable

/** Exceptions supplied by a designated commander. Do not change its own color identity. */
@Serializable
data class CommanderDeckRule(
    val noMaximumSize: Boolean = false,
    val allowAllLands: Boolean = false,
    val allowBasicLands: Boolean = false,
    val unrestrictedCreatureType: String? = null,
    val unrestrictedSubtype: String? = null,
    val unrestrictedCreaturesFromManaValue: Int? = null,
    val allowArtifactCreatures: Boolean = false,
    val additionalInstantSorceryColors: Int = 0,
) {
    fun ignoresIdentity(card: CardDefinition): Boolean {
        val types = card.typeLine
        if (allowAllLands && types.isLand || allowBasicLands && types.isBasicLand) return true
        if (allowArtifactCreatures && types.isArtifactCreature) return true
        if (types.isCreature && unrestrictedCreaturesFromManaValue != null &&
            card.cmc >= unrestrictedCreaturesFromManaValue) return true
        if (types.subtypes.any { it.value == unrestrictedSubtype || it.value == unrestrictedCreatureType }) return true
        return unrestrictedCreatureType != null && Keyword.CHANGELING in card.keywords
    }
}
