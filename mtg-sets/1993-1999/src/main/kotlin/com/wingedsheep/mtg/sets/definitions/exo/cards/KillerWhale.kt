package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KillerWhale = card("Killer Whale") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Whale"
    power = 3
    toughness = 5
    oracleText = "{U}: This creature gains flying until end of turn."

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Stephen Daniele"
        flavorText = "Hunger is like the sea: deep, endless, and unforgiving."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d932f6d3-4918-4a41-836c-4eaa6cfac049.jpg?1783946524"
    }
}
