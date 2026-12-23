package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val MesmericTrance = card("Mesmeric Trance") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "{U}, Discard a card: Draw a card."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Discard())
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Dan Frazier"
        flavorText = "\"Magic overused can freeze the mind. Creativity is more important than power.\"\n—Zur the Enchanter"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae3df593-e9d5-479d-9a9a-1c7262dd9c6c.jpg?1783947512"
    }
}
