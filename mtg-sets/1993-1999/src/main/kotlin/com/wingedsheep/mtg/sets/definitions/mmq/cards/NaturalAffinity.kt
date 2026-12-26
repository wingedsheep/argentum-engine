package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val NaturalAffinity = card("Natural Affinity") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "All lands become 2/2 creatures until end of turn. They're still lands."

    spell {
        effect = Effects.MassAnimate(
            filter = GameObjectFilter.Land,
            power = DynamicAmounts.fixed(2),
            toughness = DynamicAmounts.fixed(2),
            loseAllAbilities = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "260"
        artist = "Pete Venters"
        flavorText = "As long as the dryads are a part of the forest, the forest is a part of the army."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69c6f647-f71b-4f61-9b16-774884ed52e2.jpg?1783945921"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
