package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val PlanarBirth = card("Planar Birth") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return all basic land cards from all graveyards to the battlefield tapped under their owners' " +
        "control."

    spell {
        effect = Effects.Pipeline {
            val lands = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.BasicLand)
            move(lands, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Adam Rex"
        flavorText = "\"From womb of nothingness sprang this place of beauty, purity, and hope realized.\"\n—*Song of All*, canto 3"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7cacdff-aa83-4644-b2f0-ce8c89dddfbf.jpg?1783946371"
        ruling("2004-10-04", "They enter tapped. They do not enter and then tap afterwards.")
    }
}
