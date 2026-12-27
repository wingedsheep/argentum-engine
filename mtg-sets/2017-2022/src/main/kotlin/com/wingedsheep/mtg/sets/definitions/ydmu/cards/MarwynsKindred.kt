package com.wingedsheep.mtg.sets.definitions.ydmu.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MarwynsKindred = card("Marwyn's Kindred") {
    manaCost = "{X}{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Conjure a card named Marwyn, the Nurturer and X cards named Llanowar Elves onto the battlefield."

    spell {
        effect = Effects.Conjure("Marwyn, the Nurturer", Zone.BATTLEFIELD) then
            Effects.Repeat(DynamicAmounts.xValue(), Effects.Conjure("Llanowar Elves", Zone.BATTLEFIELD))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "16"
        artist = "Alessandra Pisano"
        flavorText = "\"We are one family, connected by the sacred roots of Llanowar.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ef95e7a-9f07-41f8-908b-2df93e03d391.jpg?1793866125"
    }
}
