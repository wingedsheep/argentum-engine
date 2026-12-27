package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped

val OrbOfDreams = card("Orb of Dreams") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Permanents enter tapped."

    replacementEffect(
        PermanentsEnterTapped(
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Permanent,
                to = Zone.BATTLEFIELD
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "Dany Orizio"
        flavorText = "\"Behind the eyelids, a flickering flame. Beneath the dream, a flickering sorrow. Can peace find you in this sleep When all the world is tossed by war?\"\n—Snow-Fur, kitsune poet"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fbe52a3-f85e-4b3a-a345-413b64d69c49.jpg?1783944177"
    }
}
