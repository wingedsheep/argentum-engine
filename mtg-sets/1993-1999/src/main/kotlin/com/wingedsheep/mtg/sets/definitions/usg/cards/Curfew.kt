package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val Curfew = card("Curfew") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Each player returns a creature they control to its owner's hand."

    spell {
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                chooseExactly(1, gather(GameObjectFilter.Creature, player = Player.You))
            }
            move(chosen, CardDestination.ToZone(Zone.HAND), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Randy Gallegos"
        flavorText = "\". . . But I'm not tired!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49ee9af3-d61c-4964-88a6-6e8ad6a6a29a.jpg?1783946361"
    }
}
