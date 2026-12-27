package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val StarvedRusalka = card("Starved Rusalka") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "{G}, Sacrifice a creature: You gain 1 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Dany Orizio"
        flavorText = "\"No more wretched fate is there than to waste away. If you are slain, your ghost may at least avenge itself upon your killer. But what release is there for one slain by Time?\"\n—Ilromov, traveling storyteller"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25b4aec5-0a7d-4b1c-8819-ea675d415eac.jpg"
    }
}
