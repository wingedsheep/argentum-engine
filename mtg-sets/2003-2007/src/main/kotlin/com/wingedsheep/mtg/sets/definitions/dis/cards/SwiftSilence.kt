package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SwiftSilence = card("Swift Silence") {
    manaCost = "{2}{W}{U}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Counter all other spells. Draw a card for each spell countered this way."

    spell {
        // Swift Silence has left the stack by the time it resolves, so "other" needs no filter.
        effect = Effects.Pipeline {
            val countered = runStoringCollection {
                Effects.CounterAllStackObjects(abilities = false, storeCountAs = it)
            }
            run(Effects.DrawCards(countered.count))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Greg Staples"
        flavorText = "\"This world may not know peace, but in my presence you *will* know quiet.\"\n—Augustin IV"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1c5f733-e126-4c22-b528-18bdb90b509b.jpg?1783943393"
    }
}
