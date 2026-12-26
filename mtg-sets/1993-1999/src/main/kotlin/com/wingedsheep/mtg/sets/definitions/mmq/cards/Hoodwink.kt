package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Hoodwink = card("Hoodwink") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target artifact, enchantment, or land to its owner's hand."

    spell {
        val t = target(TargetFilter(GameObjectFilter.ArtifactOrEnchantment or GameObjectFilter.Land))
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Arnie Swekel"
        flavorText = "The youths of Rishada's marketplace are always ready for a quick footrace."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d505fbb-ec85-475b-a0e1-6670627ec017.jpg?1783945965"
    }
}
