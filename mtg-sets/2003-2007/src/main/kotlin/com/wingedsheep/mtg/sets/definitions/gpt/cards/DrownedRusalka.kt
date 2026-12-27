package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DrownedRusalka = card("Drowned Rusalka") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "{U}, Sacrifice a creature: Discard a card, then draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.Discard(1) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "24"
        artist = "Dany Orizio"
        flavorText = "Lurking below the current, she thirsts until others come to drink."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68864836-799e-467d-97cc-38c89f71afcf.jpg"
        ruling("2006-02-01", "Unlike many similar cards, Drowned Rusalka's ability causes you to discard a card first and then draw a card. If your hand is empty, you will just draw a card.")
    }
}
