package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Tombfire = card("Tombfire") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player exiles all cards with flashback from their graveyard."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, t.asPlayer, GameObjectFilter.Any.withKeyword(Keyword.FLASHBACK))
            exile(cards, owner = t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "165"
        artist = "Arnie Swekel"
        flavorText = "The fondest memories burn brightest. As they're lost forever, the flames grow hotter still."
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb08a4a7-941b-4b54-a89b-a4145a6fc14e.jpg?1783945238"
    }
}
