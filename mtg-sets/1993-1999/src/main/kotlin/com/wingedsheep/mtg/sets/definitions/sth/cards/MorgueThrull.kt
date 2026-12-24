package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MorgueThrull = card("Morgue Thrull") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Thrull"
    power = 2
    toughness = 2
    oracleText = "Sacrifice this creature: Mill three cards."

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Patterns.Library.mill(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Robert Bliss"
        flavorText = "It's so hard to find good help these days."
        imageUri = "https://cards.scryfall.io/normal/front/2/7/270a26ce-3435-4fef-bc34-abbc6f1cf3f4.jpg?1783946560"
    }
}
