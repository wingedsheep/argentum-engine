package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Rescue = card("Rescue") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target permanent you control to its owner's hand."

    spell {
        val t = target(TargetFilter.PermanentYouControl)
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Greg Staples"
        flavorText = "\"Urza, I've discovered more promising students than you and my husband have, combined. And I haven't lost a single one.\"\n—Rayne, Academy Chancellor"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63fc979e-7758-4310-9259-659e9ced2c7f.jpg?1783946076"
    }
}
