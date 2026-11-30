package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Celestial Purge
 * {1}{W}
 * Instant
 * Exile target black or red permanent.
 */
val CelestialPurge = card("Celestial Purge") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target black or red permanent."

    spell {
        val target = target(TargetFilter(GameObjectFilter.Permanent.withAnyColor(Color.BLACK, Color.RED)))
        effect = Effects.Exile(target)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "David Palumbo"
        flavorText = "\"This new chaos confounds us. We must fling it into our winds, our storms. These we can control.\"\n—Bezzit Plar, Esper stormcaller"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31c404e8-1241-4675-b259-fbbf1dba15c4.jpg"
    }
}
