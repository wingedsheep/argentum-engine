package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Drain the Well
 * {2}{B/G}{B/G}
 * Sorcery
 * Destroy target land. You gain 2 life.
 */
val DrainTheWell = card("Drain the Well") {
    manaCost = "{2}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Sorcery"
    oracleText = "Destroy target land. You gain 2 life."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.Destroy(land) then Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "121"
        artist = "Warren Mahy"
        flavorText = "Trows have learned that it's not wise to eat cinders without a bucket or two of water nearby."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28ebd1f5-55ee-48c9-a8df-85c8c4bf3473.jpg"
    }
}
