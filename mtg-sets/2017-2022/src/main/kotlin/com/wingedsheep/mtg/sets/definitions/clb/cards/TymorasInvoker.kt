package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TymorasInvoker = card("Tymora's Invoker") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Orc Rogue"
    power = 1
    toughness = 3
    oracleText = "Sleight of Hand — {8}: Draw two cards."

    activatedAbility {
        cost = Costs.Mana("{8}")
        effect = Effects.DrawCards(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Leonardo Santanna"
        flavorText = "\"May Lady Luck smile upon you some other day, pal.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af5535db-696f-4c43-a8b9-c8e521b62c9c.jpg?1783922773"
    }
}
