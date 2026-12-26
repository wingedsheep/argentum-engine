package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MinisterOfImpediments = card("Minister of Impediments") {
    manaCost = "{2}{W/U}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 1
    oracleText = "({W/U} can be paid with either {W} or {U}.)\n" +
        "{T}: Tap target creature."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "144"
        artist = "Brian Hagan"
        flavorText = "When it takes forever to learn all the rules, no time is left for breaking them."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96aada87-a880-4d33-8694-9fbc74211755.jpg?1783943389"
    }
}
