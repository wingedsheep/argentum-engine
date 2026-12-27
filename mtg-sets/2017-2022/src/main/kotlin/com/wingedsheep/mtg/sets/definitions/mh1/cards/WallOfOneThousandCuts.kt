package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WallOfOneThousandCuts = card("Wall of One Thousand Cuts") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 3
    toughness = 5
    oracleText = "Defender, flying\n" +
        "{W}: This creature can attack this turn as though it didn't have defender."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.CanAttackDespiteDefenderThisTurn()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Greg Staples"
        flavorText = "Families of the fallen donate the swords of their loved ones to bolster the city's defenses."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4e5388a-1c1e-4809-99d0-bbdd93436c5e.jpg?1783933151"
    }
}
