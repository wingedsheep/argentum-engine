package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination

val Hibernation = card("Hibernation") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return all green permanents to their owners' hands."

    spell {
        effect = Effects.Pipeline {
            move(gather(GameObjectFilter.Permanent.withColor(Color.GREEN)), CardDestination.ToZone(Zone.HAND), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Scott Kirschner"
        flavorText = "On its way to the cave, the armadillo brushed by a sapling. It awoke to find a full-grown tree blocking its path."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68b7444c-fabb-4437-8db9-a1008ea09415.jpg?1783946360"
    }
}
