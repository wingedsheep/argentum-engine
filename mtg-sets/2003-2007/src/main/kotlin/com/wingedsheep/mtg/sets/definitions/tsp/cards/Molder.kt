package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val Molder = card("Molder") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Destroy target artifact or enchantment with mana value X. It can't be regenerated. You gain X life."

    spell {
        val t = target(TargetFilter.ArtifactOrEnchantment.manaValueEqualsX())
        effect = Effects.Destroy(t, noRegenerate = true) then
            Effects.GainLife(DynamicAmount.XValue)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "206"
        artist = "Greg Hildebrandt"
        flavorText = "\"The forests have succumbed to ruin, but the spirit of Krosa remains alive and vital in these devouring spores.\"\n—Zyd, Kamahlite druid"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c0eb32c-89b1-40be-a77c-62c114a73ccc.jpg?1783943210"
    }
}
