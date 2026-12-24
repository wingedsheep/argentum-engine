package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ScrapMastery = card("Scrap Mastery") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player exiles all artifact cards from their graveyard, then sacrifices all artifacts they " +
        "control, then puts all cards they exiled this way onto the battlefield."

    spell {
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Artifact))
            val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
            val artifacts = gather(GameObjectFilter.Artifact, player = Player.Each)
            sacrifice(artifacts)
            move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Dan Murayama Scott"
        flavorText = "\"Where a lesser mind sees junk, I see infinite potential.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03436927-eedc-48cf-820d-54cef4360f13.jpg?1783938867"
        ruling("2014-11-07", "“Exiled this way” refers to the exile instruction that’s part of Scrap Mastery’s effect. If the sacrificed artifacts are instead exiled because of a replacement effect, those cards won’t be put onto the battlefield.")
    }
}
