package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Master's Call
 * {2}{W}
 * Instant
 * Create two 1/1 colorless Myr artifact creature tokens.
 */
val MastersCall = card("Master's Call") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Create two 1/1 colorless Myr artifact creature tokens."

    spell {
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Myr"),
            count = 2,
            artifactToken = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "David Rapoza"
        flavorText = "The need to obey was inscribed on every plate in their bodies."
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04f54188-2cfc-4964-add7-b452f32d57ef.jpg"
    }
}
