package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Upheaval = card("Upheaval") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return all permanents to their owners' hands."

    spell {
        effect = Effects.Pipeline {
            toHand(gather(Zone.BATTLEFIELD, Player.Each, GameObjectFilter.Permanent))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Kev Walker"
        flavorText = "The calm comes after the storm."
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e201229-34a6-48c8-a07c-d8aefcf5f8a7.jpg?1792506288"
    }
}
