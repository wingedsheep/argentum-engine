package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep

val MarbleTitan = card("Marble Titan") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant"
    power = 3
    toughness = 3
    oracleText = "Creatures with power 3 or greater don't untap during their controllers' untap steps."

    staticAbility {
        ability = UntapLimitPerStep(GameObjectFilter.Creature.powerAtLeast(3), 0)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Brom"
        flavorText = "\"Strapping on nine hundred pounds of armor every morning would make any warrior cross.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9ca62c97-0bbd-4f74-afd5-99b48c063aa0.jpg?1783946664"
    }
}
