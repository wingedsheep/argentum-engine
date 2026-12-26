package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val ClearTheLand = card("Clear the Land") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each player reveals the top five cards of their library, puts all land cards revealed this way " +
        "onto the battlefield tapped, and exiles the rest."

    spell {
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(count = 5, player = Player.Each), revealed = true)
            val (lands, rest) = filterSplit(revealed, GameObjectFilter.Land)
            move(lands, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped), underOwnersControl = true)
            forEachPlayer(Player.Each) { exile(filter(rest, GameObjectFilter.Any.ownedByYou())) }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "235"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b87f3579-f314-4207-a02c-14e9cb269b47.jpg?1783945927"
    }
}
