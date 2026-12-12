package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Venser's Diffusion
 * {2}{U}
 * Instant
 * Return target nonland permanent or suspended card to its owner's hand.
 */
val VensersDiffusion = card("Venser's Diffusion") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target nonland permanent or suspended card to its owner's hand."

    spell {
        val t = target(
            TargetFilter.NonlandPermanent.or(TargetFilter(GameObjectFilter.Any.suspended()).inZone(Zone.EXILE))
        )
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fbedfc40-7c2f-4a6e-8157-219cafca3548.jpg?1783943119"
    }
}
