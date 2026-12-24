package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TidalWarrior = card("Tidal Warrior") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Warrior"
    power = 1
    toughness = 1
    oracleText = "{T}: Target land becomes an Island until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Land)
        effect = Effects.SetLandType("Island", t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Daren Bader"
        flavorText = "The tide of battle favors those who can swim."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab89a30a-ac4d-4a5e-bbff-a02366bc9cf6.jpg?1783946565"
    }
}
