package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val Mudhole = card("Mudhole") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target player exiles all land cards from their graveyard."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val lands = gather(CardSource.FromZone(Zone.GRAVEYARD, t.asPlayer, GameObjectFilter.Land))
            exile(lands, owner = t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "208"
        artist = "Gary Ruddell"
        flavorText = "\"Doing okay back there, Tarv? Tarv?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/9/993d31bc-7355-4dfc-ac4e-ababaa0dc529.jpg?1783945227"
    }
}
