package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BileUrchin = card("Bile Urchin") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Target player loses 1 life."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(Targets.Player)
        effect = Effects.LoseLife(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Dany Orizio"
        flavorText = "\"The two youths argued and tempers flared. One youth opened his mouth to utter a vile curse, but what he spat out instead was a kami of poison and filth.\"\n—Sensei Golden-Tail"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/801c2b46-c7a7-44d6-ae38-5d34bf00c404.jpg?1783944200"
    }
}
