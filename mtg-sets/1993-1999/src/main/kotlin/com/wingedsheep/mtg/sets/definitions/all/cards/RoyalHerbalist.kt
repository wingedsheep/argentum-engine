package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RoyalHerbalist = card("Royal Herbalist") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{2}, Exile the top card of your library: You gain 1 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ExileTopOfLibrary(1))
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15a"
        artist = "Douglas Shuler"
        flavorText = "\"Just as an Herbalist heals a wound, so must we heal the rift between Balduvia and Kjeldor.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/027e03e1-1a39-47ba-b206-44d022b4c346.jpg?1783947199"
    }
}
