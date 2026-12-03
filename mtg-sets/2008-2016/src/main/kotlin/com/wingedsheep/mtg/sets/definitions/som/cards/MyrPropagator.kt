package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Myr Propagator
 * {3}
 * Artifact Creature — Myr
 * 1/1
 * {3}, {T}: Create a token that's a copy of this creature.
 */
val MyrPropagator = card("Myr Propagator") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    power = 1
    toughness = 1
    oracleText = "{3}, {T}: Create a token that's a copy of this creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.CreateTokenCopyOfSelf()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "182"
        artist = "Ryan Pancoast"
        flavorText = "\"We will ingest and remake this world in our image, not unlike some admirable designs I have seen here.\"\n—Vorinclex, Voice of Hunger"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/837e4b25-d70b-48d8-aaad-9622ad93e154.jpg?1783941704"
    }
}
