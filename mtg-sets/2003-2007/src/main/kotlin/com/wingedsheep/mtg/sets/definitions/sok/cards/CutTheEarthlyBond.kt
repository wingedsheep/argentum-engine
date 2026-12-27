package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CutTheEarthlyBond = card("Cut the Earthly Bond") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant — Arcane"
    oracleText = "Return target enchanted permanent to its owner's hand."

    spell {
        val t = target(TargetFilter.Permanent.enchanted())
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Jeff Miracola"
        flavorText = "\"The more kami that passed through the veil that separated them from our world, the weaker that veil became, threatening to tear into tatters at the slightest pressure.\"\n—*The History of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/066f185d-5f81-472a-8aff-2c11ba10d18c.jpg?1783944166"
    }
}
