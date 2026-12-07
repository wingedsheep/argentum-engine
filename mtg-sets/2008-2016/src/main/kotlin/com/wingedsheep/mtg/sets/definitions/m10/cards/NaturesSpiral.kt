package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.Effects

/**
 * Nature's Spiral
 * {1}{G}
 * Sorcery
 * Return target permanent card from your graveyard to your hand.
 */
val NaturesSpiral = card("Nature's Spiral") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Return target permanent card from your graveyard to your hand."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Companion.Permanent.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(
            target = t,
            destination = Zone.HAND
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "196"
        artist = "Terese Nielsen"
        flavorText = "Like nature, the fern spirals back on itself, eternally seeking its own center."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59f9d732-c112-4a80-8b28-a9f036e9b04a.jpg"
    }
}
